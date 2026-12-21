package dev.duckycash.iriscache.cache;

import dev.duckycash.iriscache.config.CacheConfig;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Stream;

/**
 * Crash-tolerant disk storage for opaque, driver-specific program binaries.
 *
 * Each entry has a small versioned header and SHA-256 payload checksum. Cache
 * corruption is treated as a miss so Iris can always fall back to compilation.
 */
public final class CacheStore {
    private static final int MAGIC = 0x49525343; // IRSC
    private static final byte FORMAT_VERSION = 1;
    private static final int CHECKSUM_BYTES = 32;
    private static final int HEADER_BYTES = Integer.BYTES + 1 + Integer.BYTES + CHECKSUM_BYTES;
    private static final long MAX_ENTRY_BYTES = 256L * 1024L * 1024L;

    private final Path directory;
    private final CacheConfig config;

    public CacheStore(Path directory, CacheConfig config) throws IOException {
        this.directory = directory;
        this.config = config;
        Files.createDirectories(directory);
    }

    /**
     * Returns a verified binary, or null for a cache miss/corrupt entry.
     * Corrupt and unsupported entries are deleted rather than passed to a driver.
     */
    public byte[] get(String cacheKey) throws IOException {
        if (!config.enabled() || cacheKey == null || cacheKey.isBlank()) return null;
        Path file = binaryPath(cacheKey);
        if (!Files.isRegularFile(file)) return null;

        try {
            long fileSize = Files.size(file);
            if (fileSize < HEADER_BYTES || fileSize > MAX_ENTRY_BYTES + HEADER_BYTES) {
                Files.deleteIfExists(file);
                return null;
            }

            byte[] encoded = Files.readAllBytes(file);
            ByteBuffer header = ByteBuffer.wrap(encoded);
            if (header.getInt() != MAGIC || header.get() != FORMAT_VERSION) {
                Files.deleteIfExists(file);
                return null;
            }

            int payloadLength = header.getInt();
            if (payloadLength <= 0 || payloadLength > MAX_ENTRY_BYTES
                    || payloadLength != encoded.length - HEADER_BYTES) {
                Files.deleteIfExists(file);
                return null;
            }

            byte[] expectedChecksum = new byte[CHECKSUM_BYTES];
            header.get(expectedChecksum);
            byte[] payload = new byte[payloadLength];
            header.get(payload);
            if (!MessageDigest.isEqual(expectedChecksum, sha256(payload))) {
                Files.deleteIfExists(file);
                return null;
            }

            // Do not touch file metadata on the render thread for every cache hit.
            // Cleanup is performed in the background at startup, so reads stay read-only.
            return payload;
        } catch (RuntimeException malformedEntry) {
            Files.deleteIfExists(file);
            return null;
        }
    }

    /**
     * Writes a complete entry atomically. Empty and oversized payloads are ignored.
     * Cleanup is intentionally not run here: writes happen during shader loading,
     * often on the render thread. Startup cleanup is scheduled asynchronously.
     */
    public synchronized void put(String cacheKey, byte[] binary) throws IOException {
        if (!config.enabled() || cacheKey == null || cacheKey.isBlank()
                || binary == null || binary.length == 0 || binary.length > MAX_ENTRY_BYTES) return;

        Files.createDirectories(directory);
        Path target = binaryPath(cacheKey);
        Path temporary = Files.createTempFile(directory, "write-", ".tmp");
        try {
            ByteBuffer encoded = ByteBuffer.allocate(HEADER_BYTES + binary.length);
            encoded.putInt(MAGIC);
            encoded.put(FORMAT_VERSION);
            encoded.putInt(binary.length);
            encoded.put(sha256(binary));
            encoded.put(binary);
            encoded.flip();

            try (FileChannel channel = FileChannel.open(temporary, StandardOpenOption.WRITE,
                    StandardOpenOption.TRUNCATE_EXISTING)) {
                while (encoded.hasRemaining()) channel.write(encoded);
                channel.force(true);
            }

            try {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException unsupported) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }

    }

    /** Removes expired entries, abandoned temporary files, and least-recently-used entries over the size cap. */
    public synchronized CleanupResult cleanup() throws IOException {
        if (!config.automaticCleanup()) return new CleanupResult(0, 0);

        long now = System.currentTimeMillis();
        long expirationMillis = Duration.ofDays(config.expirationDays()).toMillis();
        long maxBytes = config.maxCacheSizeMb() * 1024L * 1024L;
        long totalBytes = 0;
        int removedEntries = 0;
        long reclaimedBytes = 0;
        List<Path> binaries = new ArrayList<>();

        try (Stream<Path> files = Files.list(directory)) {
            for (Path file : files.filter(Files::isRegularFile).toList()) {
                String name = file.getFileName().toString();
                long size = Files.size(file);
                if (name.endsWith(".tmp") || name.startsWith("write-")) {
                    Files.deleteIfExists(file);
                    reclaimedBytes += size;
                    continue;
                }
                if (!name.endsWith(".bin")) continue;

                long age = Math.max(0L, now - Files.getLastModifiedTime(file).toMillis());
                if (config.expirationDays() > 0 && age >= expirationMillis) {
                    Files.deleteIfExists(file);
                    removedEntries++;
                    reclaimedBytes += size;
                    continue;
                }
                totalBytes += size;
                binaries.add(file);
            }
        }

        if (totalBytes > maxBytes) {
            binaries.sort(Comparator.comparingLong(CacheStore::lastModified));
            for (Path file : binaries) {
                if (totalBytes <= maxBytes) break;
                long size = Files.size(file);
                if (Files.deleteIfExists(file)) {
                    totalBytes -= size;
                    reclaimedBytes += size;
                    removedEntries++;
                }
            }
        }

        return new CleanupResult(removedEntries, reclaimedBytes);
    }

    public synchronized long sizeBytes() throws IOException {
        try (Stream<Path> files = Files.list(directory)) {
            return files.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".bin"))
                    .mapToLong(CacheStore::fileSize)
                    .sum();
        }
    }

    public synchronized int entryCount() throws IOException {
        try (Stream<Path> files = Files.list(directory)) {
            return (int) files.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".bin"))
                    .count();
        }
    }

    /** Removes one entry, for example when a graphics driver rejects its program binary. */
    public synchronized void invalidate(String cacheKey) throws IOException {
        if (cacheKey == null || cacheKey.isBlank()) return;
        Files.deleteIfExists(binaryPath(cacheKey));
    }

    public synchronized void clear() throws IOException {
        try (Stream<Path> files = Files.list(directory)) {
            for (Path file : files.filter(Files::isRegularFile).toList()) Files.deleteIfExists(file);
        }
    }

    private Path binaryPath(String key) {
        return directory.resolve(HexFormat.of().formatHex(sha256(key.getBytes(java.nio.charset.StandardCharsets.UTF_8))) + ".bin");
    }

    private static byte[] sha256(byte[] value) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(value);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    private static long lastModified(Path file) {
        try { return Files.getLastModifiedTime(file).toMillis(); }
        catch (IOException ignored) { return Long.MIN_VALUE; }
    }

    private static long fileSize(Path file) {
        try { return Files.size(file); }
        catch (IOException ignored) { return 0L; }
    }

    public record CleanupResult(int removedEntries, long reclaimedBytes) { }
}

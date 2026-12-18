package dev.duckycash.iriscache.cache;

import dev.duckycash.iriscache.config.CacheConfig;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Properties;
import java.util.stream.Stream;

/** A crash-tolerant disk store for opaque, driver-specific compiled program binaries. */
public final class CacheStore {
    private final Path directory;
    private final CacheConfig config;

    public CacheStore(Path directory, CacheConfig config) throws IOException {
        this.directory = directory;
        this.config = config;
        Files.createDirectories(directory);
    }

    public synchronized byte[] get(String cacheKey) throws IOException {
        if (!config.enabled()) return null;
        Path binary = binaryPath(cacheKey);
        if (!Files.isRegularFile(binary)) return null;
        byte[] bytes = Files.readAllBytes(binary);
        Files.setLastModifiedTime(binary, java.nio.file.attribute.FileTime.from(Instant.now()));
        return bytes;
    }

    public synchronized void put(String cacheKey, byte[] binary) throws IOException {
        if (!config.enabled() || binary == null || binary.length == 0) return;
        Files.createDirectories(directory);
        Path target = binaryPath(cacheKey);
        Path temporary = Files.createTempFile(directory, "write-", ".tmp");
        try {
            Files.write(temporary, binary);
            try { Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (IOException unsupported) { Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(temporary); }
    }

    public synchronized CleanupResult cleanup() throws IOException {
        if (!config.automaticCleanup()) return new CleanupResult(0, 0);
        long now = System.currentTimeMillis();
        long expirationMillis = Duration.ofDays(config.expirationDays()).toMillis();
        long maxBytes = config.maxCacheSizeMb() * 1024L * 1024L;
        long total = 0;
        int removed = 0;
        long reclaimed = 0;
        try (Stream<Path> files = Files.list(directory)) {
            for (Path file : files.filter(Files::isRegularFile).toList()) {
                long size = Files.size(file);
                total += size;
                long age = now - Files.getLastModifiedTime(file).toMillis();
                if ((config.expirationDays() > 0 && age >= expirationMillis) || file.getFileName().toString().endsWith(".tmp")) {
                    Files.deleteIfExists(file); removed++; reclaimed += size; total -= size;
                }
            }
        }
        if (total > maxBytes) {
            try (Stream<Path> files = Files.list(directory)) {
                for (Path file : files.filter(Files::isRegularFile).sorted((a, b) -> {
                    try { return Files.getLastModifiedTime(a).compareTo(Files.getLastModifiedTime(b)); }
                    catch (IOException exception) { return 0; }
                }).toList()) {
                    if (total <= maxBytes) break;
                    long size = Files.size(file);
                    Files.deleteIfExists(file); total -= size; reclaimed += size; removed++;
                }
            }
        }
        return new CleanupResult(removed, reclaimed);
    }

    public synchronized long sizeBytes() throws IOException {
        try (Stream<Path> files = Files.list(directory)) { return files.filter(Files::isRegularFile).mapToLong(path -> { try { return Files.size(path); } catch (IOException ignored) { return 0; } }).sum(); }
    }

    public synchronized int entryCount() throws IOException {
        try (Stream<Path> files = Files.list(directory)) { return (int) files.filter(path -> path.getFileName().toString().endsWith(".bin")).count(); }
    }

    public synchronized void clear() throws IOException {
        try (Stream<Path> files = Files.list(directory)) { for (Path file : files.filter(Files::isRegularFile).toList()) Files.deleteIfExists(file); }
    }

    private Path binaryPath(String key) { return directory.resolve(sha256(key) + ".bin"); }
    private static String sha256(String value) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8))); }
        catch (NoSuchAlgorithmException exception) { throw new IllegalStateException(exception); }
    }

    public record CleanupResult(int removedEntries, long reclaimedBytes) { }
}

package dev.duckycash.iriscache.cache;

import dev.duckycash.iriscache.config.CacheConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class CacheStoreTest {
    @TempDir
    Path temporaryDirectory;

    private CacheStore newStore() throws IOException {
        CacheConfig config = CacheConfig.load(temporaryDirectory.resolve("config/iriscache.properties"));
        config.setExpirationDays(30);
        config.setMaxCacheSizeMb(64);
        return new CacheStore(temporaryDirectory.resolve("cache"), config);
    }

    @Test
    void writesAndReadsVerifiedBinary() throws IOException {
        CacheStore store = newStore();
        byte[] expected = {0, 1, 2, 3, 10, 20, 30};

        store.put("program-key", expected);

        assertArrayEquals(expected, store.get("program-key"));
        assertEquals(1, store.entryCount());
        assertTrue(store.sizeBytes() > expected.length);
    }

    @Test
    void missingEntryIsCacheMiss() throws IOException {
        assertNull(newStore().get("does-not-exist"));
    }

    @Test
    void corruptEntryIsDeletedAndReturnedAsMiss() throws IOException {
        CacheStore store = newStore();
        store.put("corrupt-me", new byte[] {1, 2, 3});

        Path entry;
        try (var files = Files.list(temporaryDirectory.resolve("cache"))) {
            entry = files.filter(path -> path.toString().endsWith(".bin")).findFirst().orElseThrow();
        }
        Files.write(entry, new byte[] {9, 9, 9});

        assertNull(store.get("corrupt-me"));
        assertEquals(0, store.entryCount());
    }

    @Test
    void clearRemovesAllEntries() throws IOException {
        CacheStore store = newStore();
        store.put("first", new byte[] {1});
        store.put("second", new byte[] {2});

        store.clear();

        assertEquals(0, store.entryCount());
        assertEquals(0, store.sizeBytes());
    }

    @Test
    void cleanupExpiresOldEntries() throws IOException {
        CacheStore store = newStore();
        store.put("old-entry", new byte[] {1, 2, 3});
        Path entry;
        try (var files = Files.list(temporaryDirectory.resolve("cache"))) {
            entry = files.filter(path -> path.toString().endsWith(".bin")).findFirst().orElseThrow();
        }
        Files.setLastModifiedTime(entry, FileTime.from(Instant.now().minusSeconds(31L * 24 * 60 * 60)));

        CacheStore.CleanupResult result = store.cleanup();

        assertEquals(1, result.removedEntries());
        assertEquals(0, store.entryCount());
        assertTrue(result.reclaimedBytes() > 0);
    }

    @Test
    void invalidateRemovesOnlyTheSelectedEntry() throws IOException {
        CacheStore store = newStore();
        store.put("keep", new byte[] {1});
        store.put("remove", new byte[] {2});

        store.invalidate("remove");

        assertNotNull(store.get("keep"));
        assertNull(store.get("remove"));
        assertEquals(1, store.entryCount());
    }

    @Test
    void cacheHitDoesNotWriteFileMetadata() throws IOException {
        CacheStore store = newStore();
        store.put("read-only-hit", new byte[] {4, 5, 6});
        Path entry;
        try (var files = Files.list(temporaryDirectory.resolve("cache"))) {
            entry = files.filter(path -> path.toString().endsWith(".bin")).findFirst().orElseThrow();
        }
        FileTime originalTime = FileTime.from(Instant.parse("2020-01-01T00:00:00Z"));
        Files.setLastModifiedTime(entry, originalTime);

        assertArrayEquals(new byte[] {4, 5, 6}, store.get("read-only-hit"));
        assertEquals(originalTime, Files.getLastModifiedTime(entry));
    }

    @Test
    void ignoresEmptyPayloadsAndBlankKeys() throws IOException {
        CacheStore store = newStore();
        store.put("empty", new byte[0]);
        store.put("", new byte[] {1});
        assertNull(store.get("empty"));
        assertNull(store.get(""));
        assertEquals(0, store.entryCount());
    }
}

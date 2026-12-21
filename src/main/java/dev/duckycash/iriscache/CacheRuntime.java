package dev.duckycash.iriscache;

import dev.duckycash.iriscache.cache.CacheStore;
import dev.duckycash.iriscache.config.CacheConfig;

import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Loader-neutral lifecycle for IrisCache.
 *
 * Loader entrypoints should only resolve the game/config directories and call
 * {@link #initialize(Path, Path)}. This keeps disk-cache behavior identical
 * across Fabric, Quilt, and NeoForge.
 */
public final class CacheRuntime {
    private static final ExecutorService CLEANUP_EXECUTOR = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "IrisCache-Cleanup");
        thread.setDaemon(true);
        return thread;
    });

    private static volatile CacheConfig config;
    private static volatile CacheStore cache;

    private CacheRuntime() { }

    public static synchronized void initialize(Path configDirectory, Path gameDirectory) throws IOException {
        if (cache != null) return;

        CacheConfig loadedConfig = CacheConfig.load(configDirectory.resolve("iriscache.properties"));
        CacheStore loadedCache = new CacheStore(gameDirectory.resolve(".iriscache"), loadedConfig);
        config = loadedConfig;
        cache = loadedCache;

        IrisCacheLog.info("Initialized persistent shader cache.");
        if (loadedConfig.automaticCleanup()) {
            CLEANUP_EXECUTOR.execute(() -> {
                try {
                    CacheStore.CleanupResult result = loadedCache.cleanup();
                    IrisCacheLog.info("Background cleanup: {} entries removed, {} bytes reclaimed",
                            result.removedEntries(), result.reclaimedBytes());
                } catch (IOException failure) {
                    IrisCacheLog.info("Background cache cleanup failed: {}", failure.toString());
                }
            });
        }
    }

    public static CacheConfig config() { return config; }
    public static CacheStore cache() { return cache; }
    public static boolean isInitialized() { return cache != null; }
}

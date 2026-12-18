package dev.duckycash.iriscache;

import dev.duckycash.iriscache.cache.CacheStore;
import dev.duckycash.iriscache.config.CacheConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;

public final class IrisCacheClient implements ClientModInitializer {
    public static final String MOD_ID = "iriscache";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static CacheConfig config;
    private static CacheStore cache;

    @Override
    public void onInitializeClient() {
        Path configPath = FabricLoader.getInstance().getConfigDir().resolve("iriscache.properties");
        Path cachePath = FabricLoader.getInstance().getGameDir().resolve(".iriscache");
        try {
            config = CacheConfig.load(configPath);
            cache = new CacheStore(cachePath, config);
            CacheStore.CleanupResult result = cache.cleanup();
            LOGGER.info("IrisCache initialized: {} entries removed, {} bytes reclaimed", result.removedEntries(), result.reclaimedBytes());
        } catch (IOException exception) {
            LOGGER.error("IrisCache could not initialize its disk cache. Caching is disabled for this session.", exception);
        }
    }

    public static CacheConfig config() { return config; }
    public static CacheStore cache() { return cache; }
}

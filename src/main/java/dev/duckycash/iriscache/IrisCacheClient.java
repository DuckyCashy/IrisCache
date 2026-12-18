package dev.duckycash.iriscache;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public final class IrisCacheClient implements ClientModInitializer {
    public static final String MOD_ID = "iriscache";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        IrisCacheLog.install(LOGGER::info);
        try {
            CacheRuntime.initialize(
                    FabricLoader.getInstance().getConfigDir(),
                    FabricLoader.getInstance().getGameDir()
            );
        } catch (IOException exception) {
            LOGGER.error("IrisCache could not initialize its disk cache. Caching is disabled for this session.", exception);
        }
    }

    public static dev.duckycash.iriscache.config.CacheConfig config() { return CacheRuntime.config(); }
    public static dev.duckycash.iriscache.cache.CacheStore cache() { return CacheRuntime.cache(); }
}

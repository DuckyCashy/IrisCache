package dev.duckycash.iriscache.neoforge;

import dev.duckycash.iriscache.CacheRuntime;
import dev.duckycash.iriscache.IrisCacheLog;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

@Mod(IrisCacheNeoForge.MOD_ID)
public final class IrisCacheNeoForge {
    public static final String MOD_ID = "iriscache";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public IrisCacheNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        IrisCacheLog.install(LOGGER::info);
        modEventBus.addListener(this::onCommonSetup);
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            try {
                CacheRuntime.initialize(FMLPaths.CONFIGDIR.get(), FMLPaths.GAMEDIR.get());
            } catch (IOException exception) {
                LOGGER.error("IrisCache could not initialize its disk cache. Caching is disabled for this session.", exception);
            }
        });
    }
}

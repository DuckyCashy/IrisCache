package dev.duckycash.iriscache.neoforge.vulkan.mixin;

import dev.duckycash.iriscache.cache.ProgramCacheKey;
import dev.duckycash.iriscache.vulkan.VulkanPipelineBinaryCache;
import org.lwjgl.vulkan.VK10;
import org.lwjgl.vulkan.VkAllocationCallbacks;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkPipelineCacheCreateInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Method;
import java.nio.LongBuffer;

/** Persists Iris' VulkanDevice pipeline cache across game launches. */
@Mixin(targets = "com.mojang.renderpearl.backend.vulkan.VulkanDevice", remap = false, priority = 900)
abstract class VulkanDeviceMixin {
    @Shadow(remap = false) public abstract VkDevice vkDevice();

    @Redirect(
            remap = false,
            method = "<init>",
            at = @At(value = "INVOKE", target = "Lorg/lwjgl/vulkan/VK10;vkCreatePipelineCache(Lorg/lwjgl/vulkan/VkDevice;Lorg/lwjgl/vulkan/VkPipelineCacheCreateInfo;Lorg/lwjgl/vulkan/VkAllocationCallbacks;Ljava/nio/LongBuffer;)I"),
            require = 0
    )
    private int iriscache$createPipelineCache(VkDevice device, VkPipelineCacheCreateInfo createInfo,
                                               VkAllocationCallbacks allocator, LongBuffer handle) {
        return VulkanPipelineBinaryCache.create(device, createInfo, allocator, handle, iriscache$key());
    }

    @Inject(method = "close", at = @At("HEAD"), remap = false)
    private void iriscache$savePipelineCache(CallbackInfo ci) {
        try {
            Method accessor = this.getClass().getMethod("iris$getPipelineCache");
            long handle = ((Number) accessor.invoke(this)).longValue();
            VulkanPipelineBinaryCache.store(this.vkDevice(), handle, iriscache$key());
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Iris' pipeline-cache accessor may be absent if its own mixin did not apply.
        }
    }

    @Unique
    private static String iriscache$key() {
        return new ProgramCacheKey("", "", "", "Iris Vulkan pipeline cache",
                "1.12.5+26.4.1", "26.4.1", "Vulkan", "device identity stored in Vulkan header",
                "driver identity stored in Vulkan header", "Vulkan").value();
    }
}

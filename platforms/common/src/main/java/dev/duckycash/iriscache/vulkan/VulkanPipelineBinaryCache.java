package dev.duckycash.iriscache.vulkan;

import dev.duckycash.iriscache.CacheRuntime;
import dev.duckycash.iriscache.IrisCacheLog;
import dev.duckycash.iriscache.cache.CacheStore;
import org.lwjgl.BufferUtils;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VK10;
import org.lwjgl.vulkan.VkAllocationCallbacks;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkPipelineCacheCreateInfo;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.LongBuffer;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Persistent Vulkan VkPipelineCache data. Vulkan validates its own cache header
 * against the active device/driver when initial data is supplied; rejected data
 * is discarded and an empty cache is created instead.
 */
public final class VulkanPipelineBinaryCache {
    private static final long MAX_CACHE_BYTES = 256L * 1024L * 1024L;
    private static final AtomicBoolean RESTORE_LOGGED = new AtomicBoolean();
    private static final AtomicBoolean SAVE_LOGGED = new AtomicBoolean();

    private VulkanPipelineBinaryCache() { }

    public static int create(VkDevice device, VkPipelineCacheCreateInfo createInfo,
                             VkAllocationCallbacks allocator, LongBuffer outputHandle, String key) {
        CacheStore cache = CacheRuntime.cache();
        if (cache != null && key != null) {
            try {
                byte[] saved = cache.get(key);
                if (saved != null && saved.length > 0 && saved.length <= MAX_CACHE_BYTES) {
                    ByteBuffer initialData = BufferUtils.createByteBuffer(saved.length);
                    initialData.put(saved).flip();
                    createInfo.set(createInfo.sType(), createInfo.pNext(), createInfo.flags(), initialData);

                    int result = VK10.vkCreatePipelineCache(device, createInfo, allocator, outputHandle);
                    if (result == VK10.VK_SUCCESS) {
                        if (RESTORE_LOGGED.compareAndSet(false, true)) {
                            IrisCacheLog.info("Restored a persistent Vulkan pipeline cache.");
                        }
                        return result;
                    }

                    // Vulkan rejects cache data from incompatible devices/drivers.
                    cache.invalidate(key);
                    createInfo.set(createInfo.sType(), createInfo.pNext(), createInfo.flags(), null);
                }
            } catch (IOException | RuntimeException failure) {
                try { cache.invalidate(key); } catch (IOException ignored) { }
                createInfo.pInitialData((ByteBuffer) null);
            }
        }

        return VK10.vkCreatePipelineCache(device, createInfo, allocator, outputHandle);
    }

    public static void store(VkDevice device, long pipelineCache, String key) {
        CacheStore cache = CacheRuntime.cache();
        if (cache == null || key == null || pipelineCache == 0L) return;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            for (int attempt = 0; attempt < 3; attempt++) {
                PointerBuffer size = stack.mallocPointer(1);
                int queryResult = VK10.vkGetPipelineCacheData(device, pipelineCache, size, null);
                if (queryResult != VK10.VK_SUCCESS && queryResult != VK10.VK_INCOMPLETE) return;

                long byteCount = size.get(0);
                if (byteCount <= 0 || byteCount > MAX_CACHE_BYTES) return;

                ByteBuffer data = BufferUtils.createByteBuffer((int) byteCount);
                size.put(0, byteCount);
                int result = VK10.vkGetPipelineCacheData(device, pipelineCache, size, data);
                if (result == VK10.VK_INCOMPLETE) continue;
                if (result != VK10.VK_SUCCESS) return;

                int written = Math.toIntExact(size.get(0));
                if (written <= 0 || written > data.capacity()) return;
                data.limit(written);
                byte[] payload = new byte[written];
                data.get(payload);
                cache.put(key, payload);

                if (SAVE_LOGGED.compareAndSet(false, true)) {
                    IrisCacheLog.info("Saved the first Vulkan pipeline cache to persistent storage.");
                }
                return;
            }
        } catch (IOException | RuntimeException ignored) {
            // Pipeline cache persistence is optional and must not break device shutdown.
        }
    }
}

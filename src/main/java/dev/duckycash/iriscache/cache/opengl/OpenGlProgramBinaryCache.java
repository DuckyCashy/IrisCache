package dev.duckycash.iriscache.cache.opengl;

import dev.duckycash.iriscache.CacheRuntime;
import dev.duckycash.iriscache.IrisCacheLog;
import dev.duckycash.iriscache.cache.CacheStore;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL20C;
import org.lwjgl.opengl.GL41C;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * OpenGL 4.1 program-binary persistence. All methods must be called on the
 * render thread while the owning OpenGL context is current.
 */
public final class OpenGlProgramBinaryCache {
    private static final int FORMAT_HEADER_BYTES = Integer.BYTES;
    private static final int MAX_BINARY_BYTES = 256 * 1024 * 1024;
    private static final AtomicBoolean HIT_LOGGED = new AtomicBoolean();
    private static final AtomicBoolean STORE_LOGGED = new AtomicBoolean();
    private static final AtomicBoolean MISS_LOGGED = new AtomicBoolean();
    private static final AtomicBoolean KEY_FAILURE_LOGGED = new AtomicBoolean();

    private OpenGlProgramBinaryCache() { }

    public static boolean isSupported() {
        try {
            return GL.getCapabilities().OpenGL41;
        } catch (RuntimeException noUsableContext) {
            // Cache support must never prevent Iris from compiling shaders normally.
            return false;
        }
    }

    /** Must be called after glCreateProgram and before the program is linked. */
    public static void makeBinaryRetrievable(int program) {
        if (!isSupported()) return;

        try {
            GL41C.glProgramParameteri(program, GL41C.GL_PROGRAM_BINARY_RETRIEVABLE_HINT, GL11C.GL_TRUE);
        } catch (RuntimeException unsupportedDriverOperation) {
            // Some drivers expose incomplete program-binary support. Disable caching
            // for this program rather than interrupting Iris' normal shader pipeline.
            IrisCacheLog.info("OpenGL program-binary hint unavailable; using normal Iris shader compilation.");
        }
    }

    /**
     * Attempts to load a cached executable into an already-created program.
     * A false result means the caller must perform normal shader compilation/linking.
     */
    public static boolean restore(int program, String key) {
        CacheStore cache = CacheRuntime.cache();
        if (cache == null || !isSupported()) return false;
        if (key == null) {
            if (KEY_FAILURE_LOGGED.compareAndSet(false, true)) IrisCacheLog.info("CACHE KEY FAILURE: Iris shader sources could not be read; program binaries cannot be reused.");
            return false;
        }

        try {
            byte[] encoded = cache.get(key);
            if (encoded == null || encoded.length <= FORMAT_HEADER_BYTES) {
                if (MISS_LOGGED.compareAndSet(false, true)) IrisCacheLog.info("CACHE MISS: no saved OpenGL program binary matched this shader program. A new binary will be saved after linking.");
                return false;
            }

            ByteBuffer payload = ByteBuffer.wrap(encoded);
            int binaryFormat = payload.getInt();
            ByteBuffer binary = BufferUtils.createByteBuffer(payload.remaining());
            binary.put(payload).flip();

            GL41C.glProgramBinary(program, binaryFormat, binary);
            boolean restored = GL20C.glGetProgrami(program, GL20C.GL_LINK_STATUS) == GL11C.GL_TRUE;
            if (!restored) {
                cache.invalidate(key);
                IrisCacheLog.info("CACHE REJECTED: the graphics driver rejected a saved program binary; Iris will compile and link it again.");
            }
            else if (HIT_LOGGED.compareAndSet(false, true)) {
                IrisCacheLog.info("Restored a cached OpenGL program binary; shader compile/link skipped for this program.");
            }
            return restored;
        } catch (IOException | RuntimeException failure) {
            IrisCacheLog.info("CACHE RESTORE ERROR: {}. Falling back to normal Iris shader compilation.", failure.toString());
            try { cache.invalidate(key); } catch (IOException ignored) { }
            return false;
        }
    }

    /** Saves a successfully linked program. A failed cache write never fails shader loading. */
    public static void store(int program, String key) {
        CacheStore cache = CacheRuntime.cache();
        if (cache == null || !isSupported()) return;
        if (key == null) {
            if (KEY_FAILURE_LOGGED.compareAndSet(false, true)) IrisCacheLog.info("CACHE KEY FAILURE: Iris shader sources could not be read; this program cannot be saved.");
            return;
        }
        if (GL20C.glGetProgrami(program, GL20C.GL_LINK_STATUS) != GL11C.GL_TRUE) return;

        try {
            int binaryLength = GL20C.glGetProgrami(program, GL41C.GL_PROGRAM_BINARY_LENGTH);
            if (binaryLength <= 0 || binaryLength > MAX_BINARY_BYTES) return;

            ByteBuffer binary = BufferUtils.createByteBuffer(binaryLength);
            IntBuffer written = BufferUtils.createIntBuffer(1);
            IntBuffer format = BufferUtils.createIntBuffer(1);
            GL41C.glGetProgramBinary(program, written, format, binary);

            int actualLength = written.get(0);
            if (actualLength <= 0 || actualLength > binaryLength) return;

            binary.limit(actualLength);
            ByteBuffer encoded = ByteBuffer.allocate(FORMAT_HEADER_BYTES + actualLength);
            encoded.putInt(format.get(0));
            encoded.put(binary);
            cache.put(key, encoded.array());
            if (STORE_LOGGED.compareAndSet(false, true)) {
                IrisCacheLog.info("Saved the first OpenGL program binary to the persistent cache.");
            }
        } catch (IOException | RuntimeException failure) {
            IrisCacheLog.info("CACHE SAVE ERROR: {}. This program will be compiled again next launch.", failure.toString());
        }
    }
}

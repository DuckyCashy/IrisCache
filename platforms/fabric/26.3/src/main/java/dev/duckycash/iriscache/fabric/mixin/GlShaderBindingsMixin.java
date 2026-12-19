package dev.duckycash.iriscache.fabric.mixin;

import dev.duckycash.iriscache.cache.ProgramCacheKey;
import dev.duckycash.iriscache.IrisCacheLog;
import dev.duckycash.iriscache.cache.opengl.OpenGlProgramBinaryCache;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.opengl.GL11C;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * Hooks Iris 1.12's OpenGL shader binding constructor. Vulkan uses a separate
 * pipeline and is intentionally not intercepted by this mixin.
 */
@Mixin(targets = "net.irisshaders.iris.opengl.GlShaderBindings", remap = false)
abstract class GlShaderBindingsMixin {
    @Unique private boolean iriscache$restored;
    @Unique private String iriscache$key;

    @Redirect(
            remap = false,
            method = "<init>",
            at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/opengl/GlStateManager;glCreateProgram()I")
    )
    private int iriscache$createProgram(String name, @Coerce Object patchedShader) {
        int program = org.lwjgl.opengl.GL20C.glCreateProgram();
        iriscache$key = iriscache$createKey(name, patchedShader);
        OpenGlProgramBinaryCache.makeBinaryRetrievable(program);
        iriscache$restored = OpenGlProgramBinaryCache.restore(program, iriscache$key);
        return program;
    }

    @Redirect(
            remap = false,
            method = "<init>",
            at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/opengl/GlStateManager;glCompileShader(I)V")
    )
    private void iriscache$compileShader(int shader) {
        if (!iriscache$restored) org.lwjgl.opengl.GL20C.glCompileShader(shader);
    }


    @Redirect(
            remap = false,
            method = "<init>",
            at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/opengl/GlStateManager;glAttachShader(II)V")
    )
    private void iriscache$attachShader(int program, int shader) {
        if (!iriscache$restored) org.lwjgl.opengl.GL20C.glAttachShader(program, shader);
    }

    @Redirect(
            remap = false,
            method = "<init>",
            at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/opengl/GlStateManager;glLinkProgram(I)V")
    )
    private void iriscache$linkProgram(int program) {
        if (iriscache$restored) return;
        org.lwjgl.opengl.GL20C.glLinkProgram(program);
        OpenGlProgramBinaryCache.store(program, iriscache$key);
    }

    @Unique
    private static String iriscache$createKey(String name, Object patchedShader) {
        try {
            Method sourcesMethod;
            try {
                sourcesMethod = patchedShader.getClass().getMethod("sources");
            } catch (NoSuchMethodException missingPublicAccessor) {
                sourcesMethod = patchedShader.getClass().getDeclaredMethod("sources");
            }
            sourcesMethod.setAccessible(true);
            Object rawSources = sourcesMethod.invoke(patchedShader);
            if (!(rawSources instanceof Map<?, ?> sources)) {
                IrisCacheLog.info("CACHE KEY FAILURE: Iris returned no shader-source map (type: {}).", patchedShader == null ? "null" : patchedShader.getClass().getName());
                return null;
            }

            String vertex = null;
            String fragment = null;
            String geometry = null;
            StringBuilder otherStages = new StringBuilder();
            for (Map.Entry<?, ?> entry : sources.entrySet().stream()
                    .sorted(java.util.Comparator.comparing(entry -> String.valueOf(entry.getKey())))
                    .toList()) {
                String stage = String.valueOf(entry.getKey());
                String source = String.valueOf(entry.getValue());
                switch (stage) {
                    case "VERTEX" -> vertex = source;
                    case "FRAGMENT" -> fragment = source;
                    case "GEOMETRY" -> geometry = source;
                    default -> otherStages.append(stage).append('\n').append(source).append('\n');
                }
            }

            String irisVersion = FabricLoader.getInstance().getModContainer("iris")
                    .map(container -> container.getMetadata().getVersion().getFriendlyString())
                    .orElse("unknown");
            String minecraftVersion = System.getProperty("minecraft.version", irisVersion);
            String vendor = GL11C.glGetString(GL11C.GL_VENDOR);
            String renderer = GL11C.glGetString(GL11C.GL_RENDERER);
            String driver = GL11C.glGetString(GL11C.GL_VERSION)
                    + "|" + GL11C.glGetString(org.lwjgl.opengl.GL20C.GL_SHADING_LANGUAGE_VERSION);

            return new ProgramCacheKey(vertex, fragment,
                    (geometry == null ? "" : geometry) + otherStages,
                    name, irisVersion, minecraftVersion, vendor, renderer, driver, "OpenGL 4.1").value();
        } catch (ReflectiveOperationException | RuntimeException failure) {
            IrisCacheLog.info("CACHE KEY FAILURE: unable to extract Iris shader sources: {}", failure.toString());
            return null;
        }
    }
}

package dev.duckycash.iriscache.legacy.mixin;

import dev.duckycash.iriscache.cache.ProgramCacheKey;
import dev.duckycash.iriscache.cache.opengl.OpenGlProgramBinaryCache;
import net.fabricmc.loader.api.FabricLoader;
import net.irisshaders.iris.gl.shader.GlShader;
import net.minecraft.SharedConstants;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL20C;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.irisshaders.iris.gl.shader.ProgramCreator", remap = false)
abstract class ProgramCreatorMixin {
    @Unique
    private static final ThreadLocal<String> iriscache$key = new ThreadLocal<>();

    @Unique
    private static final ThreadLocal<Boolean> iriscache$restored = ThreadLocal.withInitial(() -> false);

    @Redirect(
            method = "create",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/opengl/GlStateManager;glCreateProgram()I"
            )
    )
    private static int iriscache$createProgram(String name, GlShader[] shaders) {
        int program = GL20C.glCreateProgram();
        String key = iriscache$createKey(name, shaders);

        OpenGlProgramBinaryCache.makeBinaryRetrievable(program);
        boolean restored = OpenGlProgramBinaryCache.restore(program, key);

        iriscache$key.set(key);
        iriscache$restored.set(restored);
        return program;
    }

    @Redirect(
            method = "create",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/opengl/GlStateManager;glAttachShader(II)V"
            )
    )
    private static void iriscache$attachShader(int program, int shader) {
        if (!iriscache$restored.get()) {
            GL20C.glAttachShader(program, shader);
        }
    }

    @Redirect(
            method = "create",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/opengl/GlStateManager;glLinkProgram(I)V"
            )
    )
    private static void iriscache$linkProgram(int program) {
        if (iriscache$restored.get()) {
            return;
        }

        GL20C.glLinkProgram(program);
        OpenGlProgramBinaryCache.store(program, iriscache$key.get());
    }

    @Redirect(
            method = "create",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/irisshaders/iris/gl/IrisRenderSystem;detachShader(II)V"
            )
    )
    private static void iriscache$detachShader(int program, int shader) {
        if (!iriscache$restored.get()) {
            GL20C.glDetachShader(program, shader);
        }
    }

    @Inject(method = "create", at = @At("RETURN"))
    private static void iriscache$clearThreadState(
            String name,
            GlShader[] shaders,
            CallbackInfoReturnable<Integer> cir
    ) {
        iriscache$key.remove();
        iriscache$restored.remove();
    }

    @Unique
    private static String iriscache$irisVersion() {
        return FabricLoader.getInstance().getModContainer("iris")
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown-iris-version");
    }

    @Unique
    private static String iriscache$createKey(String name, GlShader[] shaders) {
        try {
            String vertex = null;
            String fragment = null;
            String geometry = null;
            StringBuilder otherStages = new StringBuilder();

            for (GlShader shaderObject : shaders) {
                if (!(shaderObject instanceof ShaderSourceAccess shader)) {
                    return null;
                }

                String shaderName = shader.iriscache$getName();
                String source = shader.iriscache$getSource();
                if (shaderName == null || source == null) {
                    return null;
                }

                if (shaderName.endsWith(".vsh")) {
                    vertex = source;
                } else if (shaderName.endsWith(".fsh")) {
                    fragment = source;
                } else if (shaderName.endsWith(".gsh")) {
                    geometry = source;
                } else {
                    otherStages.append(shaderName).append('\n').append(source).append('\n');
                }
            }

            String vendor = GL11C.glGetString(GL11C.GL_VENDOR);
            String renderer = GL11C.glGetString(GL11C.GL_RENDERER);
            String driver = GL11C.glGetString(GL11C.GL_VERSION)
                    + "|" + GL20C.glGetString(GL20C.GL_SHADING_LANGUAGE_VERSION);

            return new ProgramCacheKey(
                    vertex,
                    fragment,
                    (geometry == null ? "" : geometry) + otherStages,
                    name,
                    iriscache$irisVersion(),
                    SharedConstants.getGameVersion().getName(),
                    vendor,
                    renderer,
                    driver,
                    "OpenGL"
            ).value();
        } catch (RuntimeException failure) {
            return null;
        }
    }
}

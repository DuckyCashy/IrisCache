package dev.duckycash.iriscache.legacy.mixin;

import net.irisshaders.iris.gl.shader.ShaderType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.irisshaders.iris.gl.shader.GlShader", remap = false)
abstract class GlShaderMixin implements ShaderSourceAccess {
    @Shadow
    @Final
    private String name;

    @Unique
    private String iriscache$source;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void iriscache$captureSource(
            ShaderType type,
            String shaderName,
            String source,
            CallbackInfo ci
    ) {
        this.iriscache$source = source;
    }

    @Override
    public String iriscache$getSource() {
        return iriscache$source;
    }

    @Override
    public String iriscache$getName() {
        return name;
    }
}

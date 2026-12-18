package dev.duckycash.iriscache.legacy.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Captures the source text passed into Iris' legacy GlShader constructor. */
@Mixin(targets = "net.irisshaders.iris.gl.shader.GlShader", remap = false)
abstract class GlShaderMixin implements ShaderSourceAccess {
    @Shadow(remap = false) @Final private String name;
    @Unique private String iriscache$source;

    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void iriscache$captureSource(@Coerce Object type, String shaderName, String source, CallbackInfo ci) {
        this.iriscache$source = source;
    }

    @Override
    public String iriscache$getSource() {
        return this.iriscache$source;
    }

    @Override
    public String iriscache$getName() {
        return this.name;
    }
}

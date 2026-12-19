package dev.duckycash.iriscache.legacy.mixin;
import dev.duckycash.iriscache.cache.ProgramCacheKey;
import dev.duckycash.iriscache.cache.opengl.OpenGlProgramBinaryCache;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL20C;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(targets="net.irisshaders.iris.gl.shader.ProgramCreator", remap=false)
abstract class ProgramCreatorMixin {
 @Unique private static final ThreadLocal<String> iriscache$key=new ThreadLocal<>();
 @Unique private static final ThreadLocal<Boolean> iriscache$restored=ThreadLocal.withInitial(()->false);
 @Redirect(remap=false,method="create",at=@At(value="INVOKE",target="Lcom/mojang/blaze3d/opengl/GlStateManager;glCreateProgram()I"))
 private static int iriscache$createProgram(String name,@Coerce Object[] shaders){int p=GL20C.glCreateProgram();String k=iriscache$key(name,shaders);OpenGlProgramBinaryCache.makeBinaryRetrievable(p);boolean r=OpenGlProgramBinaryCache.restore(p,k);iriscache$key.set(k);iriscache$restored.set(r);return p;}
 @Redirect(remap=false,method="create",at=@At(value="INVOKE",target="Lcom/mojang/blaze3d/opengl/GlStateManager;glAttachShader(II)V"))
 private static void iriscache$attach(int p,int s){if(!iriscache$restored.get())GL20C.glAttachShader(p,s);}
 @Redirect(remap=false,method="create",at=@At(value="INVOKE",target="Lcom/mojang/blaze3d/opengl/GlStateManager;glLinkProgram(I)V"))
 private static void iriscache$link(int p){if(iriscache$restored.get())return;GL20C.glLinkProgram(p);OpenGlProgramBinaryCache.store(p,iriscache$key.get());}
 @Redirect(remap=false,method="create",at=@At(value="INVOKE",target="Lnet/irisshaders/iris/gl/IrisRenderSystem;detachShader(II)V"))
 private static void iriscache$detach(int p,int s){if(!iriscache$restored.get())GL20C.glDetachShader(p,s);}
 @Inject(method="create",at=@At("RETURN"),remap=false)
 private static void iriscache$clear(String n,@Coerce Object[] s,CallbackInfoReturnable<Integer> ci){iriscache$key.remove();iriscache$restored.remove();}
 @Unique private static String iriscache$key(String name,Object[] shaders){try{String v=null,f=null,g=null;StringBuilder other=new StringBuilder();for(Object o:shaders){if(!(o instanceof ShaderSourceAccess a))return null;String n=a.iriscache$getName(),s=a.iriscache$getSource();if(n==null||s==null)return null;if(n.endsWith(".vsh"))v=s;else if(n.endsWith(".fsh"))f=s;else if(n.endsWith(".gsh"))g=s;else other.append(n).append('\n').append(s).append('\n');}String vendor=GL11C.glGetString(GL11C.GL_VENDOR),renderer=GL11C.glGetString(GL11C.GL_RENDERER),driver=GL11C.glGetString(GL11C.GL_VERSION)+"|"+GL20C.glGetString(GL20C.GL_SHADING_LANGUAGE_VERSION);return new ProgramCacheKey(v,f,(g==null?"":g)+other,name,"1.10.8+1.21.11","1.21.11",vendor,renderer,driver,"OpenGL").value();}catch(RuntimeException e){return null;}}
}

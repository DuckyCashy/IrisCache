package dev.duckycash.iriscache.legacy.mixin;

/** Internal bridge between Iris' shader object and the program cache mixin. */
public interface ShaderSourceAccess {
    String iriscache$getSource();
    String iriscache$getName();
}

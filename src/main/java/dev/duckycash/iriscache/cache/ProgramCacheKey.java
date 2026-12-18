package dev.duckycash.iriscache.cache;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** Builds a cache identity that must include every input capable of changing a GPU binary. */
public record ProgramCacheKey(String vertexSource, String fragmentSource, String geometrySource,
                              String shaderPackId, String irisVersion, String minecraftVersion,
                              String graphicsVendor, String graphicsRenderer, String driverVersion,
                              String backend) {
    public String value() {
        String joined = String.join("\u0000", safe(vertexSource), safe(fragmentSource), safe(geometrySource),
                safe(shaderPackId), safe(irisVersion), safe(minecraftVersion), safe(graphicsVendor),
                safe(graphicsRenderer), safe(driverVersion), safe(backend));
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(joined.getBytes(StandardCharsets.UTF_8))); }
        catch (NoSuchAlgorithmException exception) { throw new IllegalStateException(exception); }
    }
    private static String safe(String value) { return value == null ? "" : value; }
}

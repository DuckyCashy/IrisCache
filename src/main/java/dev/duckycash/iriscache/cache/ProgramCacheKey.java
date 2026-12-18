package dev.duckycash.iriscache.cache;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Builds a deterministic cache identity from every input that can change a GPU binary.
 * Each value is length-prefixed so delimiter characters inside user-controlled values
 * cannot produce ambiguous identities.
 */
public record ProgramCacheKey(String vertexSource, String fragmentSource, String geometrySource,
                              String shaderPackId, String irisVersion, String minecraftVersion,
                              String graphicsVendor, String graphicsRenderer, String driverVersion,
                              String backend) {
    public String value() {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            update(digest, vertexSource);
            update(digest, fragmentSource);
            update(digest, geometrySource);
            update(digest, shaderPackId);
            update(digest, irisVersion);
            update(digest, minecraftVersion);
            update(digest, graphicsVendor);
            update(digest, graphicsRenderer);
            update(digest, driverVersion);
            update(digest, backend);
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    private static void update(MessageDigest digest, String value) {
        byte[] bytes = (value == null ? "" : value).getBytes(StandardCharsets.UTF_8);
        digest.update(ByteBuffer.allocate(Integer.BYTES).putInt(bytes.length).array());
        digest.update(bytes);
    }
}

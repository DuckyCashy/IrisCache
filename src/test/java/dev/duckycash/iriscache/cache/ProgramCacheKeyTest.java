package dev.duckycash.iriscache.cache;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProgramCacheKeyTest {
    @Test
    void identicalInputsProduceIdenticalKeys() {
        ProgramCacheKey first = key("vertex", "fragment");
        ProgramCacheKey second = key("vertex", "fragment");
        assertEquals(first.value(), second.value());
    }

    @Test
    void changesToShaderSourceInvalidateKey() {
        assertNotEquals(key("vertex-a", "fragment").value(), key("vertex-b", "fragment").value());
    }

    @Test
    void delimiterCharactersCannotCreateAmbiguousKeys() {
        ProgramCacheKey first = key("vertex\u0000fragment", "shader");
        ProgramCacheKey second = key("vertex", "fragment\u0000shader");
        assertNotEquals(first.value(), second.value());
    }

    private static ProgramCacheKey key(String vertex, String fragment) {
        return new ProgramCacheKey(vertex, fragment, null, "pack", "iris", "minecraft",
                "vendor", "renderer", "driver", "OpenGL");
    }
}

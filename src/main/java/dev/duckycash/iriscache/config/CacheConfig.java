package dev.duckycash.iriscache.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class CacheConfig {
    private final Path file;
    private boolean enabled = true;
    private boolean automaticCleanup = true;
    private int expirationDays = 30;
    private long maxCacheSizeMb = 2048;

    private CacheConfig(Path file) { this.file = file; }

    public static CacheConfig load(Path file) throws IOException {
        CacheConfig config = new CacheConfig(file);
        if (Files.exists(file)) {
            Properties properties = new Properties();
            try (InputStream input = Files.newInputStream(file)) { properties.load(input); }
            config.enabled = Boolean.parseBoolean(properties.getProperty("cache.enabled", "true"));
            config.automaticCleanup = Boolean.parseBoolean(properties.getProperty("cache.automaticCleanup", "true"));
            config.expirationDays = parseInt(properties.getProperty("cache.expirationDays"), 30, 0, 3650);
            config.maxCacheSizeMb = parseLong(properties.getProperty("cache.maxSizeMb"), 2048, 64, 131072);
        }
        config.save();
        return config;
    }

    public synchronized void save() throws IOException {
        Files.createDirectories(file.getParent());
        Properties properties = new Properties();
        properties.setProperty("cache.enabled", Boolean.toString(enabled));
        properties.setProperty("cache.automaticCleanup", Boolean.toString(automaticCleanup));
        properties.setProperty("cache.expirationDays", Integer.toString(expirationDays));
        properties.setProperty("cache.maxSizeMb", Long.toString(maxCacheSizeMb));
        try (OutputStream output = Files.newOutputStream(file)) { properties.store(output, "IrisCache settings"); }
    }

    private static int parseInt(String value, int fallback, int min, int max) {
        try { return Math.max(min, Math.min(max, Integer.parseInt(value))); } catch (RuntimeException ignored) { return fallback; }
    }
    private static long parseLong(String value, long fallback, long min, long max) {
        try { return Math.max(min, Math.min(max, Long.parseLong(value))); } catch (RuntimeException ignored) { return fallback; }
    }

    public boolean enabled() { return enabled; }
    public boolean automaticCleanup() { return automaticCleanup; }
    public int expirationDays() { return expirationDays; }
    public long maxCacheSizeMb() { return maxCacheSizeMb; }
    public void setEnabled(boolean value) { enabled = value; }
    public void setAutomaticCleanup(boolean value) { automaticCleanup = value; }
    public void setExpirationDays(int value) { expirationDays = Math.max(0, Math.min(3650, value)); }
    public void setMaxCacheSizeMb(long value) { maxCacheSizeMb = Math.max(64, Math.min(131072, value)); }
}

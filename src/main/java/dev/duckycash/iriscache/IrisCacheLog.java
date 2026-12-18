package dev.duckycash.iriscache;

/**
 * Tiny logging bridge so the shared runtime does not depend on a loader API.
 * Each platform may replace the sink during initialization.
 */
public final class IrisCacheLog {
    @FunctionalInterface
    public interface Sink {
        void info(String message, Object... arguments);
    }

    private static volatile Sink sink = (message, arguments) -> { };

    private IrisCacheLog() { }

    public static void install(Sink logger) {
        sink = logger == null ? (message, arguments) -> { } : logger;
    }

    public static void info(String message, Object... arguments) {
        sink.info(message, arguments);
    }
}

package dev.duckycash.iriscache.integration;

import dev.duckycash.iriscache.IrisCacheClient;
import dev.duckycash.iriscache.config.CacheConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.io.IOException;

public final class IrisCacheScreen extends Screen {
    private final Screen parent;
    private ButtonWidget enabledButton;
    private ButtonWidget cleanupButton;
    private ButtonWidget expirationButton;
    private ButtonWidget sizeButton;
    private String status = "";

    public IrisCacheScreen(Screen parent) {
        super(Text.literal("IrisCache"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int left = this.width / 2 - 100;
        int top = this.height / 4;
        CacheConfig config = IrisCacheClient.config();
        if (config == null) return;

        enabledButton = addDrawableChild(ButtonWidget.builder(enabledText(config), button -> {
            config.setEnabled(!config.enabled()); refreshLabels(); save();
        }).dimensions(left, top, 200, 20).build());
        cleanupButton = addDrawableChild(ButtonWidget.builder(cleanupText(config), button -> {
            config.setAutomaticCleanup(!config.automaticCleanup()); refreshLabels(); save();
        }).dimensions(left, top + 26, 200, 20).build());
        expirationButton = addDrawableChild(ButtonWidget.builder(expirationText(config), button -> {
            int[] values = {7, 14, 30, 60, 90, 0};
            int next = 0;
            for (int i = 0; i < values.length; i++) if (values[i] == config.expirationDays()) next = values[(i + 1) % values.length];
            config.setExpirationDays(next); refreshLabels(); save();
        }).dimensions(left, top + 52, 200, 20).build());
        sizeButton = addDrawableChild(ButtonWidget.builder(sizeText(config), button -> {
            long[] values = {512, 1024, 2048, 4096, 8192};
            long next = values[0];
            for (int i = 0; i < values.length; i++) if (values[i] == config.maxCacheSizeMb()) next = values[(i + 1) % values.length];
            config.setMaxCacheSizeMb(next); refreshLabels(); save();
        }).dimensions(left, top + 78, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Clear cache"), button -> {
            try {
                if (IrisCacheClient.cache() != null) IrisCacheClient.cache().clear();
                status = "Cache cleared.";
            } catch (IOException exception) { status = "Could not clear cache: " + exception.getMessage(); }
        }).dimensions(left, top + 110, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> MinecraftClient.getInstance().setScreen(parent))
                .dimensions(left, this.height - 40, 200, 20).build());
    }

    private void refreshLabels() {
        CacheConfig config = IrisCacheClient.config();
        enabledButton.setMessage(enabledText(config));
        cleanupButton.setMessage(cleanupText(config));
        expirationButton.setMessage(expirationText(config));
        sizeButton.setMessage(sizeText(config));
    }

    private void save() {
        try { IrisCacheClient.config().save(); status = "Settings saved."; }
        catch (IOException exception) { status = "Could not save settings: " + exception.getMessage(); }
    }

    private static Text enabledText(CacheConfig c) { return Text.literal("Cache: " + (c.enabled() ? "Enabled" : "Disabled")); }
    private static Text cleanupText(CacheConfig c) { return Text.literal("Automatic cleanup: " + (c.automaticCleanup() ? "On" : "Off")); }
    private static Text expirationText(CacheConfig c) { return Text.literal("Expire after: " + (c.expirationDays() == 0 ? "Never" : c.expirationDays() + " days")); }
    private static Text sizeText(CacheConfig c) { return Text.literal("Maximum size: " + c.maxCacheSizeMb() + " MB"); }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 4 - 28, 0xFFFFFF);
        try {
            if (IrisCacheClient.cache() != null) {
                int entries = IrisCacheClient.cache().entryCount();
                double sizeMb = IrisCacheClient.cache().sizeBytes() / (1024.0 * 1024.0);
                context.drawCenteredTextWithShadow(this.textRenderer,
                        Text.literal("Cached entries: " + entries + "  |  Disk usage: " + String.format(java.util.Locale.ROOT, "%.1f MB", sizeMb)),
                        this.width / 2, this.height / 4 + 142, 0xAAAAAA);
            }
        } catch (IOException exception) {
            context.drawCenteredTextWithShadow(this.textRenderer,
                    Text.literal("Cache statistics unavailable"), this.width / 2, this.height / 4 + 142, 0xAAAAAA);
        }
        if (!status.isEmpty()) context.drawCenteredTextWithShadow(this.textRenderer, status, this.width / 2, this.height - 58, 0xAAAAAA);
    }
}

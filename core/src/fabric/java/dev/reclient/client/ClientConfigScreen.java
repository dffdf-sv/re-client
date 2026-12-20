package dev.reclient.client;

import dev.reclient.core.ClientConfig;
import dev.reclient.core.ClientEdition;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class ClientConfigScreen extends Screen {
    private final ClientEdition edition;
    private final ClientConfig config;

    public ClientConfigScreen(ClientEdition edition, ClientConfig config) {
        super(Text.literal("RE Client Settings"));
        this.edition = edition;
        this.config = config;
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(520, width - 30);
        int left = (width - panelWidth) / 2;
        int top = Math.max(42, (height - 350) / 2);
        int buttonWidth = panelWidth - 64;

        addDrawableChild(ButtonWidget.builder(Text.literal("Accent colour: " + config.getAccentColour()),
                button -> {
                    config.cycleAccentColour();
                    button.setMessage(Text.literal("Accent colour: " + config.getAccentColour()));
                }).dimensions(left + 32, top + 82, buttonWidth, 30).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("HUD backgrounds: "
                        + (config.isHudBackgroundEnabled() ? "ON" : "OFF")),
                button -> {
                    config.toggleHudBackground();
                    button.setMessage(Text.literal("HUD backgrounds: "
                            + (config.isHudBackgroundEnabled() ? "ON" : "OFF")));
                }).dimensions(left + 32, top + 122, buttonWidth, 30).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Clock format: "
                        + (config.is24HourClock() ? "24-hour" : "12-hour")),
                button -> {
                    config.toggleClockFormat();
                    button.setMessage(Text.literal("Clock format: "
                            + (config.is24HourClock() ? "24-hour" : "12-hour")));
                }).dimensions(left + 32, top + 162, buttonWidth, 30).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Coordinates: "
                        + (config.isDetailedCoordinates() ? "Decimals" : "Block values")),
                button -> {
                    config.toggleCoordinateFormat();
                    button.setMessage(Text.literal("Coordinates: "
                            + (config.isDetailedCoordinates() ? "Decimals" : "Block values")));
                }).dimensions(left + 32, top + 202, buttonWidth, 30).build());

        if (edition == ClientEdition.FULL) {
            addDrawableChild(ButtonWidget.builder(Text.literal("Zoom level: " + config.getZoomFov() + " FOV"),
                    button -> {
                        config.cycleZoomFov();
                        button.setMessage(Text.literal("Zoom level: " + config.getZoomFov() + " FOV"));
                    }).dimensions(left + 32, top + 242, buttonWidth, 30).build());
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Reset all client settings"),
                button -> {
                    config.resetAll();
                    clearAndInit();
                }).dimensions(left + 32, top + 282, buttonWidth, 30).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Back to client menu"),
                button -> client.setScreen(new ClientMenuScreen(edition, config)))
                .dimensions(left + 32, top + 322, buttonWidth, 30).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xD9080B12);
        int panelWidth = Math.min(520, width - 30);
        int left = (width - panelWidth) / 2;
        int top = Math.max(42, (height - 350) / 2);
        context.fill(left, top, left + panelWidth, top + 370, 0xF0121724);
        context.fill(left, top, left + panelWidth, top + 3,
                HudRenderer.parseColour(config.getAccentColour()));
        context.drawTextWithShadow(textRenderer, "CLIENT CONFIGURATION",
                left + 32, top + 25, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "Changes are stored in the client config file",
                left + 32, top + 48, 0xFF8F9AB0);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}

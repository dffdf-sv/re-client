package dev.reclient.client;

import dev.reclient.core.ClientConfig;
import dev.reclient.core.ClientEdition;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class HudEditorScreen extends Screen {
    private final ClientEdition edition;
    private final ClientConfig config;
    private String draggingId;
    private int dragOffsetX;
    private int dragOffsetY;

    public HudEditorScreen(ClientEdition edition, ClientConfig config) {
        super(Text.literal("RE Client HUD Editor"));
        this.edition = edition;
        this.config = config;
    }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("Reset layout"),
                button -> config.resetWidgetPositions())
                .dimensions(12, height - 38, 112, 26).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"),
                button -> client.setScreen(new ClientMenuScreen(edition, config)))
                .dimensions(width - 100, height - 38, 88, 26).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xB9080B12);
        context.fill(10, 10, width - 10, height - 50, 0x33121928);
        context.drawTextWithShadow(textRenderer, "HUD EDITOR",
                16, 16, HudRenderer.parseColour(config.getAccentColour()));
        context.drawTextWithShadow(textRenderer,
                "Drag widgets to move them. Visibility is controlled in the Modules page.",
                16, 30, 0xFFE0E6F2);
        HudRenderer.render(context, config, edition, true);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        if (button != 0) return false;

        var widgets = HudRenderer.collect(client, config, edition, true);
        for (int i = widgets.size() - 1; i >= 0; i--) {
            HudRenderer.Widget widget = widgets.get(i);
            if (mouseX >= widget.x() - 5 && mouseX <= widget.x() + widget.width() + 2
                    && mouseY >= widget.y() - 4 && mouseY <= widget.y() + widget.height() + 2) {
                draggingId = widget.id();
                dragOffsetX = (int) mouseX - widget.x();
                dragOffsetY = (int) mouseY - widget.y();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button,
                                double deltaX, double deltaY) {
        if (draggingId != null && button == 0) {
            config.setWidgetPosition(draggingId,
                    (int) mouseX - dragOffsetX, (int) mouseY - dragOffsetY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) draggingId = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}

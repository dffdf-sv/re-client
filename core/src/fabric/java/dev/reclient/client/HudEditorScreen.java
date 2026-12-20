package dev.reclient.client;

import dev.reclient.core.ClientConfig;
import dev.reclient.core.ClientEdition;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class HudEditorScreen extends Screen {
    private final ClientEdition edition;
    private final ClientConfig config;
    private String draggingId;
    private int dragOffsetX;
    private int dragOffsetY;
    private double dragMouseX;
    private double dragMouseY;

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
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        if (click.button() != GLFW.GLFW_MOUSE_BUTTON_1) return false;

        var widgets = HudRenderer.collect(client, config, edition, true);
        for (int i = widgets.size() - 1; i >= 0; i--) {
            HudRenderer.Widget widget = widgets.get(i);
            if (click.x() >= widget.x() - 5 && click.x() <= widget.x() + widget.width() + 2
                    && click.y() >= widget.y() - 4 && click.y() <= widget.y() + widget.height() + 2) {
                draggingId = widget.id();
                dragOffsetX = (int) click.x() - widget.x();
                dragOffsetY = (int) click.y() - widget.y();
                dragMouseX = click.x();
                dragMouseY = click.y();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (draggingId != null && click.button() == GLFW.GLFW_MOUSE_BUTTON_1) {
            dragMouseX += offsetX;
            dragMouseY += offsetY;
            config.setWidgetPosition(draggingId,
                    (int) dragMouseX - dragOffsetX, (int) dragMouseY - dragOffsetY);
            return true;
        }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (click.button() == GLFW.GLFW_MOUSE_BUTTON_1) draggingId = null;
        return super.mouseReleased(click);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}

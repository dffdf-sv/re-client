package dev.reclient.client;

import dev.reclient.core.ClientConfig;
import dev.reclient.core.ClientEdition;
import dev.reclient.core.ClientModule;
import dev.reclient.core.ModuleCatalog;
import dev.reclient.core.ModuleCategory;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;

public final class ClientMenuScreen extends Screen {
    private static final List<ModuleCategory> CATEGORIES = List.of(
            ModuleCategory.HUD, ModuleCategory.VISUAL,
            ModuleCategory.PERFORMANCE, ModuleCategory.GENERAL);

    private final ClientEdition edition;
    private final ClientConfig config;
    private ModuleCategory selectedCategory = ModuleCategory.HUD;

    public ClientMenuScreen(ClientEdition edition, ClientConfig config) {
        super(Text.literal(edition.displayName()));
        this.edition = edition;
        this.config = config;
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(620, width - 24);
        int panelHeight = Math.min(400, height - 24);
        int left = (width - panelWidth) / 2;
        int top = (height - panelHeight) / 2;

        for (int i = 0; i < CATEGORIES.size(); i++) {
            ModuleCategory category = CATEGORIES.get(i);
            int y = top + 72 + i * 38;
            addDrawableChild(ButtonWidget.builder(Text.literal(category.displayName()), button -> {
                selectedCategory = category;
                clearAndInit();
            }).dimensions(left + 12, y, 132, 28).build());
        }

        List<ClientModule> modules = ModuleCatalog.forEdition(edition).stream()
                .filter(module -> module.category() == selectedCategory)
                .toList();
        int contentX = left + 172;
        int contentWidth = panelWidth - 188;
        for (int i = 0; i < modules.size(); i++) {
            ClientModule module = modules.get(i);
            int y = top + 98 + i * 43;
            addDrawableChild(ButtonWidget.builder(
                    Text.literal(module.displayName() + "  " + (config.isEnabled(module) ? "ON" : "OFF")),
                    button -> {
                        config.setEnabled(module, !config.isEnabled(module));
                        button.setMessage(Text.literal(module.displayName() + "  "
                                + (config.isEnabled(module) ? "ON" : "OFF")));
                    }).dimensions(contentX, y, contentWidth, 34).build());
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
                .dimensions(left + panelWidth - 92, top + panelHeight - 38, 76, 24).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xA0080B12);
        int panelWidth = Math.min(620, width - 24);
        int panelHeight = Math.min(400, height - 24);
        int left = (width - panelWidth) / 2;
        int top = (height - panelHeight) / 2;

        context.fill(left, top, left + panelWidth, top + panelHeight, 0xF0141926);
        context.fill(left, top, left + panelWidth, top + 3, parseAccent(config.getAccentColour()));
        context.fill(left, top + 3, left + 156, top + panelHeight, 0xFF101521);
        context.fill(left + 156, top + 3, left + 157, top + panelHeight, 0xFF293044);
        context.drawTextWithShadow(textRenderer, edition.displayName(), left + 18, top + 17, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "RIGHT SHIFT  ·  CLIENT MENU",
                left + 18, top + 37, 0xFF9DA9C2);
        context.drawTextWithShadow(textRenderer, selectedCategory.displayName(),
                left + 172, top + 69, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "Settings save automatically",
                left + 172, top + panelHeight - 24, 0xFF78849B);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static int parseAccent(String colour) {
        try {
            return 0xFF000000 | Integer.parseInt(colour.substring(1), 16);
        } catch (RuntimeException ignored) {
            return 0xFF6C8CFF;
        }
    }
}

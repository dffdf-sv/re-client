package dev.reclient.client;

import dev.reclient.core.ClientConfig;
import dev.reclient.core.ClientEdition;
import dev.reclient.core.ClientModule;
import dev.reclient.core.ModuleCatalog;
import dev.reclient.core.ModuleCategory;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.Locale;

public final class ClientMenuScreen extends Screen {
    private static final List<ModuleCategory> CATEGORIES = List.of(
            ModuleCategory.HUD, ModuleCategory.VISUAL,
            ModuleCategory.PERFORMANCE, ModuleCategory.GENERAL);

    private final ClientEdition edition;
    private final ClientConfig config;
    private ModuleCategory selectedCategory = ModuleCategory.HUD;
    private String search = "";
    private boolean searching;
    private int scrollOffset;

    public ClientMenuScreen(ClientEdition edition, ClientConfig config) {
        super(Text.literal(edition.displayName()));
        this.edition = edition;
        this.config = config;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xD9080B12);
        int panelWidth = Math.min(760, width - 28);
        int panelHeight = Math.min(470, height - 28);
        int left = (width - panelWidth) / 2;
        int top = (height - panelHeight) / 2;
        int accent = HudRenderer.parseColour(config.getAccentColour());

        context.fill(left, top, left + panelWidth, top + panelHeight, 0xF0121724);
        context.fill(left, top, left + panelWidth, top + 3, accent);
        context.fill(left, top + 3, left + 174, top + panelHeight, 0xFF0D121D);
        context.fill(left + 174, top + 3, left + 175, top + panelHeight, 0xFF293348);

        context.drawTextWithShadow(textRenderer, "RE CLIENT", left + 22, top + 20, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, edition == ClientEdition.FULL ? "FULL EDITION" : "LITE EDITION",
                left + 22, top + 39, accent);
        context.drawTextWithShadow(textRenderer, "RIGHT SHIFT  ·  CLOSE",
                left + panelWidth - 160, top + 23, 0xFF8F9AB0);

        drawTab(context, left + 196, top + 54, 104, "MODULES", true, accent);
        drawTab(context, left + 308, top + 54, 112, "HUD EDITOR", false, accent);
        drawTab(context, left + 428, top + 54, 94, "CONFIG", false, accent);

        int navY = top + 112;
        for (ModuleCategory category : CATEGORIES) {
            boolean active = selectedCategory == category;
            if (active) {
                context.fill(left + 12, navY - 7, left + 160, navY + 24, 0xFF202B40);
                context.fill(left + 12, navY - 7, left + 15, navY + 24, accent);
            }
            context.drawTextWithShadow(textRenderer, category.displayName(),
                    left + 27, navY + 3, active ? 0xFFFFFFFF : 0xFF97A3B9);
            navY += 39;
        }

        int contentX = left + 198;
        int contentWidth = panelWidth - 220;
        context.fill(contentX, top + 91, contentX + contentWidth, top + 119, 0xFF1C2535);
        String searchText = searching ? search + "_" : (search.isEmpty() ? "Search modules..." : search);
        context.drawTextWithShadow(textRenderer, "⌕", contentX + 9, top + 101, accent);
        context.drawTextWithShadow(textRenderer, searchText, contentX + 27, top + 101,
                search.isEmpty() && !searching ? 0xFF7F8BA2 : 0xFFFFFFFF);

        List<ClientModule> filtered = filteredModules();
        int rowY = top + 132;
        int rowsVisible = Math.max(1, (panelHeight - 184) / 49);
        if (filtered.isEmpty()) {
            context.drawTextWithShadow(textRenderer, "No matching modules in this category.",
                    contentX + 12, rowY + 12, 0xFF9AA5BA);
        } else {
            for (int i = scrollOffset; i < Math.min(filtered.size(), scrollOffset + rowsVisible); i++) {
                ClientModule module = filtered.get(i);
                int y = rowY + (i - scrollOffset) * 49;
                boolean enabled = config.isEnabled(module);
                context.fill(contentX, y, contentX + contentWidth, y + 42, 0xFF1A2231);
                context.drawTextWithShadow(textRenderer, module.displayName(),
                        contentX + 12, y + 8, 0xFFFFFFFF);
                context.drawTextWithShadow(textRenderer, module.description(),
                        contentX + 12, y + 24, 0xFF919DB2);
                int toggleX = contentX + contentWidth - 62;
                context.fill(toggleX, y + 11, toggleX + 49, y + 31,
                        enabled ? accent : 0xFF414B5F);
                context.drawTextWithShadow(textRenderer, enabled ? "ON" : "OFF",
                        toggleX + 13, y + 17, 0xFFFFFFFF);
            }
        }

        context.drawTextWithShadow(textRenderer, filtered.size() + " MODULES",
                contentX, top + panelHeight - 28, 0xFF748097);
        context.drawTextWithShadow(textRenderer, "Settings are saved automatically",
                contentX + contentWidth - 202, top + panelHeight - 28, 0xFF748097);
        super.render(context, mouseX, mouseY, delta);
    }

    private void drawTab(DrawContext context, int x, int y, int tabWidth,
                         String label, boolean active, int accent) {
        context.fill(x, y, x + tabWidth, y + 28, active ? 0xFF26324A : 0xFF1A2231);
        if (active) context.fill(x, y + 26, x + tabWidth, y + 28, accent);
        context.drawTextWithShadow(textRenderer, label, x + 12, y + 10,
                active ? 0xFFFFFFFF : 0xFF9AA5BA);
    }

    private List<ClientModule> filteredModules() {
        String needle = search.toLowerCase(Locale.ROOT).trim();
        return ModuleCatalog.forEdition(edition).stream()
                .filter(module -> module.category() == selectedCategory)
                .filter(module -> needle.isEmpty()
                        || module.displayName().toLowerCase(Locale.ROOT).contains(needle)
                        || module.description().toLowerCase(Locale.ROOT).contains(needle))
                .toList();
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == GLFW.GLFW_MOUSE_BUTTON_1) {
            double mouseX = click.x();
            double mouseY = click.y();
            int panelWidth = Math.min(760, width - 28);
            int panelHeight = Math.min(470, height - 28);
            int left = (width - panelWidth) / 2;
            int top = (height - panelHeight) / 2;

            if (mouseY >= top + 54 && mouseY <= top + 82) {
                if (mouseX >= left + 308 && mouseX <= left + 420) {
                    client.setScreen(new HudEditorScreen(edition, config));
                    return true;
                }
                if (mouseX >= left + 428 && mouseX <= left + 522) {
                    client.setScreen(new ClientConfigScreen(edition, config));
                    return true;
                }
            }

            int navY = top + 112;
            for (ModuleCategory category : CATEGORIES) {
                if (mouseX >= left + 12 && mouseX <= left + 160
                        && mouseY >= navY - 7 && mouseY <= navY + 24) {
                    selectedCategory = category;
                    scrollOffset = 0;
                    return true;
                }
                navY += 39;
            }

            int contentX = left + 198;
            int contentWidth = panelWidth - 220;
            if (mouseX >= contentX && mouseX <= contentX + contentWidth
                    && mouseY >= top + 91 && mouseY <= top + 119) {
                searching = true;
                return true;
            }

            int rowY = top + 132;
            int rowsVisible = Math.max(1, (panelHeight - 184) / 49);
            List<ClientModule> filtered = filteredModules();
            for (int i = scrollOffset; i < Math.min(filtered.size(), scrollOffset + rowsVisible); i++) {
                int y = rowY + (i - scrollOffset) * 49;
                if (mouseX >= contentX && mouseX <= contentX + contentWidth
                        && mouseY >= y && mouseY <= y + 42) {
                    ClientModule module = filtered.get(i);
                    config.setEnabled(module, !config.isEnabled(module));
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY,
                                 double horizontalAmount, double verticalAmount) {
        int count = filteredModules().size();
        int panelHeight = Math.min(470, height - 28);
        int visible = Math.max(1, (panelHeight - 184) / 49);
        scrollOffset = Math.max(0, Math.min(Math.max(0, count - visible),
                scrollOffset - (int) Math.signum(verticalAmount)));
        return true;
    }

    @Override
    public boolean charTyped(CharInput input) {
        int codePoint = input.codepoint();
        if (searching && !Character.isISOControl(codePoint)) {
            search += new String(Character.toChars(codePoint));
            scrollOffset = 0;
            return true;
        }
        return super.charTyped(input);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (searching && input.key() == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            scrollOffset = 0;
            return true;
        }
        if (input.key() == GLFW.GLFW_KEY_ESCAPE && searching) {
            searching = false;
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}

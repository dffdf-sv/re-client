package dev.reclient.client;

import dev.reclient.core.ClientConfig;
import dev.reclient.core.ClientEdition;
import dev.reclient.core.ClientModule;
import dev.reclient.core.ModuleCatalog;
import dev.reclient.core.ModuleCategory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class HudRenderer {
    public record Widget(String id, List<String> lines, int x, int y, int width, int height) {}

    private HudRenderer() {}

    public static List<Widget> collect(MinecraftClient client, ClientConfig config,
                                       ClientEdition edition, boolean editorPreview) {
        List<Widget> widgets = new ArrayList<>();
        int defaultY = 10;
        for (ClientModule module : ModuleCatalog.forEdition(edition)) {
            if (module.category() != ModuleCategory.HUD && !module.id().equals("memory")) continue;
            if (!editorPreview && !config.isEnabled(module)) continue;
            List<String> lines = widgetLines(client, config, module.id());
            if (lines.isEmpty()) continue;
            int width = 0;
            for (String line : lines) width = Math.max(width, client.textRenderer.getWidth(line));
            int height = lines.size() * 13 + 6;
            widgets.add(new Widget(module.id(), lines,
                    config.getWidgetX(module.id(), 10),
                    config.getWidgetY(module.id(), defaultY),
                    width + 10, height));
            defaultY += height + 5;
        }
        return widgets;
    }

    private static List<String> widgetLines(MinecraftClient client, ClientConfig config, String id) {
        if (client.player == null || client.world == null) {
            return switch (id) {
                case "fps" -> List.of("FPS  144");
                case "coordinates" -> List.of("XYZ  120 / 64 / -32");
                case "direction" -> List.of("Facing  NORTH");
                case "keystrokes" -> List.of("W  A  S  D  SPACE");
                case "armor" -> List.of("Armor  4/4");
                case "item_info" -> List.of("Held Item  Diamond Pickaxe");
                case "speed" -> List.of("Speed  0.00 m/s");
                case "biome" -> List.of("Biome  Plains");
                case "clock" -> List.of("Time  12:00:00");
                case "ping" -> List.of("Ping  24 ms");
                case "world_time" -> List.of("World  12:00");
                case "memory" -> List.of("Memory  1024 / 4096 MB");
                default -> List.of();
            };
        }

        return switch (id) {
            case "fps" -> List.of("FPS  " + client.getCurrentFps());
            case "coordinates" -> {
                if (config.isDetailedCoordinates()) {
                    yield List.of(String.format(Locale.ROOT, "XYZ  %.1f / %.1f / %.1f",
                            client.player.getX(), client.player.getY(), client.player.getZ()));
                }
                yield List.of("XYZ  " + client.player.getBlockX() + " / "
                        + client.player.getBlockY() + " / " + client.player.getBlockZ());
            }
            case "direction" -> {
                Direction facing = client.player.getHorizontalFacing();
                yield List.of("Facing  " + facing.asString().toUpperCase(Locale.ROOT));
            }
            case "keystrokes" -> List.of(
                    key(client.options.forwardKey.isPressed(), "W") + "  "
                            + key(client.options.jumpKey.isPressed(), "SPACE"),
                    key(client.options.leftKey.isPressed(), "A") + "  "
                            + key(client.options.backKey.isPressed(), "S") + "  "
                            + key(client.options.rightKey.isPressed(), "D")
            );
            case "armor" -> {
                int equipped = 0;
                for (EquipmentSlot slot : List.of(
                        EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                        EquipmentSlot.LEGS, EquipmentSlot.FEET)) {
                    if (!client.player.getEquippedStack(slot).isEmpty()) equipped++;
                }
                yield List.of("Armor  " + equipped + "/4 pieces");
            }
            case "item_info" -> {
                ItemStack stack = client.player.getMainHandStack();
                if (stack.isEmpty()) yield List.of("Held Item  Empty");
                String name = stack.getName().getString();
                if (stack.isDamageable()) {
                    int remaining = Math.max(0, stack.getMaxDamage() - stack.getDamage());
                    yield List.of(name, "Durability  " + remaining + "/" + stack.getMaxDamage());
                }
                yield List.of(name + "  x" + stack.getCount());
            }
            case "speed" -> List.of(String.format(Locale.ROOT, "Speed  %.2f m/s",
                    client.player.getVelocity().horizontalLength() * 20.0));
            case "biome" -> {
                String biome = client.world.getBiome(client.player.getBlockPos()).getKey()
                        .map(key -> key.getValue().getPath()).orElse("unknown");
                yield List.of("Biome  " + biome.replace('_', ' '));
            }
            case "clock" -> {
                DateTimeFormatter format = DateTimeFormatter.ofPattern(
                        config.is24HourClock() ? "HH:mm:ss" : "h:mm:ss a", Locale.getDefault());
                yield List.of("Time  " + LocalTime.now().format(format));
            }
            case "ping" -> {
                PlayerListEntry entry = client.getNetworkHandler() == null ? null
                        : client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
                yield entry == null ? List.of("Ping  --")
                        : List.of("Ping  " + entry.getLatency() + " ms");
            }
            case "world_time" -> {
                long ticks = Math.floorMod(client.world.getTimeOfDay(), 24000);
                int hour = (int) ((ticks / 1000 + 6) % 24);
                int minute = (int) ((ticks % 1000) * 60 / 1000);
                yield List.of(String.format(Locale.ROOT, "World  %02d:%02d", hour, minute));
            }
            case "memory" -> {
                Runtime runtime = Runtime.getRuntime();
                long used = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);
                long max = runtime.maxMemory() / (1024 * 1024);
                yield List.of("Memory  " + used + " / " + max + " MB");
            }
            default -> List.of();
        };
    }

    private static String key(boolean pressed, String name) {
        return pressed ? "[" + name + "]" : " " + name + " ";
    }

    public static void render(DrawContext context, ClientConfig config, ClientEdition edition,
                              boolean editorPreview) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!editorPreview && client.options.hudHidden) return;
        int accent = parseColour(config.getAccentColour());

        if (edition == ClientEdition.FULL && config.isEnabled("crosshair", false)) {
            int centerX = context.getScaledWindowWidth() / 2;
            int centerY = context.getScaledWindowHeight() / 2;
            context.fill(centerX - 1, centerY - 6, centerX + 2, centerY + 7, accent);
            context.fill(centerX - 6, centerY - 1, centerX + 7, centerY + 2, accent);
            context.fill(centerX - 2, centerY - 2, centerX + 3, centerY + 3, 0xFF101521);
        }

        for (Widget widget : collect(client, config, edition, editorPreview)) {
            if (config.isHudBackgroundEnabled() || editorPreview) {
                context.fill(widget.x() - 4, widget.y() - 3,
                        widget.x() + widget.width(), widget.y() + widget.height(),
                        config.isHudBackgroundEnabled() ? 0xA5101521 : 0x00000000);
            }
            if (editorPreview) {
                context.fill(widget.x() - 5, widget.y() - 4,
                        widget.x() + widget.width() + 1, widget.y() - 3, accent);
                context.fill(widget.x() - 5, widget.y() + widget.height(),
                        widget.x() + widget.width() + 1, widget.y() + widget.height() + 1, accent);
                context.fill(widget.x() - 5, widget.y() - 4,
                        widget.x() - 4, widget.y() + widget.height() + 1, accent);
                context.fill(widget.x() + widget.width(), widget.y() - 4,
                        widget.x() + widget.width() + 1, widget.y() + widget.height() + 1, accent);
            }
            int lineY = widget.y();
            for (String line : widget.lines()) {
                context.drawTextWithShadow(client.textRenderer, line, widget.x(), lineY, 0xFFFFFFFF);
                lineY += 13;
            }
        }
    }

    public static int parseColour(String colour) {
        try {
            return 0xFF000000 | Integer.parseInt(colour.substring(1), 16);
        } catch (RuntimeException ignored) {
            return 0xFF6C8CFF;
        }
    }
}

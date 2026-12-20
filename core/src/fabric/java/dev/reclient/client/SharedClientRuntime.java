package dev.reclient.client;

import dev.reclient.core.ClientConfig;
import dev.reclient.core.ClientEdition;
import dev.reclient.core.ClientModule;
import dev.reclient.core.ModuleCatalog;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import org.lwjgl.glfw.GLFW;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class SharedClientRuntime {
    private SharedClientRuntime() {}

    public static void initialize(ClientEdition edition) {
        ClientConfig config = new ClientConfig(
                FabricLoader.getInstance().getConfigDir().resolve("re-client.properties"));

        KeyBinding openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.reclient.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.create(Identifier.of("reclient", "client"))
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ClientMenuScreen(edition, config));
                } else if (client.currentScreen instanceof ClientMenuScreen) {
                    client.setScreen(null);
                }
            }
        });

        HudElementRegistry.addLast(Identifier.of("reclient", "custom_hud"),
                (context, tickCounter) -> renderHud(context, config, edition));
    }

    private static void renderHud(net.minecraft.client.gui.DrawContext context,
                                  ClientConfig config, ClientEdition edition) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.options.hudHidden) return;

        List<String> lines = new ArrayList<>();
        for (ClientModule module : ModuleCatalog.forEdition(edition)) {
            if (!config.isEnabled(module)) continue;
            switch (module.id()) {
                case "fps" -> lines.add("FPS  " + client.getCurrentFps());
                case "coordinates" -> lines.add(String.format(Locale.ROOT,
                        "XYZ  %.1f / %.1f / %.1f",
                        client.player.getX(), client.player.getY(), client.player.getZ()));
                case "direction" -> {
                    Direction facing = client.player.getHorizontalFacing();
                    lines.add("Facing  " + facing.asString().toUpperCase(Locale.ROOT));
                }
                case "biome" -> {
                    String biome = client.world.getBiome(client.player.getBlockPos())
                            .getKey()
                            .map(key -> key.getValue().getPath())
                            .orElse("unknown");
                    lines.add("Biome  " + biome);
                }
                case "clock" -> lines.add("Time  " +
                        LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
                case "ping" -> {
                    var handler = client.getNetworkHandler();
                    var entry = handler == null ? null
                            : handler.getPlayerListEntry(client.player.getUuid());
                    if (entry != null) lines.add("Ping  " + entry.getLatency() + " ms");
                }
                default -> { }
            }
        }

        int x = config.getHudX();
        int y = config.getHudY();
        for (String line : lines) {
            int textWidth = client.textRenderer.getWidth(line);
            context.fill(x - 4, y - 3, x + textWidth + 4, y + 12, 0x990B1020);
            context.drawTextWithShadow(client.textRenderer, line, x, y, 0xFFFFFFFF);
            y += 14;
        }
    }
}

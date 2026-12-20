package dev.reclient.client;

import dev.reclient.core.ClientConfig;
import dev.reclient.core.ClientEdition;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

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
        KeyBinding zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.reclient.zoom",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                KeyBinding.Category.create(Identifier.of("reclient", "client"))
        ));

        int[] originalFov = {70};
        boolean[] zooming = {false};

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ClientMenuScreen(edition, config));
                } else if (client.currentScreen instanceof ClientMenuScreen) {
                    client.setScreen(null);
                }
            }

            boolean zoomRequested = edition == ClientEdition.FULL
                    && config.isEnabled("zoom", false)
                    && zoomKey.isPressed()
                    && client.currentScreen == null;
            if (zoomRequested && !zooming[0]) {
                originalFov[0] = client.options.getFov().getValue();
                client.options.getFov().setValue(config.getZoomFov());
                zooming[0] = true;
            } else if (!zoomRequested && zooming[0]) {
                client.options.getFov().setValue(originalFov[0]);
                zooming[0] = false;
            }

            if (edition == ClientEdition.FULL && client.player != null
                    && config.isEnabled("toggle_sprint", false)) {
                boolean canSprint = client.options.forwardKey.isPressed()
                        && !client.options.sneakKey.isPressed()
                        && !client.player.isUsingItem();
                client.player.setSprinting(canSprint);
            }
        });

        HudElementRegistry.addLast(Identifier.of("reclient", "custom_hud"),
                (context, tickCounter) -> HudRenderer.render(context, config, edition, false));
    }
}

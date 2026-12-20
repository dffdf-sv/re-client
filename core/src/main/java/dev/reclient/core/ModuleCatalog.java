package dev.reclient.core;

import java.util.List;

public final class ModuleCatalog {
    private static final List<ClientModule> LITE_MODULES = List.of(
            new ClientModule("fps", "FPS", ModuleCategory.HUD, "Show your current frame rate.", true),
            new ClientModule("coordinates", "Coordinates", ModuleCategory.HUD, "Show your X, Y and Z position.", true),
            new ClientModule("direction", "Direction", ModuleCategory.HUD, "Show the direction you are facing.", true),
            new ClientModule("keystrokes", "Keystrokes", ModuleCategory.HUD, "Show movement and jump keys.", false),
            new ClientModule("armor", "Armor Status", ModuleCategory.HUD, "Show equipped armor pieces.", false),
            new ClientModule("item_info", "Held Item", ModuleCategory.HUD, "Show your main-hand item and durability.", false),
            new ClientModule("speed", "Speed", ModuleCategory.HUD, "Show horizontal movement speed.", false)
    );

    private static final List<ClientModule> FULL_MODULES = List.of(
            new ClientModule("fps", "FPS", ModuleCategory.HUD, "Show your current frame rate.", true),
            new ClientModule("coordinates", "Coordinates", ModuleCategory.HUD, "Show your X, Y and Z position.", true),
            new ClientModule("direction", "Direction", ModuleCategory.HUD, "Show the direction you are facing.", true),
            new ClientModule("keystrokes", "Keystrokes", ModuleCategory.HUD, "Show movement and jump keys.", false),
            new ClientModule("armor", "Armor Status", ModuleCategory.HUD, "Show equipped armor pieces.", false),
            new ClientModule("item_info", "Held Item", ModuleCategory.HUD, "Show your main-hand item and durability.", false),
            new ClientModule("speed", "Speed", ModuleCategory.HUD, "Show horizontal movement speed.", false),
            new ClientModule("biome", "Biome", ModuleCategory.HUD, "Show the biome you are standing in.", false),
            new ClientModule("clock", "Clock", ModuleCategory.HUD, "Show your local time.", false),
            new ClientModule("ping", "Ping", ModuleCategory.HUD, "Show your server latency.", false),
            new ClientModule("world_time", "World Time", ModuleCategory.HUD, "Show in-game world time.", false),
            new ClientModule("memory", "Memory", ModuleCategory.PERFORMANCE, "Show Java memory usage.", false),
            new ClientModule("crosshair", "Custom Crosshair", ModuleCategory.VISUAL, "Draw an accent-colour crosshair.", false),
            new ClientModule("zoom", "Zoom", ModuleCategory.VISUAL, "Hold C to zoom while enabled.", false),
            new ClientModule("toggle_sprint", "Toggle Sprint", ModuleCategory.GENERAL, "Sprint automatically while moving forward.", false)
    );

    private ModuleCatalog() {}

    public static List<ClientModule> forEdition(ClientEdition edition) {
        return edition == ClientEdition.FULL ? FULL_MODULES : LITE_MODULES;
    }
}

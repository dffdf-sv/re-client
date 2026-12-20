package dev.reclient.core;

import java.util.List;

public final class ModuleCatalog {
    private static final List<ClientModule> LITE_MODULES = List.of(
            new ClientModule("fps", "FPS", ModuleCategory.HUD, "Display the current frame rate.", true),
            new ClientModule("coordinates", "Coordinates", ModuleCategory.HUD, "Display your X, Y and Z position.", true),
            new ClientModule("direction", "Direction", ModuleCategory.HUD, "Display the direction you are facing.", true)
    );

    private static final List<ClientModule> FULL_MODULES = List.of(
            new ClientModule("fps", "FPS", ModuleCategory.HUD, "Display the current frame rate.", true),
            new ClientModule("coordinates", "Coordinates", ModuleCategory.HUD, "Display your X, Y and Z position.", true),
            new ClientModule("direction", "Direction", ModuleCategory.HUD, "Display the direction you are facing.", true),
            new ClientModule("biome", "Biome", ModuleCategory.HUD, "Display the current biome.", false),
            new ClientModule("clock", "Clock", ModuleCategory.HUD, "Display your local time.", false),
            new ClientModule("ping", "Ping", ModuleCategory.HUD, "Display your latency to the connected server.", false)
    );

    private ModuleCatalog() {
    }

    public static List<ClientModule> forEdition(ClientEdition edition) {
        return edition == ClientEdition.FULL ? FULL_MODULES : LITE_MODULES;
    }
}

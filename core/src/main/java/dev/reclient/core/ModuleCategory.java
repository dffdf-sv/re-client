package dev.reclient.core;

public enum ModuleCategory {
    HUD("HUD"),
    VISUAL("Visual"),
    PERFORMANCE("Performance"),
    GENERAL("General");

    private final String displayName;

    ModuleCategory(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}

package dev.reclient.core;

public enum ClientEdition {
    LITE("RE Client Lite"),
    FULL("RE Client Full");

    private final String displayName;

    ClientEdition(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}

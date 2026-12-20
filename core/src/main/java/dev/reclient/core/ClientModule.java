package dev.reclient.core;

import java.util.Objects;

public record ClientModule(
        String id,
        String displayName,
        ModuleCategory category,
        String description,
        boolean defaultEnabled
) {
    public ClientModule {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(displayName, "displayName");
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(description, "description");
        if (!id.matches("[a-z0-9_.-]+")) {
            throw new IllegalArgumentException("Invalid module id: " + id);
        }
    }
}

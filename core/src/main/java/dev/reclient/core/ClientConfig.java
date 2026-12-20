package dev.reclient.core;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class ClientConfig {
    private static final Logger LOGGER = Logger.getLogger("RE Client");
    private final Path file;
    private final Properties values = new Properties();

    public ClientConfig(Path file) {
        this.file = file;
        load();
    }

    private synchronized void load() {
        if (!Files.isRegularFile(file)) return;
        try (InputStream input = Files.newInputStream(file)) {
            values.load(input);
        } catch (IOException exception) {
            LOGGER.log(Level.WARNING, "Could not read RE Client config; defaults will be used.", exception);
        }
    }

    public synchronized boolean isEnabled(ClientModule module) {
        return Boolean.parseBoolean(values.getProperty("module." + module.id(),
                Boolean.toString(module.defaultEnabled())));
    }

    public synchronized void setEnabled(ClientModule module, boolean enabled) {
        values.setProperty("module." + module.id(), Boolean.toString(enabled));
        save();
    }

    public synchronized String getAccentColour() {
        return values.getProperty("appearance.accent", "#6C8CFF");
    }

    public synchronized void setAccentColour(String colour) {
        if (colour == null || !colour.matches("#[0-9a-fA-F]{6}")) {
            throw new IllegalArgumentException("Accent colour must be a six-digit hex colour.");
        }
        values.setProperty("appearance.accent", colour);
        save();
    }

    public synchronized int getHudX() {
        return getInt("hud.x", 10);
    }

    public synchronized int getHudY() {
        return getInt("hud.y", 10);
    }

    public synchronized void setHudPosition(int x, int y) {
        values.setProperty("hud.x", Integer.toString(Math.max(0, x)));
        values.setProperty("hud.y", Integer.toString(Math.max(0, y)));
        save();
    }

    private int getInt(String key, int fallback) {
        try {
            return Integer.parseInt(values.getProperty(key, Integer.toString(fallback)));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private synchronized void save() {
        try {
            Path parent = file.getParent();
            if (parent != null) Files.createDirectories(parent);
            try (OutputStream output = Files.newOutputStream(file)) {
                values.store(output, "RE Client settings");
            }
        } catch (IOException exception) {
            LOGGER.log(Level.WARNING, "Could not save RE Client config.", exception);
        }
    }
}

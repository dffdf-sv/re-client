package dev.reclient.core;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class ClientConfig {
    private static final Logger LOGGER = Logger.getLogger("RE Client");
    private static final List<String> ACCENTS = List.of(
            "#6C8CFF", "#32D6A0", "#FFB454", "#E879F9", "#F87171", "#E5E7EB"
    );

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
        return isEnabled(module.id(), module.defaultEnabled());
    }

    public synchronized boolean isEnabled(String id, boolean fallback) {
        return Boolean.parseBoolean(values.getProperty("module." + id, Boolean.toString(fallback)));
    }

    public synchronized void setEnabled(ClientModule module, boolean enabled) {
        setEnabled(module.id(), enabled);
    }

    public synchronized void setEnabled(String id, boolean enabled) {
        values.setProperty("module." + id, Boolean.toString(enabled));
        save();
    }

    public synchronized String getAccentColour() {
        return values.getProperty("appearance.accent", ACCENTS.get(0));
    }

    public synchronized void cycleAccentColour() {
        int current = ACCENTS.indexOf(getAccentColour());
        values.setProperty("appearance.accent", ACCENTS.get((current + 1) % ACCENTS.size()));
        save();
    }

    public synchronized boolean isHudBackgroundEnabled() {
        return Boolean.parseBoolean(values.getProperty("hud.background", "true"));
    }

    public synchronized void toggleHudBackground() {
        values.setProperty("hud.background", Boolean.toString(!isHudBackgroundEnabled()));
        save();
    }

    public synchronized boolean is24HourClock() {
        return Boolean.parseBoolean(values.getProperty("clock.24hour", "true"));
    }

    public synchronized void toggleClockFormat() {
        values.setProperty("clock.24hour", Boolean.toString(!is24HourClock()));
        save();
    }

    public synchronized boolean isDetailedCoordinates() {
        return Boolean.parseBoolean(values.getProperty("hud.coordinates.decimals", "true"));
    }

    public synchronized void toggleCoordinateFormat() {
        values.setProperty("hud.coordinates.decimals", Boolean.toString(!isDetailedCoordinates()));
        save();
    }

    public synchronized int getZoomFov() {
        try {
            return Integer.parseInt(values.getProperty("visual.zoom.fov", "30"));
        } catch (NumberFormatException ignored) {
            return 30;
        }
    }

    public synchronized void cycleZoomFov() {
        int current = getZoomFov();
        values.setProperty("visual.zoom.fov", Integer.toString(current == 20 ? 30 : current == 30 ? 40 : 20));
        save();
    }

    public synchronized int getWidgetX(String id, int fallback) {
        return getInt("hud.widget." + id + ".x", fallback);
    }

    public synchronized int getWidgetY(String id, int fallback) {
        return getInt("hud.widget." + id + ".y", fallback);
    }

    public synchronized void setWidgetPosition(String id, int x, int y) {
        values.setProperty("hud.widget." + id + ".x", Integer.toString(Math.max(0, x)));
        values.setProperty("hud.widget." + id + ".y", Integer.toString(Math.max(0, y)));
        save();
    }

    public synchronized void resetWidgetPositions() {
        values.keySet().removeIf(key -> key.toString().startsWith("hud.widget."));
        save();
    }

    public synchronized void resetAll() {
        values.clear();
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

    public Path getFile() {
        return file;
    }
}

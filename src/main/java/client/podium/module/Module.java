package client.podium.module;
import client.podium.notification.NotificationManager;

import client.podium.PodiumClient;
import client.podium.setting.KeybindSetting;
import client.podium.setting.Setting;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Module {
    private final String name;
    private final String description;
    private final Category category;

    private boolean enabled;
    private boolean visible = true;

    public final KeybindSetting keybind;
    private final List<Setting<?>> settings = new ArrayList<>();
    private final List<Setting<?>> settingsView = Collections.unmodifiableList(settings);

    protected Module(String name, String description, Category category) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Module name cannot be blank");
        }
        if (category == null) {
            throw new IllegalArgumentException("Module category cannot be null");
        }

        this.name = name;
        this.description = description == null ? "" : description;
        this.category = category;
        this.keybind = new KeybindSetting("Keybind", GLFW.GLFW_KEY_UNKNOWN);
    }

    protected void onEnable() {}
    protected void onDisable() {}
    protected void onLoad() {}
    protected void onUnload() {}

    public String getName() { return name; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public boolean isEnabled() { return enabled; }
    public boolean isVisible() { return visible; }
    public KeybindSetting getKeybind() { return keybind; }
    public void setVisible(boolean visible) { this.visible = visible; }

    public List<Setting<?>> getSettings() {
        return settingsView;
    }

    public <T extends Setting<?>> T getSetting(String settingName) {
        if (settingName == null) {
            return null;
        }
        for (Setting<?> setting : settings) {
            if (setting.getName().equalsIgnoreCase(settingName)) {
                @SuppressWarnings("unchecked")
                T typed = (T) setting;
                return typed;
            }
        }
        return null;
    }

    protected final void addSettings(Setting<?>... additions) {
        if (additions == null) {
            return;
        }
        for (Setting<?> setting : additions) {
            if (setting == null) {
                throw new IllegalArgumentException("Module settings cannot contain null");
            }
            if (settings.stream().anyMatch(existing ->
                existing.getName().equalsIgnoreCase(setting.getName()))) {
                throw new IllegalArgumentException(
                    "Duplicate setting '" + setting.getName() + "' in module '" + name + "'"
                );
            }
            settings.add(setting);
        }
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public final void setEnabled(boolean requestedState) {
        if (enabled == requestedState) {
            return;
        }

        PodiumClient client = PodiumClient.get();
        if (client == null || client.getEventBus() == null) {
            PodiumClient.LOGGER.warn("Cannot change module '{}' before the client event bus is ready", name);
            return;
        }

        if (requestedState) {
            enabled = true;
            client.getEventBus().subscribe(this);
            try {
                onEnable();
            } catch (RuntimeException exception) {
                enabled = false;
                client.getEventBus().unsubscribe(this);
                PodiumClient.LOGGER.error("Failed to enable module '{}'; it was rolled back", name, exception);
            }
            return;
        }

        // Stop receiving events before running cleanup code.
        enabled = false;
        client.getEventBus().unsubscribe(this);
        try {
            onDisable();
        } catch (RuntimeException exception) {
            PodiumClient.LOGGER.error("Module '{}' failed during disable cleanup", name, exception);
        }
    }

    @Override
    public String toString() {
        return name + "[" + (enabled ? "ON" : "OFF") + "]";
    }
}

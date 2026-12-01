package client.podium.config;

import client.podium.PodiumClient;
import client.podium.module.Module;
import client.podium.module.ModuleManager;
import client.podium.setting.Setting;
import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class ConfigManager {

    private static final String CONFIG_DIR = "podium";
    private static final String DEFAULT_CFG = "default.json";
    private static final Pattern VALID_NAME = Pattern.compile("[a-zA-Z0-9_-]{1,48}(\\.json)?");

    private final Path configDir;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public ConfigManager() {
        configDir = FabricLoader.getInstance().getConfigDir().resolve(CONFIG_DIR).normalize();
        try {
            Files.createDirectories(configDir);
        } catch (IOException exception) {
            PodiumClient.LOGGER.error("Could not create config directory", exception);
        }
    }

    private Path resolveConfig(String requestedName) {
        if (requestedName == null) {
            throw new IllegalArgumentException("Config name cannot be null");
        }

        String name = requestedName.trim();
        if (!VALID_NAME.matcher(name).matches()) {
            throw new IllegalArgumentException("Invalid config name: " + requestedName);
        }
        if (!name.toLowerCase(Locale.ROOT).endsWith(".json")) {
            name += ".json";
        }

        Path file = configDir.resolve(name).normalize();
        if (!file.startsWith(configDir)) {
            throw new IllegalArgumentException("Config path escapes the config directory");
        }
        return file;
    }

    public void save(String name) {
        Path destination;
        try {
            destination = resolveConfig(name);
        } catch (IllegalArgumentException exception) {
            PodiumClient.LOGGER.warn("[Config] {}", exception.getMessage());
            return;
        }

        PodiumClient client = PodiumClient.get();
        if (client == null || client.getModuleManager() == null) {
            PodiumClient.LOGGER.warn("[Config] Cannot save before client initialization");
            return;
        }

        JsonObject root = new JsonObject();
        ModuleManager moduleManager = client.getModuleManager();

        JsonObject modules = new JsonObject();
        for (Module module : moduleManager.getModules()) {
            JsonObject moduleObject = new JsonObject();
            moduleObject.addProperty("enabled", module.isEnabled());
            moduleObject.addProperty("keybind", module.getKeybind().getValue());

            JsonObject settings = new JsonObject();
            for (Setting<?> setting : module.getSettings()) {
                settings.addProperty(setting.getName(), setting.serialize());
            }
            moduleObject.add("settings", settings);
            modules.add(module.getName(), moduleObject);
        }
        root.add("modules", modules);

        JsonObject panels = new JsonObject();
        client.getClickGUI().getPanels().forEach((category, state) -> {
            JsonObject panel = new JsonObject();
            panel.addProperty("x", state.x);
            panel.addProperty("y", state.y);
            panel.addProperty("collapsed", state.collapsed);
            panels.add(category.name(), panel);
        });
        root.add("panels", panels);

        Path temporary = null;
        try {
            Files.createDirectories(configDir);
            temporary = Files.createTempFile(configDir, destination.getFileName().toString(), ".tmp");
            try (Writer writer = Files.newBufferedWriter(temporary)) {
                gson.toJson(root, writer);
            }

            try {
                Files.move(temporary, destination,
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
            }

            PodiumClient.LOGGER.info("[Config] Saved: {}", destination.getFileName());
        } catch (IOException exception) {
            PodiumClient.LOGGER.error("[Config] Failed to save: {}", destination.getFileName(), exception);
        } finally {
            if (temporary != null) {
                try {
                    Files.deleteIfExists(temporary);
                } catch (IOException ignored) {
                    // Best-effort cleanup; the primary save result is already logged.
                }
            }
        }
    }

    public void saveDefault() {
        save(DEFAULT_CFG);
    }

    public void load(String name) {
        Path file;
        try {
            file = resolveConfig(name);
        } catch (IllegalArgumentException exception) {
            PodiumClient.LOGGER.warn("[Config] {}", exception.getMessage());
            return;
        }

        if (!Files.isRegularFile(file)) {
            return;
        }

        PodiumClient client = PodiumClient.get();
        if (client == null || client.getModuleManager() == null) {
            PodiumClient.LOGGER.warn("[Config] Cannot load before client initialization");
            return;
        }

        try (Reader reader = Files.newBufferedReader(file)) {
            JsonObject root = gson.fromJson(reader, JsonObject.class);
            if (root == null) {
                PodiumClient.LOGGER.warn("[Config] Ignoring empty config: {}", file.getFileName());
                return;
            }

            JsonObject modules = root.has("modules") && root.get("modules").isJsonObject()
                ? root.getAsJsonObject("modules") : null;

            if (modules != null) {
                for (Module module : client.getModuleManager().getModules()) {
                    String configName = module.getName();
                    // Preserve configurations created before Aim Assist was renamed.
                    if (!modules.has(configName)
                        && configName.equals("Aimbot")
                        && modules.has("Aim Assist")) {
                        configName = "Aim Assist";
                    }
                    if (!modules.has(configName) || !modules.get(configName).isJsonObject()) {
                        continue;
                    }

                    JsonObject moduleObject = modules.getAsJsonObject(configName);
                    if (moduleObject.has("keybind") && moduleObject.get("keybind").isJsonPrimitive()) {
                        try {
                            module.getKeybind().setValue(moduleObject.get("keybind").getAsInt());
                        } catch (RuntimeException exception) {
                            PodiumClient.LOGGER.warn("[Config] Invalid keybind for {}", module.getName());
                        }
                    }

                    JsonObject settings = moduleObject.has("settings") && moduleObject.get("settings").isJsonObject()
                        ? moduleObject.getAsJsonObject("settings") : null;
                    if (settings != null) {
                        for (Setting<?> setting : module.getSettings()) {
                            if (!settings.has(setting.getName()) || !settings.get(setting.getName()).isJsonPrimitive()) {
                                continue;
                            }
                            try {
                                setting.deserialize(settings.get(setting.getName()).getAsString());
                            } catch (RuntimeException exception) {
                                PodiumClient.LOGGER.warn("[Config] Ignoring invalid setting {} for {}",
                                    setting.getName(), module.getName());
                            }
                        }
                    }

                    if (moduleObject.has("enabled") && moduleObject.get("enabled").isJsonPrimitive()) {
                        try {
                            module.setEnabled(moduleObject.get("enabled").getAsBoolean());
                        } catch (RuntimeException exception) {
                            PodiumClient.LOGGER.warn("[Config] Invalid enabled state for {}", module.getName());
                        }
                    }
                }
            }

            JsonObject panels = root.has("panels") && root.get("panels").isJsonObject()
                ? root.getAsJsonObject("panels") : null;
            if (panels != null) {
                client.getClickGUI().getPanels().forEach((category, state) -> {
                    if (!panels.has(category.name()) || !panels.get(category.name()).isJsonObject()) {
                        return;
                    }
                    JsonObject panel = panels.getAsJsonObject(category.name());
                    if (panel.has("x") && panel.get("x").isJsonPrimitive()) {
                        state.x = panel.get("x").getAsInt();
                    }
                    if (panel.has("y") && panel.get("y").isJsonPrimitive()) {
                        state.y = panel.get("y").getAsInt();
                    }
                    if (panel.has("collapsed") && panel.get("collapsed").isJsonPrimitive()) {
                        state.collapsed = panel.get("collapsed").getAsBoolean();
                    }
                });
            }

            PodiumClient.LOGGER.info("[Config] Loaded: {}", file.getFileName());
        } catch (Exception exception) {
            PodiumClient.LOGGER.error("[Config] Failed to load: {}", file.getFileName(), exception);
        }
    }

    public void loadDefault() {
        load(DEFAULT_CFG);
    }

    public List<String> listConfigs() {
        if (!Files.isDirectory(configDir)) {
            return Collections.emptyList();
        }
        try (Stream<Path> files = Files.list(configDir)) {
            return files
                .filter(Files::isRegularFile)
                .map(path -> path.getFileName().toString())
                .filter(name -> name.toLowerCase(Locale.ROOT).endsWith(".json"))
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
        } catch (IOException exception) {
            PodiumClient.LOGGER.error("[Config] Could not list configs", exception);
            return Collections.emptyList();
        }
    }
}

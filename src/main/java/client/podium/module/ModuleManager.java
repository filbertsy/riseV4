package client.podium.module;

import client.podium.module.modules.combat.*;
import client.podium.module.modules.exploit.*;
import client.podium.module.modules.misc.*;
import client.podium.module.modules.movement.*;
import client.podium.module.modules.player.*;
import client.podium.module.modules.render.*;
import client.podium.module.modules.render.SwordTrail;
import client.podium.module.modules.world.*;

import java.util.*;

public class ModuleManager {

    private final List<Module> modules = new ArrayList<>();
    private final Map<String, Module> byName = new HashMap<>();
    private final Map<Category, List<Module>> byCategory = new EnumMap<>(Category.class);
    private final Map<Category, List<Module>> byCategoryView;

    public ModuleManager() {
        for (Category category : Category.values()) {
            byCategory.put(category, new ArrayList<>());
        }

        registerAll();

        Map<Category, List<Module>> readOnlyCategories = new EnumMap<>(Category.class);
        byCategory.forEach((category, categoryModules) ->
            readOnlyCategories.put(category, Collections.unmodifiableList(categoryModules))
        );
        byCategoryView = Collections.unmodifiableMap(readOnlyCategories);
    }

    private static String normalizeName(String name) {
        if (name == null) {
            return "";
        }
        return name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    private void register(Module module) {
        Objects.requireNonNull(module, "module");

        String key = normalizeName(module.getName());
        if (key.isEmpty()) {
            throw new IllegalArgumentException("Module name cannot be blank");
        }
        if (byName.containsKey(key)) {
            throw new IllegalStateException("Duplicate module registration: " + module.getName());
        }

        List<Module> categoryModules = byCategory.get(module.getCategory());
        if (categoryModules == null) {
            throw new IllegalStateException("Unknown category for module " + module.getName());
        }

        modules.add(module);
        byName.put(key, module);
        categoryModules.add(module);

        try {
            module.onLoad();
        } catch (RuntimeException exception) {
            modules.remove(module);
            byName.remove(key);
            categoryModules.remove(module);
            throw new IllegalStateException("Could not load module " + module.getName(), exception);
        }
    }

    private void registerAll() {
        // Combat
        register(new Aimbot());
        register(new Triggerbot());
        register(new AutoClicker());
        register(new KillAura());
        register(new Reach());
        register(new Hitbox());
        register(new Velocity());
        register(new Criticals());
        register(new AutoBlock());
        register(new TargetHUD());
        register(new TargetESP());
        register(new TargetStrafe());
        register(new WTap());
        register(new STap());
        register(new SprintReset());
        register(new ComboCounter());
        register(new CPSCounter());
        register(new HitEffects());
        register(new HitSound());
        register(new DamageIndicator());
        register(new AttackIndicator());
        register(new AntiKnockback());
        register(new AutoWeapon());
        register(new WeaponSwitcher());
        register(new Backtrack());
        register(new ProjectilePrediction());
        register(new AimVisualization());
        register(new TargetInformation());
        register(new CombatNotifications());
        register(new CombatStatistics());

        // Movement
        register(new Sprint());
        register(new Sneak());
        register(new Fly());
        register(new Speed());
        register(new Step());
        register(new LongJump());
        register(new HighJump());
        register(new NoFall());
        register(new Jesus());
        register(new Spider());
        register(new SafeWalk());
        register(new AirJump());
        register(new InventoryMove());
        register(new NoSlow());
        register(new FastStop());
        register(new AutoJump());
        register(new MovementCorrection());
        register(new Strafe());
        register(new Parkour());
        register(new EdgeSneak());
        register(new MotionDisplay());
        register(new SpeedDisplay());

        // Render
        register(new ESP());
        register(new PlayerESP());
        register(new MobESP());
        register(new ItemESP());
        register(new StorageESP());
        register(new Tracers());
        register(new Chams());
        register(new Nametags());
        register(new Fullbright());
        register(new XRay());
        register(new Freecam());
        register(new Zoom());
        register(new SwordTrail());
        register(new CustomFOV());
        register(new NoHurtCamera());
        register(new CustomCrosshair());
        register(new EntityOutlines());
        register(new BlockHighlight());
        register(new ChestHighlight());
        register(new BedESP());
        register(new CrystalESP());
        register(new ProjectileESP());
        register(new DroppedItemESP());
        register(new Search());
        register(new WaypointRender());
        register(new Breadcrumbs());
        register(new CameraClip());
        register(new WeatherCustomization());
        register(new TimeCustomization());
        register(new ParticleCustomization());

        // Player
        register(new AutoArmor());
        register(new AutoTool());
        register(new InventoryManager());
        register(new ChestStealer());
        register(new FastPlace());
        register(new FastUse());
        register(new AutoEat());
        register(new AutoFish());
        register(new AutoReplenish());
        register(new AutoRespawn());
        register(new AntiAFK());
        register(new InventoryHUD());
        register(new ArmorHUD());
        register(new PotionHUD());
        register(new DurabilityHUD());
        register(new HeldItemHUD());
        register(new TotemCounter());
        register(new PlayerStatistics());

        // World
        register(new Nuker());
        register(new Fucker());
        register(new Scaffold());
        register(new client.podium.module.modules.world.Timer());
        register(new Breaker());
        register(new CaveFinder());
        register(new Waypoints());
        register(new WorldInformation());
        register(new BiomeDisplay());
        register(new Coordinates());
        register(new BlockInformation());
        register(new LightLevel());
        register(new StructureFinder());
        register(new OreVisualization());
        register(new ChunkBorders());
        register(new WorldTime());
        register(new WeatherDisplay());

        // Misc
        register(new AutoReconnect());
        register(new DiscordRPC());
        register(new ChatCustomization());
        register(new ChatNotifications());
        register(new ScreenshotUtility());
        register(new SessionStatistics());
        register(new FPSDisplay());
        register(new PingDisplay());
        register(new ModuleNotifications());
        register(new ClientBranding());
        register(new ConfigurationManager());
        register(new KeybindManager());
        register(new FriendManager());
        register(new CommandSystem());
        register(new DebugInformation());
        register(new ArrayListHUD());

        // Exploit / diagnostics
        register(new PacketLogger());
        register(new PacketInspector());
        register(new ProtocolDebugger());
        register(new NetworkStatistics());
        register(new LatencyMonitor());
        register(new ClientDesyncVisualizer());
        register(new InteractionInspector());
        register(new EntityStateInspector());
        register(new WorldStateInspector());
        register(new DeveloperConsole());
    }

    public List<Module> getModules() {
        return Collections.unmodifiableList(modules);
    }

    public List<Module> getModules(Category category) {
        return byCategoryView.getOrDefault(category, List.of());
    }

    public Map<Category, List<Module>> getByCategory() {
        return byCategoryView;
    }

    public Module getModule(String name) {
        return byName.get(normalizeName(name));
    }

    public <T extends Module> T getModule(Class<T> type) {
        if (type == null) {
            return null;
        }
        for (Module module : modules) {
            if (type.isInstance(module)) {
                return type.cast(module);
            }
        }
        return null;
    }

    public boolean isEnabled(String name) {
        Module module = getModule(name);
        return module != null && module.isEnabled();
    }

    public void onKeyPress(int key) {
        if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_UNKNOWN) {
            return;
        }
        for (Module module : modules) {
            if (module.getKeybind().getValue() == key) {
                module.toggle();
            }
        }
    }

    public List<Module> getEnabledModules() {
        return modules.stream().filter(Module::isEnabled).toList();
    }
}

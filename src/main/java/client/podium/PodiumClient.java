package client.podium;

import client.podium.command.CommandManager;
import client.podium.config.ConfigManager;
import client.podium.event.EventBus;
import client.podium.event.events.TickEvent;
import client.podium.gui.ClickGUI;
import client.podium.hud.HudManager;
import client.podium.module.ModuleManager;
import client.podium.notification.NotificationManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PodiumClient implements ClientModInitializer {
    public static final String NAME = "rxin";
    public static final String VERSION = "1.0.0";
    public static final Logger LOGGER = LoggerFactory.getLogger(NAME);

    private static PodiumClient INSTANCE;
    public static MinecraftClient mc = MinecraftClient.getInstance();

    private NotificationManager notificationManager;
    private EventBus eventBus;
    private ModuleManager moduleManager;
    private HudManager hudManager;
    private ConfigManager configManager;
    private CommandManager commandManager;
    private ClickGUI clickGUI;

    @Override
    public void onInitializeClient() {
        INSTANCE = this;
        LOGGER.info("[{}] Initializing v{}", NAME, VERSION);

        eventBus = new EventBus();
        moduleManager = new ModuleManager();
        hudManager = new HudManager();
        configManager = new ConfigManager();
        commandManager = new CommandManager();
        clickGUI = new ClickGUI();

        ClientTickEvents.END_CLIENT_TICK.register(client -> eventBus.post(new TickEvent()));
        HudRenderCallback.EVENT.register((drawContext, tickDelta) ->
            hudManager.render(drawContext, tickDelta.getTickDelta(true))
        );

        notificationManager = new NotificationManager();
        eventBus.subscribe(notificationManager);
        eventBus.subscribe(new PodiumKeyHandler());
        configManager.loadDefault();

        LOGGER.info("[{}] Ready — {} modules loaded", NAME, moduleManager.getModules().size());
    }

    public static PodiumClient getInstance() { return INSTANCE; }
    public EventBus getEventBus() { return eventBus; }
    public ModuleManager getModuleManager() { return moduleManager; }
    public HudManager getHudManager() { return hudManager; }
    public ConfigManager getConfigManager() { return configManager; }
    public CommandManager getCommandManager() { return commandManager; }
    public ClickGUI            getClickGUI()          { return clickGUI; }
    public NotificationManager getNotificationManager() { return notificationManager; }
    public static PodiumClient get() { return INSTANCE; }
}

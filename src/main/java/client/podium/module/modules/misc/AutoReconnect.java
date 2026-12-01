package client.podium.module.modules.misc;
import client.podium.event.EventHandler;
import client.podium.event.events.DisconnectEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import client.podium.util.math.Timer;
import net.minecraft.client.MinecraftClient;
public class AutoReconnect extends Module {
    private final NumberSetting delay = new NumberSetting("Delay (s)", 5, 1, 60, 1);
    private boolean waiting = false;
    private final Timer timer = new Timer();
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public AutoReconnect() { super("Auto Reconnect", "Automatically reconnects to the server after disconnect", Category.MISC); addSettings(delay); }
    @EventHandler public void onDisconnect(DisconnectEvent event) { waiting = true; timer.reset(); }
    @EventHandler public void onTick(client.podium.event.events.TickEvent event) {
        if (!waiting) return;
        if (timer.hasPassed(delay.getIntValue() * 1000L)) { waiting = false; mc.getServerResourcePackProvider(); /* trigger reconnect */ }
    }
}

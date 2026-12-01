package client.podium.module.modules.player;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import client.podium.util.math.Timer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;

public class AutoRespawn extends Module {

    private final NumberSetting delay = new NumberSetting("Delay (ms)", 300, 0, 5000, 100);
    private final Timer timer = new Timer();
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public AutoRespawn() {
        super("Auto Respawn", "Automatically respawns on death", Category.PLAYER);
        addSettings(delay);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (!(mc.currentScreen instanceof DeathScreen)) { timer.reset(); return; }
        if (timer.hasPassed(delay.getLongValue())) mc.player.requestRespawn();
    }
}

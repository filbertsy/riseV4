package client.podium.module.modules.world;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;

public class Timer extends Module {

    private final NumberSetting speed = new NumberSetting("Speed", 1.0, 0.1, 10.0, 0.05);

    public Timer() {
        super("Timer", "Speeds up or slows down game tick rate client-side", Category.WORLD);
        addSettings(speed);
    }

    public float getSpeed() { return speed.getFloatValue(); }

    @EventHandler
    public void onTick(TickEvent event) {
        // Applied via MinecraftClient tickDelta accessor mixin
    }
}

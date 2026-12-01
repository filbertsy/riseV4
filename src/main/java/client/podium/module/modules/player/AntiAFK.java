package client.podium.module.modules.player;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.math.Timer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Hand;

public class AntiAFK extends Module {

    public enum AFKMode { ROTATE, JUMP, SWING, CHAT }

    private final ModeSetting<AFKMode> mode   = new ModeSetting<>("Mode",     AFKMode.SWING,  AFKMode.values());
    private final NumberSetting interval       = new NumberSetting("Interval (s)", 15, 5, 120, 5);
    private final NumberSetting rotateRange    = new NumberSetting("Rotate Range", 30, 5, 180, 5);

    private final Timer timer = new Timer();
    private float yawOffset   = 0f;
    private boolean flip      = false;
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public AntiAFK() {
        super("Anti AFK", "Prevents getting kicked for inactivity", Category.PLAYER);
        addSettings(mode, interval, rotateRange);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null || !timer.hasPassed(interval.getIntValue() * 1000L)) return;
        switch (mode.getValue()) {
            case ROTATE -> {
                yawOffset = flip ? rotateRange.getFloatValue() : -rotateRange.getFloatValue();
                mc.player.setYaw(mc.player.getYaw() + yawOffset);
                flip = !flip;
            }
            case JUMP  -> mc.player.jump();
            case SWING -> mc.player.swingHand(Hand.MAIN_HAND);
            case CHAT  -> {} // no-op — would require server-side chat
        }
        timer.reset();
    }
}

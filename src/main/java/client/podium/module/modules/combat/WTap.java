package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.AttackEntityEvent;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import client.podium.util.math.Timer;
import net.minecraft.client.MinecraftClient;

public class WTap extends Module {
    private final NumberSetting duration = new NumberSetting("Duration (ms)", 50, 10, 150, 10);
    private final Timer timer = new Timer();
    private boolean waitingToResume;
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public WTap() {
        super("W-Tap", "Briefly releases sprint after an attack", Category.COMBAT);
        addSettings(duration);
    }

    @EventHandler
    public void onAttack(AttackEntityEvent event) {
        if (mc.player == null) return;
        mc.player.setSprinting(false);
        waitingToResume = true;
        timer.reset();
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (!waitingToResume || mc.player == null) return;
        if (!timer.hasPassed(duration.getIntValue())) return;
        waitingToResume = false;
        if (mc.options.forwardKey.isPressed() && !mc.player.isSneaking()) {
            mc.player.setSprinting(true);
        }
    }

    @Override
    protected void onDisable() {
        waitingToResume = false;
    }
}

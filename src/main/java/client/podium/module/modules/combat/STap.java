package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.AttackEntityEvent;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import client.podium.util.math.Timer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

public class STap extends Module {
    private final NumberSetting duration = new NumberSetting("Duration (ms)", 50, 10, 200, 10);
    private final Timer timer = new Timer();
    private boolean slowing;
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public STap() {
        super("S-Tap", "Briefly releases forward momentum after an attack", Category.COMBAT);
        addSettings(duration);
    }

    @EventHandler
    public void onAttack(AttackEntityEvent event) {
        if (mc.player == null) return;
        slowing = true;
        timer.reset();
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (!slowing || mc.player == null) return;
        if (timer.hasPassed(duration.getIntValue())) {
            slowing = false;
            return;
        }
        Vec3d velocity = mc.player.getVelocity();
        mc.player.setVelocity(velocity.x * 0.72, velocity.y, velocity.z * 0.72);
    }

    @Override
    protected void onDisable() {
        slowing = false;
    }
}

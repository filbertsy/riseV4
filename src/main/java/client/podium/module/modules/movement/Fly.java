package client.podium.module.modules.movement;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

public class Fly extends Module {

    public enum FlyMode { CREATIVE, VANILLA, SPEED }

    private final ModeSetting<FlyMode> mode   = new ModeSetting<>("Mode",           FlyMode.VANILLA, FlyMode.values());
    private final NumberSetting speed          = new NumberSetting("Speed",          0.5, 0.05, 5.0, 0.05);
    private final NumberSetting verticalSpeed  = new NumberSetting("Vertical Speed", 0.5, 0.05, 5.0, 0.05);
    private final BooleanSetting noFall        = new BooleanSetting("No Fall",       true);

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public Fly() {
        super("Fly", "Allows flight in survival mode with configurable speed", Category.MOVEMENT);
        addSettings(mode, speed, verticalSpeed, noFall);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) return;
        mc.player.getAbilities().allowFlying = true;
        mc.player.getAbilities().flying      = true;

        if (noFall.getValue()) mc.player.fallDistance = 0f;

        if (mode.getValue() == FlyMode.CREATIVE) {
            mc.player.getAbilities().setFlySpeed(speed.getFloatValue() * 0.05f);
            return;
        }

        // Manual velocity fly
        double vx = 0, vy = 0, vz = 0;
        double yaw = Math.toRadians(mc.player.getYaw());
        float spd  = speed.getFloatValue();
        float vspd = verticalSpeed.getFloatValue();

        if (mc.options.forwardKey.isPressed()) {
            vx += -Math.sin(yaw) * spd; vz += Math.cos(yaw) * spd;
        }
        if (mc.options.backKey.isPressed()) {
            vx += Math.sin(yaw) * spd; vz += -Math.cos(yaw) * spd;
        }
        if (mc.options.leftKey.isPressed()) {
            vx += -Math.cos(yaw) * spd; vz += -Math.sin(yaw) * spd;
        }
        if (mc.options.rightKey.isPressed()) {
            vx += Math.cos(yaw) * spd; vz += Math.sin(yaw) * spd;
        }
        if (mc.options.jumpKey.isPressed())  vy =  vspd;
        if (mc.options.sneakKey.isPressed()) vy = -vspd;

        mc.player.setVelocity(vx, vy, vz);
    }

    @Override
    protected void onDisable() {
        if (mc.player == null) return;
        mc.player.getAbilities().flying      = false;
        mc.player.getAbilities().allowFlying = false;
        mc.player.getAbilities().setFlySpeed(0.05f);
        mc.player.setVelocity(Vec3d.ZERO);
    }
}

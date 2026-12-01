package client.podium.module.modules.movement;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import net.minecraft.client.MinecraftClient;

public class Speed extends Module {

    public enum SpeedMode { STRAFE, BHOPPER, VANILLA }

    private final ModeSetting<SpeedMode> mode = new ModeSetting<>("Mode", SpeedMode.STRAFE, SpeedMode.values());
    private final NumberSetting speed  = new NumberSetting("Speed",   1.4, 0.5, 5.0, 0.05);
    private final NumberSetting bHopY  = new NumberSetting("Bhop Y",  0.42, 0.1, 1.0, 0.01);
    private final BooleanSetting onlyGround = new BooleanSetting("Only Ground", true);

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public Speed() {
        super("Speed", "Increases movement speed with multiple modes", Category.MOVEMENT);
        addSettings(mode, speed, bHopY, onlyGround);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null) return;
        boolean onGround = mc.player.isOnGround();
        if (onlyGround.getValue() && !onGround && mode.getValue() != SpeedMode.BHOPPER) return;

        double yaw = Math.toRadians(mc.player.getYaw());
        boolean moving = mc.options.forwardKey.isPressed() || mc.options.backKey.isPressed()
                      || mc.options.leftKey.isPressed()   || mc.options.rightKey.isPressed();
        if (!moving) return;

        switch (mode.getValue()) {
            case STRAFE -> {
                double curX = mc.player.getVelocity().x;
                double curZ = mc.player.getVelocity().z;
                double dist = Math.sqrt(curX * curX + curZ * curZ);
                if (dist > 0.01) {
                    double factor = speed.getValue() * 0.1 / dist;
                    mc.player.setVelocity(curX * factor, mc.player.getVelocity().y, curZ * factor);
                }
            }
            case BHOPPER -> {
                if (onGround) mc.player.jump();
                double spd = speed.getValue() * 0.1;
                mc.player.setVelocity(
                    -Math.sin(yaw) * spd,
                    mc.player.getVelocity().y,
                     Math.cos(yaw) * spd);
            }
            case VANILLA -> {
                mc.player.getAbilities().setWalkSpeed(speed.getFloatValue() * 0.1f);
            }
        }
    }

    @Override
    protected void onDisable() {
        if (mc.player != null) {
            if (mode.getValue() == SpeedMode.VANILLA)
                mc.player.getAbilities().setWalkSpeed(0.1f);
        }
    }
}

package client.podium.module.modules.movement;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;

public class Strafe extends Module {
    private final NumberSetting acceleration = new NumberSetting("Acceleration", 0.03, 0.01, 0.12, 0.01);
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public Strafe() {
        super("Strafe", "Adds controlled horizontal acceleration in the current input direction", Category.MOVEMENT);
        addSettings(acceleration);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.currentScreen != null || mc.player.hasVehicle()) return;
        float forward = mc.player.input.movementForward;
        float sideways = mc.player.input.movementSideways;
        if (forward == 0 && sideways == 0) return;

        double yaw = Math.toRadians(mc.player.getYaw());
        double x = -Math.sin(yaw) * forward + Math.cos(yaw) * sideways;
        double z = Math.cos(yaw) * forward + Math.sin(yaw) * sideways;
        double length = Math.sqrt(x * x + z * z);
        if (length == 0) return;
        x /= length;
        z /= length;

        var velocity = mc.player.getVelocity();
        mc.player.setVelocity(velocity.x + x * acceleration.getValue(),
            velocity.y, velocity.z + z * acceleration.getValue());
    }
}

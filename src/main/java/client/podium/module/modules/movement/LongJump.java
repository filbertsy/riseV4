package client.podium.module.modules.movement;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;

public class LongJump extends Module {
    private final NumberSetting boost = new NumberSetting("Boost", 0.4, 0.1, 2.0, 0.05);
    private final MinecraftClient mc = MinecraftClient.getInstance();
    private boolean boostApplied;

    public LongJump() {
        super("Long Jump", "Adds one horizontal boost when a jump begins", Category.MOVEMENT);
        addSettings(boost);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) {
            boostApplied = false;
            return;
        }
        if (mc.player.isOnGround()) {
            boostApplied = false;
            return;
        }
        if (boostApplied || mc.player.getVelocity().y <= 0.08) return;

        float forward = mc.player.input.movementForward;
        float sideways = mc.player.input.movementSideways;
        if (forward == 0 && sideways == 0) return;

        double yaw = Math.toRadians(mc.player.getYaw());
        double inputLength = Math.sqrt(forward * forward + sideways * sideways);
        forward /= inputLength;
        sideways /= inputLength;
        double x = -Math.sin(yaw) * forward + Math.cos(yaw) * sideways;
        double z = Math.cos(yaw) * forward + Math.sin(yaw) * sideways;
        var velocity = mc.player.getVelocity();
        mc.player.setVelocity(velocity.x + x * boost.getValue(), velocity.y, velocity.z + z * boost.getValue());
        boostApplied = true;
    }

    @Override
    protected void onDisable() {
        boostApplied = false;
    }
}

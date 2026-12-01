package client.podium.module.modules.movement;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import net.minecraft.client.MinecraftClient;

public class FastStop extends Module {
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public FastStop() {
        super("Fast Stop", "Reduces horizontal drift when movement input is released", Category.MOVEMENT);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.currentScreen != null || !mc.player.isOnGround()) return;
        boolean moving = mc.options.forwardKey.isPressed() || mc.options.backKey.isPressed()
            || mc.options.leftKey.isPressed() || mc.options.rightKey.isPressed();
        if (moving) return;

        var velocity = mc.player.getVelocity();
        if (velocity.horizontalLengthSquared() < 0.0004) {
            mc.player.setVelocity(0, velocity.y, 0);
        } else {
            mc.player.setVelocity(velocity.x * 0.35, velocity.y, velocity.z * 0.35);
        }
    }
}

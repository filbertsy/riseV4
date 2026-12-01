package client.podium.module.modules.movement;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import net.minecraft.client.MinecraftClient;

public class AutoJump extends Module {
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public AutoJump() {
        super("Auto Jump", "Automatically jumps while moving on the ground", Category.MOVEMENT);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.currentScreen != null || !mc.player.isOnGround()) return;
        if (mc.player.input.movementForward == 0 && mc.player.input.movementSideways == 0) return;
        if (mc.player.hasVehicle() || mc.player.isTouchingWater() || mc.player.isInLava()) return;
        mc.player.jump();
    }
}

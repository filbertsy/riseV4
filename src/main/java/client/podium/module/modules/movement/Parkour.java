package client.podium.module.modules.movement;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

public class Parkour extends Module {
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public Parkour() {
        super("Parkour", "Jumps when forward movement reaches the edge of a supported block", Category.MOVEMENT);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null || mc.currentScreen != null || !mc.player.isOnGround()) return;
        float forward = mc.player.input.movementForward;
        float sideways = mc.player.input.movementSideways;
        if (forward == 0 && sideways == 0) return;

        double yaw = Math.toRadians(mc.player.getYaw());
        double moveX = -Math.sin(yaw) * forward + Math.cos(yaw) * sideways;
        double moveZ = Math.cos(yaw) * forward + Math.sin(yaw) * sideways;
        double probeX = mc.player.getX() + moveX * 0.38;
        double probeZ = mc.player.getZ() + moveZ * 0.38;
        double halfWidth = mc.player.getWidth() * 0.35;
        double probeY = mc.player.getY() - 0.08;

        BlockPos[] supports = {
            BlockPos.ofFloored(probeX - halfWidth, probeY, probeZ - halfWidth),
            BlockPos.ofFloored(probeX - halfWidth, probeY, probeZ + halfWidth),
            BlockPos.ofFloored(probeX + halfWidth, probeY, probeZ - halfWidth),
            BlockPos.ofFloored(probeX + halfWidth, probeY, probeZ + halfWidth)
        };
        for (BlockPos pos : supports) {
            if (mc.world.getBlockState(pos).getCollisionShape(mc.world, pos).isEmpty()) {
                mc.player.jump();
                return;
            }
        }
    }
}

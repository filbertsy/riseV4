package client.podium.module.modules.movement;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.util.player.RotationUtil;
import net.minecraft.client.MinecraftClient;

public class MovementCorrection extends Module {
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public MovementCorrection() {
        super("Movement Correction", "Keeps movement aligned with the visible view when silent rotations are active", Category.MOVEMENT);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.currentScreen != null || !RotationUtil.hasSilentRotation()) return;

        float visibleYaw = mc.player.getYaw();
        float silentYaw = RotationUtil.getSilentYaw();
        float difference = (float) Math.toRadians(visibleYaw - silentYaw);
        float forward = mc.player.input.movementForward;
        float sideways = mc.player.input.movementSideways;
        if (forward == 0 && sideways == 0) return;

        float correctedForward = (float) (forward * Math.cos(difference) - sideways * Math.sin(difference));
        float correctedSideways = (float) (sideways * Math.cos(difference) + forward * Math.sin(difference));
        mc.player.input.movementForward = correctedForward;
        mc.player.input.movementSideways = correctedSideways;
    }
}

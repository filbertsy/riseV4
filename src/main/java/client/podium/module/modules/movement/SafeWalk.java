package client.podium.module.modules.movement;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

public class SafeWalk extends Module {

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public SafeWalk() {
        super("Safe Walk", "Prevents walking off edges automatically", Category.MOVEMENT);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (!mc.player.isOnGround()) return;

        BlockPos pos = mc.player.getBlockPos();
        boolean nearEdge = false;
        for (int dx = -1; dx <= 1 && !nearEdge; dx++) {
            for (int dz = -1; dz <= 1 && !nearEdge; dz++) {
                BlockPos check = pos.add(dx, -1, dz);
                if (mc.world.getBlockState(check).isAir()) nearEdge = true;
            }
        }
        if (nearEdge) mc.options.sneakKey.setPressed(true);
    }

    @Override
    protected void onDisable() {
        if (mc.player != null) mc.options.sneakKey.setPressed(false);
    }
}

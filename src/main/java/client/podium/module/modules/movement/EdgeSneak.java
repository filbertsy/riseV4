package client.podium.module.modules.movement;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

public class EdgeSneak extends Module {
    private final MinecraftClient mc = MinecraftClient.getInstance();
    private boolean wasSneakPressed;

    public EdgeSneak() {
        super("Edge Sneak", "Holds sneak only when your current position approaches an unsupported edge", Category.MOVEMENT);
    }

    @Override
    protected void onEnable() {
        wasSneakPressed = mc.options.sneakKey.isPressed();
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null || mc.currentScreen != null) return;

        double x = mc.player.getX();
        double z = mc.player.getZ();
        double y = mc.player.getY() - 0.08;
        double halfWidth = mc.player.getWidth() * 0.45;
        boolean supported = true;
        double[][] corners = {
            {x - halfWidth, z - halfWidth}, {x - halfWidth, z + halfWidth},
            {x + halfWidth, z - halfWidth}, {x + halfWidth, z + halfWidth}
        };
        for (double[] corner : corners) {
            BlockPos support = BlockPos.ofFloored(corner[0], y, corner[1]);
            if (mc.world.getBlockState(support).getCollisionShape(mc.world, support).isEmpty()) {
                supported = false;
                break;
            }
        }
        mc.options.sneakKey.setPressed(wasSneakPressed || !supported);
    }

    @Override
    protected void onDisable() {
        mc.options.sneakKey.setPressed(wasSneakPressed);
    }
}

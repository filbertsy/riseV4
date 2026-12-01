package client.podium.module.modules.player;
import client.podium.event.EventHandler;
import client.podium.event.events.BlockBreakEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.*;
import net.minecraft.util.math.BlockPos;
public class AutoTool extends Module {
    private int savedSlot = -1;
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public AutoTool() { super("Auto Tool", "Switches to the best tool for the targeted block", Category.PLAYER); }
    @EventHandler public void onBreak(BlockBreakEvent event) {
        if (mc.player == null || mc.world == null) return;
        BlockState state = mc.world.getBlockState(event.getPos());
        int bestSlot = -1; float bestSpeed = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            float speed = stack.getMiningSpeedMultiplier(state);
            if (speed > bestSpeed) { bestSpeed = speed; bestSlot = i; }
        }
        if (bestSlot >= 0) { savedSlot = mc.player.getInventory().selectedSlot; mc.player.getInventory().selectedSlot = bestSlot; }
    }
}

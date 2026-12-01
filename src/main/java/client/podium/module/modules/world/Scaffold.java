package client.podium.module.modules.world;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.BlockItem;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class Scaffold extends Module {

    private final BooleanSetting tower       = new BooleanSetting("Tower",       false);
    private final BooleanSetting safeWalk    = new BooleanSetting("Safe Walk",   true);
    private final BooleanSetting sprint      = new BooleanSetting("Sprint",      true);
    private final NumberSetting  delay       = new NumberSetting("Delay (ms)",   0, 0, 500, 10);

    private long lastPlace = 0;
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public Scaffold() {
        super("Scaffold", "Automatically places blocks beneath the player", Category.WORLD);
        addSettings(tower, safeWalk, sprint, delay);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (System.currentTimeMillis() - lastPlace < delay.getValue()) return;

        // Find block item in hotbar
        int savedSlot = mc.player.getInventory().selectedSlot;
        int blockSlot = -1;
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).getItem() instanceof BlockItem bi) {
                BlockState bs = bi.getBlock().getDefaultState();
                if (bs.getBlock() != Blocks.AIR) { blockSlot = i; break; }
            }
        }
        if (blockSlot < 0) return;

        BlockPos below = mc.player.getBlockPos().down();
        if (!mc.world.getBlockState(below).isAir()) return;

        // Find placeable face
        BlockPos placeOn = null;
        Direction face   = null;
        for (Direction d : Direction.values()) {
            BlockPos candidate = below.offset(d.getOpposite());
            if (!mc.world.getBlockState(candidate).isAir()) {
                placeOn = candidate;
                face    = d;
                break;
            }
        }
        if (placeOn == null) return;

        mc.player.getInventory().selectedSlot = blockSlot;
        Vec3d hitVec = Vec3d.ofCenter(placeOn).offset(face, 0.5);
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND,
            new BlockHitResult(hitVec, face, placeOn, false));
        mc.player.getInventory().selectedSlot = savedSlot;
        lastPlace = System.currentTimeMillis();

        // Tower: jump to go up
        if (tower.getValue() && mc.options.jumpKey.isPressed()) {
            mc.player.jump();
        }

        if (sprint.getValue()) mc.player.setSprinting(true);
    }
}

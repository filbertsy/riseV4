package client.podium.module.modules.world;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class Nuker extends Module {

    public enum NukerMode { ALL, FLAT, SPHERE }

    private final ModeSetting<NukerMode> mode  = new ModeSetting<>("Mode",  NukerMode.SPHERE, NukerMode.values());
    private final NumberSetting          range  = new NumberSetting("Range", 4,  1, 6, 0.5);
    private final NumberSetting          delay  = new NumberSetting("Delay", 0,  0, 5, 1);
    private final BooleanSetting         silent = new BooleanSetting("Silent Break", true);

    private int tickCount = 0;
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public Nuker() {
        super("Nuker", "Breaks all blocks in a radius around the player", Category.WORLD);
        addSettings(mode, range, delay, silent);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null || mc.getNetworkHandler() == null) return;
        tickCount++;
        if (tickCount < delay.getIntValue()) return;
        tickCount = 0;

        int r = range.getIntValue();
        BlockPos player = mc.player.getBlockPos();
        for (int x = -r; x <= r; x++) for (int y = -r; y <= r; y++) for (int z = -r; z <= r; z++) {
            if (mode.getValue() == NukerMode.SPHERE && Math.sqrt(x*x+y*y+z*z) > r) continue;
            if (mode.getValue() == NukerMode.FLAT   && y != 0) continue;

            BlockPos pos = player.add(x, y, z);
            Block block = mc.world.getBlockState(pos).getBlock();
            if (block == Blocks.AIR || block == Blocks.BEDROCK ||
                block == Blocks.BARRIER) continue;

            mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(
                PlayerActionC2SPacket.Action.START_DESTROY_BLOCK, pos, Direction.UP, 0));
            mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(
                PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK, pos, Direction.UP, 0));
            if (silent.getValue()) mc.world.removeBlock(pos, false);
            return; // one block per tick to avoid server kick
        }
    }
}

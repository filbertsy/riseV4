package client.podium.module.modules.world;
import client.podium.event.EventHandler;
import client.podium.event.events.RenderWorldEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import client.podium.util.render.RenderUtil;
import net.minecraft.block.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import java.util.Map;
public class OreVisualization extends Module {
    private final NumberSetting range = new NumberSetting("Range", 8, 2, 16, 1);
    private final MinecraftClient mc = MinecraftClient.getInstance();
    private static final Map<Block, int[]> ORE_COLORS = Map.of(
        Blocks.DIAMOND_ORE,         new int[]{44, 220, 255},
        Blocks.DEEPSLATE_DIAMOND_ORE,new int[]{44, 220, 255},
        Blocks.GOLD_ORE,            new int[]{255, 215, 0},
        Blocks.IRON_ORE,            new int[]{215, 150, 90},
        Blocks.EMERALD_ORE,         new int[]{44, 220, 44},
        Blocks.REDSTONE_ORE,        new int[]{220, 44, 44}
    );
    public OreVisualization() { super("Ore Visualization", "Renders colored markers over ore blocks", Category.WORLD); addSettings(range); }
    @EventHandler public void onRenderWorld(RenderWorldEvent event) {
        if (mc.world == null || mc.player == null) return;
        int r = range.getIntValue();
        BlockPos center = mc.player.getBlockPos();
        for (int x = -r; x <= r; x++) for (int y = -r; y <= r; y++) for (int z = -r; z <= r; z++) {
            BlockPos pos = center.add(x, y, z);
            Block block = mc.world.getBlockState(pos).getBlock();
            int[] col = ORE_COLORS.get(block);
            if (col == null) col = ORE_COLORS.get(Blocks.DEEPSLATE_DIAMOND_ORE); // try deepslate variants
            if (!ORE_COLORS.containsKey(block)) continue;
            Box box = new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX()+1, pos.getY()+1, pos.getZ()+1);
            RenderUtil.drawBox(event.getMatrixStack(), box, col[0]/255f, col[1]/255f, col[2]/255f, 1f);
        }
    }
}

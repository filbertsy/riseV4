package client.podium.module.modules.world;
import client.podium.event.EventHandler;
import client.podium.event.events.RenderWorldEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.render.RenderUtil;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
public class CaveFinder extends Module {
    private final NumberSetting range = new NumberSetting("Range", 16, 5, 32, 1);
    private final ColorSetting color = new ColorSetting("Color", new java.awt.Color(0x8044BBFF));
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public CaveFinder() { super("Cave Finder", "Highlights exposed cave openings near the surface", Category.WORLD); addSettings(range, color); }
    @EventHandler public void onRenderWorld(RenderWorldEvent event) {
        if (mc.world == null || mc.player == null) return;
        int r = range.getIntValue();
        BlockPos center = mc.player.getBlockPos();
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
            for (int y = -5; y <= 5; y++) {
                BlockPos pos = center.add(x, y, z);
                if (mc.world.getBlockState(pos).isAir() && !mc.world.getBlockState(pos.up()).isAir()) {
                    float[] rgba = RenderUtil.argbToRGBA(color.getARGB());
                    Box box = new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX()+1, pos.getY()+1, pos.getZ()+1);
                    RenderUtil.drawBox(event.getMatrixStack(), box, rgba[0], rgba[1], rgba[2], rgba[3]);
                }
            }
        }
    }
}

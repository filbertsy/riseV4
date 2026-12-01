package client.podium.module.modules.world;
import client.podium.event.EventHandler;
import client.podium.event.events.RenderWorldEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.ColorSetting;
import client.podium.util.render.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
public class ChunkBorders extends Module {
    private final ColorSetting color = new ColorSetting("Color", new java.awt.Color(0xFFFFFF44));
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public ChunkBorders() { super("Chunk Borders", "Renders the borders of the current chunk", Category.WORLD); addSettings(color); }
    @EventHandler public void onRenderWorld(RenderWorldEvent event) {
        if (mc.player == null) return;
        BlockPos pos = mc.player.getBlockPos();
        int chunkX = pos.getX() >> 4, chunkZ = pos.getZ() >> 4;
        int x1 = chunkX * 16, z1 = chunkZ * 16, x2 = x1 + 16, z2 = z1 + 16;
        double y = mc.player.getY();
        float[] rgba = RenderUtil.argbToRGBA(color.getARGB());
        RenderUtil.drawLine(event.getMatrixStack(), new Vec3d(x1,y,z1), new Vec3d(x2,y,z1), rgba[0],rgba[1],rgba[2],rgba[3]);
        RenderUtil.drawLine(event.getMatrixStack(), new Vec3d(x2,y,z1), new Vec3d(x2,y,z2), rgba[0],rgba[1],rgba[2],rgba[3]);
        RenderUtil.drawLine(event.getMatrixStack(), new Vec3d(x2,y,z2), new Vec3d(x1,y,z2), rgba[0],rgba[1],rgba[2],rgba[3]);
        RenderUtil.drawLine(event.getMatrixStack(), new Vec3d(x1,y,z2), new Vec3d(x1,y,z1), rgba[0],rgba[1],rgba[2],rgba[3]);
    }
}

package client.podium.module.modules.render;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderWorldEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.render.RenderUtil;
import net.minecraft.block.BedBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public class BedESP extends Module {

    private final ColorSetting color = new ColorSetting("Color", new java.awt.Color(0xFFFF55AA));
    private final NumberSetting range = new NumberSetting("Range", 48, 10, 128, 2);
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public BedESP() {
        super("Bed ESP", "Highlights nearby beds for spawn-point tracking", Category.RENDER);
        addSettings(color, range);
    }

    @EventHandler
    public void onRenderWorld(RenderWorldEvent event) {
        if (mc.world == null || mc.player == null) return;
        int r = range.getIntValue();
        BlockPos center = mc.player.getBlockPos();
        for (int x = -r; x <= r; x++) for (int y = -r/2; y <= r/2; y++) for (int z = -r; z <= r; z++) {
            BlockPos pos = center.add(x, y, z);
            if (mc.world.getBlockState(pos).getBlock() instanceof BedBlock) {
                float[] rgba = RenderUtil.argbToRGBA(color.getARGB());
                Box box = new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX()+1, pos.getY()+1, pos.getZ()+1);
                RenderUtil.drawBox(event.getMatrixStack(), box, rgba[0], rgba[1], rgba[2], rgba[3]);
            }
        }
    }
}

package client.podium.module.modules.render;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderWorldEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.render.RenderUtil;
import net.minecraft.block.entity.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;

public class StorageESP extends Module {

    private final BooleanSetting chests    = new BooleanSetting("Chests",    true);
    private final BooleanSetting barrels   = new BooleanSetting("Barrels",   true);
    private final BooleanSetting shulkers  = new BooleanSetting("Shulkers",  true);
    private final ColorSetting   color     = new ColorSetting("Color", new java.awt.Color(0xFFFFAA00));
    private final NumberSetting  range     = new NumberSetting("Range", 32, 5, 64, 1);
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public StorageESP() {
        super("Storage ESP", "Highlights nearby storage containers", Category.RENDER);
        addSettings(chests, barrels, shulkers, color, range);
    }

    @EventHandler
    public void onRenderWorld(RenderWorldEvent event) {
        if (mc.world == null || mc.player == null) return;
        int r = range.getIntValue();
        BlockPos center = mc.player.getBlockPos();
        for (int x = -r; x <= r; x++) for (int y = -r/2; y <= r/2; y++) for (int z = -r; z <= r; z++) {
            BlockPos pos = center.add(x, y, z);
            BlockEntity be = mc.world.getBlockEntity(pos);
            if (be == null) continue;
            boolean show = (be instanceof ChestBlockEntity && chests.getValue())
                || (be instanceof BarrelBlockEntity && barrels.getValue())
                || (be instanceof ShulkerBoxBlockEntity && shulkers.getValue());
            if (!show) continue;
            float[] rgba = RenderUtil.argbToRGBA(color.getARGB());
            Box box = new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX()+1, pos.getY()+1, pos.getZ()+1);
            RenderUtil.drawBox(event.getMatrixStack(), box, rgba[0], rgba[1], rgba[2], rgba[3]);
        }
    }
}

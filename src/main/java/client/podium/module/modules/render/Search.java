package client.podium.module.modules.render;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderWorldEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.render.RenderUtil;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public class Search extends Module {

    private final StringSetting  blockId = new StringSetting("Block", "diamond_ore");
    private final ColorSetting   color   = new ColorSetting("Color", new java.awt.Color(0xFF44DDFF));
    private final NumberSetting  range   = new NumberSetting("Range", 16, 5, 32, 1);
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public Search() {
        super("Search", "Highlights all instances of a specified block type", Category.RENDER);
        addSettings(blockId, color, range);
    }

    @EventHandler
    public void onRenderWorld(RenderWorldEvent event) {
        if (mc.world == null || mc.player == null) return;
        Block target = Registries.BLOCK.get(Identifier.of("minecraft", blockId.getValue()));
        if (target == Blocks.AIR) return;
        int r = range.getIntValue();
        BlockPos center = mc.player.getBlockPos();
        for (int x = -r; x <= r; x++) for (int y = -r/2; y <= r/2; y++) for (int z = -r; z <= r; z++) {
            BlockPos pos = center.add(x, y, z);
            if (mc.world.getBlockState(pos).getBlock() == target) {
                float[] rgba = RenderUtil.argbToRGBA(color.getARGB());
                Box box = new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX()+1, pos.getY()+1, pos.getZ()+1);
                RenderUtil.drawBox(event.getMatrixStack(), box, rgba[0], rgba[1], rgba[2], rgba[3]);
            }
        }
    }
}

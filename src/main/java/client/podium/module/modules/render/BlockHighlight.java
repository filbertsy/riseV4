package client.podium.module.modules.render;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderWorldEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.render.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;

public class BlockHighlight extends Module {

    private final ColorSetting color  = new ColorSetting("Color", new java.awt.Color(0xFFFFFFFF));
    private final NumberSetting width = new NumberSetting("Width", 1.5, 0.5, 5.0, 0.5);
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public BlockHighlight() {
        super("Block Highlight", "Custom highlight around the targeted block", Category.RENDER);
        addSettings(color, width);
    }

    @EventHandler
    public void onRenderWorld(RenderWorldEvent event) {
        if (mc.player == null || mc.crosshairTarget == null) return;
        if (mc.crosshairTarget.getType() != HitResult.Type.BLOCK) return;
        BlockPos pos = ((BlockHitResult) mc.crosshairTarget).getBlockPos();
        Box box = new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX()+1, pos.getY()+1, pos.getZ()+1);
        float[] rgba = RenderUtil.argbToRGBA(color.getARGB());
        RenderUtil.drawBox(event.getMatrixStack(), box.expand(0.002), rgba[0], rgba[1], rgba[2], rgba[3]);
    }
}

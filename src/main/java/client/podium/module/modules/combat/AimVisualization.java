package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderWorldEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.player.EntityUtil;
import client.podium.util.render.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

public class AimVisualization extends Module {

    private final NumberSetting range = new NumberSetting("Range", 8.0, 1.0, 20.0, 0.5);
    private final ColorSetting color  = new ColorSetting("Color", new java.awt.Color(0x80FF4444));

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public AimVisualization() {
        super("Aim Visualization", "Draws a line from crosshair to nearest target", Category.COMBAT);
        addSettings(range, color);
    }

    @EventHandler
    public void onRenderWorld(RenderWorldEvent event) {
        if (mc.player == null) return;
        LivingEntity target = EntityUtil.getNearestTarget(range.getValue(), EntityUtil::isValidTarget);
        if (target == null) return;

        Vec3d from = mc.player.getEyePos();
        Vec3d to   = target.getPos().add(0, target.getEyeHeight(target.getPose()) * 0.9, 0);
        float[] rgba = RenderUtil.argbToRGBA(color.getARGB());
        RenderUtil.drawLine(event.getMatrixStack(), from, to, rgba[0], rgba[1], rgba[2], rgba[3]);
    }
}

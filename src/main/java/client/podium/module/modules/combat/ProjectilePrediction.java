package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderWorldEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.render.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

public class ProjectilePrediction extends Module {

    private final NumberSetting steps  = new NumberSetting("Steps",  60,  10, 200, 5);
    private final NumberSetting speed  = new NumberSetting("Speed",  1.5, 0.5, 5.0, 0.1);
    private final NumberSetting gravity = new NumberSetting("Gravity", 0.05, 0.0, 0.2, 0.01);
    private final ColorSetting color   = new ColorSetting("Color", new java.awt.Color(0xFFFFAA00));

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public ProjectilePrediction() {
        super("Projectile Prediction", "Renders predicted projectile trajectory", Category.COMBAT);
        addSettings(steps, speed, gravity, color);
    }

    @EventHandler
    public void onRenderWorld(RenderWorldEvent event) {
        if (mc.player == null) return;

        Vec3d pos  = mc.player.getEyePos();
        Vec3d look = mc.player.getRotationVector().normalize().multiply(speed.getValue());
        double gravAmt = gravity.getValue();

        List<Vec3d> points = new ArrayList<>();
        points.add(pos);
        double vx = look.x, vy = look.y, vz = look.z;
        double px = pos.x, py = pos.y, pz = pos.z;

        for (int i = 0; i < steps.getIntValue(); i++) {
            vy -= gravAmt;
            px += vx; py += vy; pz += vz;
            Vec3d p = new Vec3d(px, py, pz);
            points.add(p);
            // Simple ground check
            if (mc.world != null && mc.world.getBlockState(net.minecraft.util.math.BlockPos.ofFloored(p)).isSolid()) break;
        }

        float[] rgba = RenderUtil.argbToRGBA(color.getARGB());
        for (int i = 0; i < points.size() - 1; i++) {
            RenderUtil.drawLine(event.getMatrixStack(), points.get(i), points.get(i + 1),
                rgba[0], rgba[1], rgba[2], rgba[3]);
        }
    }
}

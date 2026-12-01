package client.podium.module.modules.render;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderWorldEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.render.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

public class Tracers extends Module {

    private final BooleanSetting players = new BooleanSetting("Players", true);
    private final BooleanSetting mobs = new BooleanSetting("Mobs", false);
    private final ColorSetting playerColor = new ColorSetting("Player Color", new java.awt.Color(0xFF4466FF));
    private final ColorSetting mobColor = new ColorSetting("Mob Color", new java.awt.Color(0xFFFF4444));
    private final NumberSetting range = new NumberSetting("Range", 64, 10, 256, 2);
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public Tracers() {
        super("Tracers", "Draws clean camera-to-target lines", Category.RENDER);
        addSettings(players, mobs, playerColor, mobColor, range);
    }

    @EventHandler
    public void onRenderWorld(RenderWorldEvent event) {
        if (mc.world == null || mc.player == null || event.getCamera() == null) return;

        Vec3d cameraPos = event.getCamera().getPos();
        List<RenderUtil.Line> lines = new ArrayList<>();

        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player || !entity.isAlive()) continue;
            if (entity.squaredDistanceTo(cameraPos) > range.getValue() * range.getValue()) continue;

            java.awt.Color color = null;
            if (entity instanceof PlayerEntity && players.getValue()) color = playerColor.getValue();
            else if (entity instanceof MobEntity && mobs.getValue()) color = mobColor.getValue();
            if (color == null) continue;

            Vec3d target = entity.getLerpedPos(event.getTickDelta()).add(0, entity.getHeight() * 0.5, 0);
            float[] rgba = RenderUtil.argbToRGBA(color.getRGB());
            lines.add(new RenderUtil.Line(cameraPos, target, rgba[0], rgba[1], rgba[2], rgba[3]));
        }

        RenderUtil.drawLines(event.getMatrixStack(), lines);
    }
}

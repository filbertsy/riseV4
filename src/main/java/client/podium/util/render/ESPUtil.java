package client.podium.util.render;

import client.podium.event.events.RenderWorldEvent;
import net.minecraft.entity.Entity;

import java.awt.Color;

public final class ESPUtil {

    private ESPUtil() {}

    public static void drawEntityBox(RenderWorldEvent event, Entity entity, Color color, double padding) {
        if (event == null || entity == null || color == null || !entity.isAlive()) return;

        var interpolated = entity.getLerpedPos(event.getTickDelta());
        var offset = interpolated.subtract(entity.getPos());
        var box = entity.getBoundingBox().offset(offset).expand(Math.max(0.0, padding));
        float[] rgba = RenderUtil.argbToRGBA(color.getRGB());
        RenderUtil.drawBox(event.getMatrixStack(), box, rgba[0], rgba[1], rgba[2], rgba[3]);
    }

    public static boolean inRange(Entity entity, Entity viewer, double range) {
        return entity != null && viewer != null
            && entity.squaredDistanceTo(viewer) <= range * range;
    }
}

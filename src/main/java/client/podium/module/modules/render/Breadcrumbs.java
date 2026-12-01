package client.podium.module.modules.render;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderWorldEvent;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.render.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayDeque;
import java.util.Deque;

public class Breadcrumbs extends Module {

    private final NumberSetting maxPoints = new NumberSetting("Max Points", 100, 10, 500, 10);
    private final ColorSetting  color     = new ColorSetting("Color", new java.awt.Color(0xFF44BBFF));
    private final Deque<Vec3d>  trail     = new ArrayDeque<>();
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public Breadcrumbs() {
        super("Breadcrumbs", "Records and renders a trail of your movement path", Category.RENDER);
        addSettings(maxPoints, color);
    }

    @Override protected void onEnable()  { trail.clear(); }
    @Override protected void onDisable() { trail.clear(); }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null) return;
        Vec3d pos = mc.player.getPos();
        if (trail.isEmpty() || trail.peekLast().squaredDistanceTo(pos) > 0.25) {
            trail.addLast(pos);
            while (trail.size() > maxPoints.getIntValue()) trail.pollFirst();
        }
    }

    @EventHandler
    public void onRenderWorld(RenderWorldEvent event) {
        if (trail.size() < 2) return;
        float[] rgba = RenderUtil.argbToRGBA(color.getARGB());
        Vec3d[] pts = trail.toArray(new Vec3d[0]);
        for (int i = 0; i < pts.length - 1; i++) {
            RenderUtil.drawLine(event.getMatrixStack(), pts[i], pts[i+1], rgba[0], rgba[1], rgba[2], rgba[3]);
        }
    }
}

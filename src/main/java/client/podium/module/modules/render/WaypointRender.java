package client.podium.module.modules.render;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderWorldEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.module.modules.world.Waypoints;
import client.podium.PodiumClient;
import client.podium.util.render.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

public class WaypointRender extends Module {

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public WaypointRender() {
        super("Waypoint Render", "Renders saved waypoints in the world", Category.RENDER);
    }

    @EventHandler
    public void onRenderWorld(RenderWorldEvent event) {
        if (mc.world == null || mc.player == null) return;
        Waypoints waypoints = PodiumClient.get().getModuleManager().getModule(Waypoints.class);
        if (waypoints == null) return;
        for (Waypoints.Waypoint wp : waypoints.getWaypoints()) {
            float[] rgba = RenderUtil.argbToRGBA(wp.color().getRGB() | 0xFF000000);
            Vec3d center = wp.getCenter();
            RenderUtil.drawLine(event.getMatrixStack(),
                mc.player.getEyePos(), center, rgba[0], rgba[1], rgba[2], 0.6f);
        }
    }
}

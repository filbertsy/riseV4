package client.podium.module.modules.render;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderWorldEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.render.ESPUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.projectile.ProjectileEntity;

public class ProjectileESP extends Module {
    private final ColorSetting color = new ColorSetting("Color", new java.awt.Color(0xFFFF8800));
    private final NumberSetting range = new NumberSetting("Range", 32, 5, 64, 1);
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public ProjectileESP() {
        super("Projectile ESP", "Highlights projectiles with clean interpolated boxes", Category.RENDER);
        addSettings(color, range);
    }

    @EventHandler
    public void onRenderWorld(RenderWorldEvent event) {
        if (mc.world == null || mc.player == null) return;
        for (ProjectileEntity projectile : mc.world.getEntitiesByClass(ProjectileEntity.class,
                mc.player.getBoundingBox().expand(range.getValue()), entity -> entity.isAlive())) {
            ESPUtil.drawEntityBox(event, projectile, color.getValue(), 0.04);
        }
    }
}

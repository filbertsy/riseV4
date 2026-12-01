package client.podium.module.modules.render;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderWorldEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.render.ESPUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.decoration.EndCrystalEntity;

public class CrystalESP extends Module {
    private final ColorSetting color = new ColorSetting("Color", new java.awt.Color(0xFFFF44FF));
    private final NumberSetting range = new NumberSetting("Range", 32, 5, 64, 1);
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public CrystalESP() {
        super("Crystal ESP", "Highlights end crystals with interpolated boxes", Category.RENDER);
        addSettings(color, range);
    }

    @EventHandler
    public void onRenderWorld(RenderWorldEvent event) {
        if (mc.world == null || mc.player == null) return;
        for (EndCrystalEntity crystal : mc.world.getEntitiesByClass(EndCrystalEntity.class,
                mc.player.getBoundingBox().expand(range.getValue()), entity -> entity.isAlive())) {
            ESPUtil.drawEntityBox(event, crystal, color.getValue(), 0.04);
        }
    }
}

package client.podium.module.modules.render;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderWorldEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.render.ESPUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;

public class PlayerESP extends Module {
    private final ColorSetting color = new ColorSetting("Color", new java.awt.Color(0xFF4488FF));
    private final BooleanSetting rainbow = new BooleanSetting("Rainbow", false);
    private final NumberSetting range = new NumberSetting("Range", 64, 10, 256, 2);
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public PlayerESP() {
        super("Player ESP", "Clean interpolated player boxes with health coloring", Category.RENDER);
        addSettings(color, rainbow, range);
    }

    @EventHandler
    public void onRenderWorld(RenderWorldEvent event) {
        if (mc.world == null || mc.player == null) return;
        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player || !ESPUtil.inRange(player, mc.player, range.getValue())) continue;
            java.awt.Color drawColor = color.getValue();
            if (rainbow.getValue()) {
                float hue = (System.currentTimeMillis() % 4000L) / 4000f;
                drawColor = java.awt.Color.getHSBColor(hue, 0.78f, 1.0f);
            }
            ESPUtil.drawEntityBox(event, player, drawColor, 0.025);
        }
    }
}

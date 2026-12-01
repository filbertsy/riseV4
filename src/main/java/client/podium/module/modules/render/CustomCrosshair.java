package client.podium.module.modules.render;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderHudEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.render.RenderUtil;
import net.minecraft.client.MinecraftClient;

public class CustomCrosshair extends Module {

    public enum CrosshairType { CROSS, DOT, CIRCLE, DYNAMIC }

    private final ModeSetting<CrosshairType> type = new ModeSetting<>("Type", CrosshairType.CROSS, CrosshairType.values());
    private final ColorSetting color  = new ColorSetting("Color", new java.awt.Color(0xFFFFFFFF));
    private final NumberSetting size  = new NumberSetting("Size", 5, 1, 20, 1);
    private final NumberSetting gap   = new NumberSetting("Gap", 2, 0, 10, 1);
    private final MinecraftClient mc  = MinecraftClient.getInstance();

    public CustomCrosshair() {
        super("Custom Crosshair", "Replaces the default crosshair with a custom design", Category.RENDER);
        addSettings(type, color, size, gap);
    }

    @EventHandler
    public void onRender(RenderHudEvent event) {
        if (mc.player == null || mc.options.getPerspective().isFirstPerson() == false) return;
        int cx = mc.getWindow().getScaledWidth()  / 2;
        int cy = mc.getWindow().getScaledHeight() / 2;
        int col = color.getARGB();
        int s = size.getIntValue(), g = gap.getIntValue();

        switch (type.getValue()) {
            case CROSS -> {
                RenderUtil.fillRect(event.getContext(), cx - s, cy - 1, s - g, 2, col);
                RenderUtil.fillRect(event.getContext(), cx + g, cy - 1, s - g, 2, col);
                RenderUtil.fillRect(event.getContext(), cx - 1, cy - s, 2, s - g, col);
                RenderUtil.fillRect(event.getContext(), cx - 1, cy + g, 2, s - g, col);
            }
            case DOT -> {
                RenderUtil.fillRect(event.getContext(), cx - 1, cy - 1, 3, 3, col);
            }
            case CIRCLE, DYNAMIC -> {
                // Draw circle approximation using multiple small rects
                int r = s;
                for (int deg = 0; deg < 360; deg += 15) {
                    int px = (int)(cx + r * Math.cos(Math.toRadians(deg)));
                    int py = (int)(cy + r * Math.sin(Math.toRadians(deg)));
                    RenderUtil.fillRect(event.getContext(), px, py, 2, 2, col);
                }
            }
        }
    }
}

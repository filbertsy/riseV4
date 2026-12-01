package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderHudEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.render.RenderUtil;
import net.minecraft.client.MinecraftClient;

public class AttackIndicator extends Module {

    private final NumberSetting x     = new NumberSetting("X", 400, 0, 1920, 1);
    private final NumberSetting y     = new NumberSetting("Y", 240, 0, 1080, 1);
    private final BooleanSetting text = new BooleanSetting("Show Percent", true);

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public AttackIndicator() {
        super("Attack Indicator", "Displays attack cooldown progress", Category.COMBAT);
        addSettings(x, y, text);
    }

    @EventHandler
    public void onRender(RenderHudEvent event) {
        if (mc.player == null) return;
        float progress = mc.player.getAttackCooldownProgress(0f);
        int barW = 60, barH = 4;
        int px = x.getIntValue() - barW / 2, py = y.getIntValue();

        // Background
        RenderUtil.fillRect(event.getContext(), px, py, barW, barH, 0x88000000);
        // Fill
        int fillW = (int)(barW * progress);
        int col = progress >= 1f ? 0xFF55DDDD : progress >= 0.5f ? 0xFFFFAA00 : 0xFFFF3333;
        RenderUtil.fillRect(event.getContext(), px, py, fillW, barH, col);

        if (text.getValue()) {
            String pct = (int)(progress * 100) + "%";
            event.getContext().drawTextWithShadow(mc.textRenderer, pct, px + barW / 2 - 8, py + 7, 0xFFFFFFFF);
        }
    }
}

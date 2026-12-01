package client.podium.module.modules.misc;

import client.podium.PodiumClient;
import client.podium.event.EventHandler;
import client.podium.event.events.RenderHudEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.awt.Color;

public class ClientBranding extends Module {

    private final BooleanSetting showVersion = new BooleanSetting("Version",   true);
    private final BooleanSetting rainbow     = new BooleanSetting("Rainbow",   true);
    private final ColorSetting   color       = new ColorSetting("Color",       new Color(0xFF7B6CFF, true));
    private final BooleanSetting shadow      = new BooleanSetting("Shadow",    true);

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public ClientBranding() {
        super("Client Branding", "Displays the Podium watermark on the HUD", Category.MISC);
        addSettings(showVersion, rainbow, color, shadow);
    }

    @EventHandler
    public void onRender(RenderHudEvent event) {
        if (mc.textRenderer == null) return;
        DrawContext ctx = event.getContext();

        String name    = PodiumClient.NAME;
        String version = showVersion.getValue() ? " v" + PodiumClient.VERSION : "";
        int textW = mc.textRenderer.getWidth(name + version);

        int x = 3, y = 3;

        // Dark backing
        ctx.fill(x - 2, y - 2, x + textW + 4, y + 11, 0x88000000);

        int nameCol;
        if (rainbow.getValue()) {
            long t = System.currentTimeMillis() % 2000;
            nameCol = java.awt.Color.HSBtoRGB(t / 2000f, 0.6f, 1.0f);
        } else {
            nameCol = color.getARGB();
        }

        if (shadow.getValue()) {
            ctx.drawTextWithShadow(mc.textRenderer, name, x, y, nameCol);
            ctx.drawTextWithShadow(mc.textRenderer, version,
                x + mc.textRenderer.getWidth(name), y, 0xFFCCCCCC);
        } else {
            ctx.drawText(mc.textRenderer, name, x, y, nameCol, false);
            ctx.drawText(mc.textRenderer, version,
                x + mc.textRenderer.getWidth(name), y, 0xFFCCCCCC, false);
        }
    }
}

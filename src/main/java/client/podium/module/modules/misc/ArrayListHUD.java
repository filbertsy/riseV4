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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ArrayListHUD extends Module {

    public enum Position { TOP_RIGHT, TOP_LEFT, BOTTOM_RIGHT, BOTTOM_LEFT }

    private final ModeSetting<Position> pos     = new ModeSetting<>("Position", Position.TOP_RIGHT, Position.values());
    private final BooleanSetting rainbow        = new BooleanSetting("Rainbow",       true);
    private final ColorSetting   baseColor      = new ColorSetting("Color",           new Color(0xFF7B6CFF, true));
    private final BooleanSetting shadow         = new BooleanSetting("Shadow",        true);
    private final BooleanSetting sortByLength   = new BooleanSetting("Sort Length",   true);
    private final BooleanSetting showCategory   = new BooleanSetting("Show Category", false);
    private final BooleanSetting sideBar        = new BooleanSetting("Side Bar",      true);
    private final NumberSetting  paddingY       = new NumberSetting("Padding Y",      1, 0, 6, 1);

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public ArrayListHUD() {
        super("Array List", "Displays active modules on screen with rainbow colors", Category.MISC);
        addSettings(pos, rainbow, baseColor, shadow, sortByLength, showCategory, sideBar, paddingY);
    }

    @EventHandler
    public void onRender(RenderHudEvent event) {
        if (mc.player == null) return;
        DrawContext ctx = event.getContext();
        int sw = mc.getWindow().getScaledWidth();
        int sh = mc.getWindow().getScaledHeight();

        List<Module> enabled = new ArrayList<>(
            PodiumClient.get().getModuleManager().getEnabledModules());
        enabled.remove(this);
        if (enabled.isEmpty()) return;

        if (sortByLength.getValue()) {
            enabled.sort(Comparator.comparingInt(
                m -> -mc.textRenderer.getWidth(m.getName())));
        } else {
            enabled.sort(Comparator.comparing(Module::getName));
        }

        boolean right  = pos.getValue() == Position.TOP_RIGHT || pos.getValue() == Position.BOTTOM_RIGHT;
        boolean bottom = pos.getValue() == Position.BOTTOM_RIGHT || pos.getValue() == Position.BOTTOM_LEFT;

        int y = bottom ? sh - 10 - enabled.size() * (10 + paddingY.getIntValue()) : 2;
        int colorIdx = 0;

        for (Module m : enabled) {
            String name = showCategory.getValue()
                ? "[" + m.getCategory().getDisplayName().substring(0, 1) + "] " + m.getName()
                : m.getName();
            int textW = mc.textRenderer.getWidth(name);
            int x = right ? sw - textW - 4 : 4;

            int col;
            if (rainbow.getValue()) {
                long t   = System.currentTimeMillis() - colorIdx * 100L;
                float hue = (t % 2000) / 2000f;
                col = Color.HSBtoRGB(hue, 0.6f, 1.0f);
            } else {
                col = baseColor.getValue().getRGB();
            }

            // Background bar
            ctx.fill(right ? sw - textW - 6 : 2,
                     y - 1, right ? sw : textW + 6, y + 9, 0x55000000);

            // Side color bar
            if (sideBar.getValue()) {
                if (right) ctx.fill(sw - 2, y - 1, sw, y + 9, col);
                else       ctx.fill(2, y - 1, 4, y + 9, col);
            }

            if (shadow.getValue()) {
                ctx.drawTextWithShadow(mc.textRenderer, name, x, y, col);
            } else {
                ctx.drawText(mc.textRenderer, name, x, y, col, false);
            }

            y += 10 + paddingY.getIntValue();
            colorIdx++;
        }
    }
}

package client.podium.module.modules.movement;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderHudEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;

import java.util.Locale;

public class SpeedDisplay extends Module {
    private final NumberSetting x = new NumberSetting("X", 10, 0, 1920, 1);
    private final NumberSetting y = new NumberSetting("Y", 310, 0, 1080, 1);
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public SpeedDisplay() {
        super("Speed Display", "Shows horizontal movement speed in blocks per second", Category.MOVEMENT);
        addSettings(x, y);
    }

    @EventHandler
    public void onRender(RenderHudEvent event) {
        if (mc.player == null) return;
        double dx = mc.player.getX() - mc.player.prevX;
        double dz = mc.player.getZ() - mc.player.prevZ;
        double bps = Math.sqrt(dx * dx + dz * dz) * 20.0;
        String label = String.format(Locale.ROOT, "Speed: %.2f b/s", bps);
        event.getContext().drawTextWithShadow(mc.textRenderer, label,
            x.getIntValue(), y.getIntValue(), 0xFFFFFFFF);
    }
}

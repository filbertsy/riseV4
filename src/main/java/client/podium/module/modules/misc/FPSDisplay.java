package client.podium.module.modules.misc;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderHudEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import net.minecraft.client.MinecraftClient;

public class FPSDisplay extends Module {

    private final NumberSetting x = new NumberSetting("X", 2,  0, 1920, 1);
    private final NumberSetting y = new NumberSetting("Y", 42, 0, 1080, 1);

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public FPSDisplay() {
        super("FPS Display", "Shows frames per second on the HUD", Category.MISC);
        addSettings(x, y);
    }

    @EventHandler
    public void onRender(RenderHudEvent event) {
        if (mc.textRenderer == null) return;
        int fps = mc.getCurrentFps();
        int col = fps >= 60 ? 0xFF55FF55 : fps >= 30 ? 0xFFFFFF55 : 0xFFFF5555;
        event.getContext().drawTextWithShadow(
            mc.textRenderer, "FPS: " + fps, x.getIntValue(), y.getIntValue(), col);
    }
}

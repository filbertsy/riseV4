package client.podium.module.modules.movement;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderHudEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;

import java.util.Locale;

public class MotionDisplay extends Module {
    private final NumberSetting x = new NumberSetting("X", 10, 0, 1920, 1);
    private final NumberSetting y = new NumberSetting("Y", 300, 0, 1080, 1);
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public MotionDisplay() {
        super("Motion Display", "Displays the player's current velocity on the HUD", Category.MOVEMENT);
        addSettings(x, y);
    }

    @EventHandler
    public void onRender(RenderHudEvent event) {
        if (mc.player == null) return;
        var velocity = mc.player.getVelocity();
        String text = String.format(Locale.ROOT, "X: %.3f  Y: %.3f  Z: %.3f",
            velocity.x, velocity.y, velocity.z);
        event.getContext().drawTextWithShadow(mc.textRenderer, text,
            x.getIntValue(), y.getIntValue(), 0xFFFFFFFF);
    }
}

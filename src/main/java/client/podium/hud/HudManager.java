package client.podium.hud;

import client.podium.event.events.RenderHudEvent;
import client.podium.PodiumClient;
import net.minecraft.client.gui.DrawContext;

public class HudManager {

    public void render(DrawContext context, float delta) {
        // Post RenderHudEvent — all HUD modules listen to it
        PodiumClient.get().getEventBus().post(new RenderHudEvent(context, delta));
    }
}

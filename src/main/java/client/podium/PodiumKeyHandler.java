package client.podium;

import client.podium.event.EventHandler;
import client.podium.event.events.KeyInputEvent;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public class PodiumKeyHandler {

    private static final MinecraftClient mc = MinecraftClient.getInstance();

    @EventHandler
    public void onKey(KeyInputEvent event) {
        if (!event.isPress()) return;

        // Right Shift = open ClickGUI
        if (event.getKey() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            mc.execute(() -> mc.setScreen(PodiumClient.get().getClickGUI()));
        }
    }
}

package client.podium.module.modules.misc;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderHudEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;

public class PingDisplay extends Module {

    private final NumberSetting x = new NumberSetting("X", 2,  0, 1920, 1);
    private final NumberSetting y = new NumberSetting("Y", 50, 0, 1080, 1);

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public PingDisplay() {
        super("Ping Display", "Shows server ping on the HUD", Category.MISC);
        addSettings(x, y);
    }

    @EventHandler
    public void onRender(RenderHudEvent event) {
        if (mc.getNetworkHandler() == null || mc.player == null || mc.textRenderer == null) return;
        PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        if (entry == null) return;
        int ping = entry.getLatency();
        int col  = ping < 50 ? 0xFF55FF55 : ping < 100 ? 0xFFFFFF55 : ping < 200 ? 0xFFFFAA00 : 0xFFFF5555;
        event.getContext().drawTextWithShadow(
            mc.textRenderer, "Ping: " + ping + "ms", x.getIntValue(), y.getIntValue(), col);
    }
}

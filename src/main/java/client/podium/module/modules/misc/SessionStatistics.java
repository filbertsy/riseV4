package client.podium.module.modules.misc;
import client.podium.event.EventHandler;
import client.podium.event.events.GameJoinEvent;
import client.podium.event.events.RenderHudEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
public class SessionStatistics extends Module {
    private final NumberSetting x = new NumberSetting("X", 10, 0, 1920, 1);
    private final NumberSetting y = new NumberSetting("Y", 320, 0, 1080, 1);
    private long sessionStart = System.currentTimeMillis();
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public SessionStatistics() { super("Session Statistics", "Displays session duration and connection info", Category.MISC); addSettings(x, y); }
    @EventHandler public void onJoin(GameJoinEvent e) { sessionStart = System.currentTimeMillis(); }
    @EventHandler public void onRender(RenderHudEvent event) {
        long elapsed = (System.currentTimeMillis() - sessionStart) / 1000;
        long h = elapsed/3600, m = (elapsed%3600)/60, s = elapsed%60;
        event.getContext().drawTextWithShadow(mc.textRenderer, String.format("Session: %02d:%02d:%02d", h, m, s), x.getIntValue(), y.getIntValue(), 0xFFFFFFFF);
    }
}

package client.podium.module.modules.world;
import client.podium.event.EventHandler;
import client.podium.event.events.RenderHudEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
public class WorldTime extends Module {
    private final NumberSetting x = new NumberSetting("X", 10, 0, 1920, 1);
    private final NumberSetting y = new NumberSetting("Y", 300, 0, 1080, 1);
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public WorldTime() { super("World Time", "Displays world time in Minecraft and real format", Category.WORLD); addSettings(x, y); }
    @EventHandler public void onRender(RenderHudEvent event) {
        if (mc.world == null) return;
        long ticks = mc.world.getTimeOfDay() % 24000;
        int hours = (int)((ticks / 1000 + 6) % 24), mins = (int)((ticks % 1000) * 60 / 1000);
        event.getContext().drawTextWithShadow(mc.textRenderer, String.format("Time: %02d:%02d", hours, mins), x.getIntValue(), y.getIntValue(), 0xFFFFFFFF);
    }
}

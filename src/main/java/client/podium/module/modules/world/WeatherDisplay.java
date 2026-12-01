package client.podium.module.modules.world;
import client.podium.event.EventHandler;
import client.podium.event.events.RenderHudEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
public class WeatherDisplay extends Module {
    private final NumberSetting x = new NumberSetting("X", 10, 0, 1920, 1);
    private final NumberSetting y = new NumberSetting("Y", 310, 0, 1080, 1);
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public WeatherDisplay() { super("Weather Display", "Shows current weather conditions on HUD", Category.WORLD); addSettings(x, y); }
    @EventHandler public void onRender(RenderHudEvent event) {
        if (mc.world == null) return;
        String weather = mc.world.isThundering() ? "Thunder" : mc.world.isRaining() ? "Rain" : "Clear";
        event.getContext().drawTextWithShadow(mc.textRenderer, "Weather: " + weather, x.getIntValue(), y.getIntValue(), 0xFFFFFFFF);
    }
}

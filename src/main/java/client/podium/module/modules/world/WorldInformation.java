package client.podium.module.modules.world;
import client.podium.event.EventHandler;
import client.podium.event.events.RenderHudEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.World;
public class WorldInformation extends Module {
    private final NumberSetting x = new NumberSetting("X", 10, 0, 1920, 1);
    private final NumberSetting y = new NumberSetting("Y", 240, 0, 1080, 1);
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public WorldInformation() { super("World Information", "Displays dimension, day count and world seed info", Category.WORLD); addSettings(x, y); }
    @EventHandler public void onRender(RenderHudEvent event) {
        if (mc.world == null) return;
        RegistryKey<World> dim = mc.world.getRegistryKey();
        String dimName = dim.getValue().getPath();
        long day = mc.world.getTimeOfDay() / 24000L;
        event.getContext().drawTextWithShadow(mc.textRenderer, "Dim: " + dimName, x.getIntValue(), y.getIntValue(), 0xFFFFFFFF);
        event.getContext().drawTextWithShadow(mc.textRenderer, "Day: " + day, x.getIntValue(), y.getIntValue()+10, 0xFFFFFFFF);
    }
}

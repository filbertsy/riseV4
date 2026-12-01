package client.podium.module.modules.world;
import client.podium.event.EventHandler;
import client.podium.event.events.RenderHudEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.world.biome.Biome;
public class BiomeDisplay extends Module {
    private final NumberSetting x = new NumberSetting("X", 10, 0, 1920, 1);
    private final NumberSetting y = new NumberSetting("Y", 260, 0, 1080, 1);
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public BiomeDisplay() { super("Biome Display", "Shows the current biome name on the HUD", Category.WORLD); addSettings(x, y); }
    @EventHandler public void onRender(RenderHudEvent event) {
        if (mc.world == null || mc.player == null) return;
        RegistryEntry<Biome> biome = mc.world.getBiome(mc.player.getBlockPos());
        String name = biome.getKey().map(k -> k.getValue().getPath()).orElse("unknown");
        event.getContext().drawTextWithShadow(mc.textRenderer, "Biome: " + name, x.getIntValue(), y.getIntValue(), 0xFF88FF88);
    }
}

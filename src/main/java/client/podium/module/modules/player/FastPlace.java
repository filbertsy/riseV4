package client.podium.module.modules.player;
import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
public class FastPlace extends Module {
    private final NumberSetting delay = new NumberSetting("Delay", 0, 0, 4, 1);
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public FastPlace() { super("Fast Place", "Reduces delay between block placements", Category.PLAYER); addSettings(delay); }
    @EventHandler public void onTick(TickEvent event) {
        if (mc.player == null) return;
        // Minecraft 1.21.4 keeps itemUseCooldown private; an accessor mixin is required.
    }
}

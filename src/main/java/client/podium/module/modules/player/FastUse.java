package client.podium.module.modules.player;
import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import net.minecraft.client.MinecraftClient;
public class FastUse extends Module {
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public FastUse() { super("Fast Use", "Increases item use speed for bows, food, etc.", Category.PLAYER); }
    @EventHandler public void onTick(TickEvent event) {
        // Minecraft 1.21.4 keeps itemUseCooldown private; an accessor mixin is required.
    }
}

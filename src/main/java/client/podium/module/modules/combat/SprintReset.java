package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.AttackEntityEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import net.minecraft.client.MinecraftClient;

public class SprintReset extends Module {

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public SprintReset() {
        super("Sprint Reset", "Resets sprint on hit to increase damage output", Category.COMBAT);
    }

    @EventHandler
    public void onAttack(AttackEntityEvent event) {
        if (mc.player != null) {
            mc.player.setSprinting(false);
            mc.player.setSprinting(true);
        }
    }
}

package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.AttackEntityEvent;
import client.podium.event.events.RenderHudEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayDeque;
import java.util.Deque;

public class CPSCounter extends Module {

    private final Deque<Long> clicks = new ArrayDeque<>();
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public CPSCounter() {
        super("CPS Counter", "Displays real-time clicks per second", Category.COMBAT);
    }

    @EventHandler
    public void onAttack(AttackEntityEvent event) {
        clicks.addLast(System.currentTimeMillis());
    }

    @EventHandler
    public void onRender(RenderHudEvent event) {
        long now = System.currentTimeMillis();
        clicks.removeIf(t -> now - t > 1000);
        int cps = clicks.size();
        event.getContext().drawTextWithShadow(mc.textRenderer, "CPS: " + cps, 10, 150, 0xFFAAAAAA);
    }

    public int getCPS() {
        long now = System.currentTimeMillis();
        clicks.removeIf(t -> now - t > 1000);
        return clicks.size();
    }
}

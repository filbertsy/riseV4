package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.AttackEntityEvent;
import client.podium.event.events.GameJoinEvent;
import client.podium.event.events.RenderHudEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import net.minecraft.client.MinecraftClient;

public class CombatStatistics extends Module {

    private final NumberSetting x = new NumberSetting("X", 10, 0, 1920, 1);
    private final NumberSetting y = new NumberSetting("Y", 200, 0, 1080, 1);

    private int hits   = 0;
    private int kills  = 0;
    private long sessionStart;
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public CombatStatistics() {
        super("Combat Statistics", "Tracks and displays combat stats for the session", Category.COMBAT);
        addSettings(x, y);
    }

    @Override protected void onEnable() { sessionStart = System.currentTimeMillis(); }

    @EventHandler public void onJoin(GameJoinEvent event)   { hits = 0; kills = 0; sessionStart = System.currentTimeMillis(); }
    @EventHandler public void onAttack(AttackEntityEvent e) { hits++; }

    @EventHandler
    public void onRender(RenderHudEvent event) {
        if (mc.textRenderer == null) return;
        long elapsed = (System.currentTimeMillis() - sessionStart) / 1000;
        event.getContext().drawTextWithShadow(mc.textRenderer, "Hits: "  + hits,  x.getIntValue(), y.getIntValue(),      0xFFFFFFFF);
        event.getContext().drawTextWithShadow(mc.textRenderer, "Kills: " + kills, x.getIntValue(), y.getIntValue() + 10, 0xFFFF5555);
        event.getContext().drawTextWithShadow(mc.textRenderer, "Time: "  + elapsed + "s", x.getIntValue(), y.getIntValue() + 20, 0xFFAAAAAA);
    }
}

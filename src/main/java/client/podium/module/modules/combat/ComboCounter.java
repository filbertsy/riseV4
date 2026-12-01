package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.AttackEntityEvent;
import client.podium.event.events.RenderHudEvent;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import client.podium.util.render.RenderUtil;
import net.minecraft.client.MinecraftClient;

public class ComboCounter extends Module {

    private final NumberSetting x = new NumberSetting("X", 10, 0, 1920, 1);
    private final NumberSetting y = new NumberSetting("Y", 100, 0, 1080, 1);
    private final NumberSetting timeout = new NumberSetting("Timeout (s)", 3, 1, 10, 1);

    private int combo = 0;
    private long lastHitTime = 0;
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public ComboCounter() {
        super("Combo Counter", "Tracks and displays hit combo streaks", Category.COMBAT);
        addSettings(x, y, timeout);
    }

    @EventHandler
    public void onAttack(AttackEntityEvent event) {
        combo++;
        lastHitTime = System.currentTimeMillis();
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (System.currentTimeMillis() - lastHitTime > timeout.getValue() * 1000L) combo = 0;
    }

    @EventHandler
    public void onRender(RenderHudEvent event) {
        if (combo == 0) return;
        String text = combo + "x Combo";
        RenderUtil.fillRoundedRect(event.getContext(), x.getIntValue(), y.getIntValue(), 80, 18, 3, 0xCC111122);
        event.getContext().drawTextWithShadow(mc.textRenderer, text, x.getIntValue() + 5, y.getIntValue() + 5, 0xFFFFDD44);
    }

    public int getCombo() { return combo; }
}

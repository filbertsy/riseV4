package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.VelocityEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;

public class AntiKnockback extends Module {

    private final NumberSetting horizontal = new NumberSetting("Horizontal %", 0, 0, 100, 5);
    private final NumberSetting vertical   = new NumberSetting("Vertical %",   0, 0, 100, 5);

    public AntiKnockback() {
        super("Anti Knockback", "Reduces knockback received from all sources", Category.COMBAT);
        addSettings(horizontal, vertical);
    }

    @EventHandler
    public void onVelocity(VelocityEvent event) {
        double hFactor = 1.0 - (horizontal.getValue() / 100.0);
        double vFactor = 1.0 - (vertical.getValue() / 100.0);
        event.setX(event.getX() * hFactor);
        event.setY(event.getY() * vFactor);
        event.setZ(event.getZ() * hFactor);
    }
}

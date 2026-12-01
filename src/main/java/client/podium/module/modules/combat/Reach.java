package client.podium.module.modules.combat;

import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;

public class Reach extends Module {

    private final NumberSetting attackReach   = new NumberSetting("Attack Reach",   3.5, 3.0, 6.0, 0.05);
    private final NumberSetting interactReach = new NumberSetting("Interact Reach", 4.5, 3.0, 8.0, 0.1);
    private final NumberSetting randomOffset  = new NumberSetting("Randomize",      0.0, 0.0, 0.3, 0.01);
    private final BooleanSetting onlyAttack   = new BooleanSetting("Attack Only",   true);

    public Reach() {
        super("Reach", "Extends attack and interaction reach beyond vanilla limits", Category.COMBAT);
        addSettings(attackReach, interactReach, randomOffset, onlyAttack);
    }

    public double getAttackReach() {
        double base = attackReach.getValue();
        if (randomOffset.getValue() > 0)
            base += (Math.random() - 0.5) * randomOffset.getValue() * 2;
        return base;
    }

    public double getInteractReach() {
        return onlyAttack.getValue() ? interactReach.getValue() : interactReach.getValue();
    }
}

package client.podium.module.modules.combat;

import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;

public class Hitbox extends Module {

    private final NumberSetting expansion = new NumberSetting("Expansion", 0.15, 0.0, 1.0, 0.01);

    public Hitbox() {
        super("Hitbox", "Expands entity hitboxes to make them easier to hit", Category.COMBAT);
        addSettings(expansion);
    }

    public double getExpansion() { return expansion.getValue(); }
}

package client.podium.module.modules.movement;

import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;

public class Step extends Module {
    private final NumberSetting height = new NumberSetting("Height", 1.0, 0.6, 2.0, 0.1);

    public Step() {
        super("Step", "Increases the local player's step height", Category.MOVEMENT);
        addSettings(height);
    }

    public float getHeight() {
        return height.getFloatValue();
    }
}

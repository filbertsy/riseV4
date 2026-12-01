package client.podium.module.modules.render;

import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;

public class TimeCustomization extends Module {
    private final NumberSetting time = new NumberSetting("Time", 6000, 0, 24000, 100);

    public TimeCustomization() {
        super("Time Customization", "Overrides the client-side sky time without changing world time", Category.RENDER);
        addSettings(time);
    }

    public int getCustomTime() {
        return time.getIntValue();
    }
}
package client.podium.module.modules.render;

import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;

public class NoHurtCamera extends Module {

    private final BooleanSetting hurtTilt  = new BooleanSetting("Hurt Tilt",  true);
    private final BooleanSetting nausea    = new BooleanSetting("Nausea",     true);
    private final BooleanSetting bobbing   = new BooleanSetting("No Bobbing", false);

    public NoHurtCamera() {
        super("No Hurt Camera", "Disables camera shake effects on damage and nausea", Category.RENDER);
        addSettings(hurtTilt, nausea, bobbing);
    }

    public boolean noHurtTilt() { return hurtTilt.getValue(); }
    public boolean noNausea()   { return nausea.getValue(); }
    public boolean noBobbing()  { return bobbing.getValue(); }
}

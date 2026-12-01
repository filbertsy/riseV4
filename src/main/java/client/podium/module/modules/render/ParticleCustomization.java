package client.podium.module.modules.render;

import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;

public class ParticleCustomization extends Module {

    public enum ParticleLevel { ALL, DECREASED, MINIMAL, NONE }

    private final ModeSetting<ParticleLevel> level = new ModeSetting<>("Level", ParticleLevel.DECREASED, ParticleLevel.values());
    private final NumberSetting multiplier = new NumberSetting("Multiplier", 1.0, 0.0, 5.0, 0.1);

    public ParticleCustomization() {
        super("Particle Customization", "Controls particle rendering level and density", Category.RENDER);
        addSettings(level, multiplier);
    }
}

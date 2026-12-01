package client.podium.module.modules.render;

import client.podium.event.EventHandler;
import client.podium.event.events.FovEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.BooleanSetting;
import client.podium.setting.NumberSetting;

/**
 * Replaces the vanilla camera FOV with a configurable value.
 * Zoom remains independent and can still be layered on top.
 */
public class CustomFOV extends Module {

    private final NumberSetting fov = new NumberSetting(
        "FOV", "Camera field of view", 90.0, 30.0, 150.0, 1.0
    );
    private final BooleanSetting smooth = new BooleanSetting("Smooth Transition", true);
    private final NumberSetting transitionSpeed = new NumberSetting(
        "Transition Speed", 0.18, 0.05, 1.0, 0.01
    );

    private float currentFov = 90.0f;
    private boolean initialized;

    public CustomFOV() {
        super("Custom FOV", "Sets a custom camera field of view", Category.RENDER);
        addSettings(fov, smooth, transitionSpeed);
    }

    @EventHandler
    public void onFov(FovEvent event) {
        float target = fov.getFloatValue();

        if (!initialized) {
            currentFov = target;
            initialized = true;
        } else if (smooth.getValue()) {
            currentFov += (target - currentFov) * transitionSpeed.getFloatValue();
        } else {
            currentFov = target;
        }

        event.setFov(currentFov);
    }

    @Override
    protected void onDisable() {
        initialized = false;
    }
}

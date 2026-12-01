package client.podium.module.modules.render;

import client.podium.event.EventHandler;
import client.podium.event.events.FovEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;

public class Zoom extends Module {

    private final NumberSetting zoomFactor  = new NumberSetting("Zoom Factor",  4.0, 1.5, 20.0, 0.5);
    private final BooleanSetting smoothZoom = new BooleanSetting("Smooth Zoom", true);
    private final NumberSetting  scrollSens = new NumberSetting("Scroll Sens",  1.0, 0.1, 5.0, 0.1);

    private float currentZoom = 1.0f;

    public Zoom() {
        super("Zoom", "Zooms the camera in like a scope, with smooth interpolation", Category.RENDER);
        addSettings(zoomFactor, smoothZoom, scrollSens);
    }

    @EventHandler
    public void onFov(FovEvent event) {
        float target = zoomFactor.getFloatValue();
        if (smoothZoom.getValue()) {
            currentZoom += (target - currentZoom) * 0.15f;
        } else {
            currentZoom = target;
        }
        event.setFov(event.getFov() / currentZoom);
    }

    @Override protected void onDisable() { currentZoom = 1.0f; }

    public double getZoomFactor() { return zoomFactor.getValue(); }
}

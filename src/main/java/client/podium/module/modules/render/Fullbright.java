package client.podium.module.modules.render;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;

public class Fullbright extends Module {

    private final NumberSetting gamma   = new NumberSetting("Gamma",    15.0, 1.0, 20.0, 0.5);
    private double savedGamma = 1.0;
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public Fullbright() {
        super("Fullbright", "Increases gamma to illuminate dark caves and areas", Category.RENDER);
        addSettings(gamma);
    }

    @Override
    protected void onEnable() {
        if (mc.options != null) savedGamma = mc.options.getGamma().getValue();
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.options != null) mc.options.getGamma().setValue(gamma.getValue());
    }

    @Override
    protected void onDisable() {
        if (mc.options != null) mc.options.getGamma().setValue(savedGamma);
    }
}

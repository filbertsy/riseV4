package client.podium.module.modules.render;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import net.minecraft.client.MinecraftClient;

public class WeatherCustomization extends Module {

    public enum WeatherMode { CLEAR, RAIN, THUNDER }

    private final ModeSetting<WeatherMode> weather = new ModeSetting<>("Weather", WeatherMode.CLEAR, WeatherMode.values());
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public WeatherCustomization() {
        super("Weather Customization", "Overrides rendered weather client-side", Category.RENDER);
        addSettings(weather);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.world == null) return;
        switch (weather.getValue()) {
            case CLEAR   -> { mc.world.setRainGradient(0f); mc.world.setThunderGradient(0f); }
            case RAIN    -> { mc.world.setRainGradient(1f); mc.world.setThunderGradient(0f); }
            case THUNDER -> { mc.world.setRainGradient(1f); mc.world.setThunderGradient(1f); }
        }
    }
}

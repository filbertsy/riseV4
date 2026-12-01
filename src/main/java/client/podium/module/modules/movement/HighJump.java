package client.podium.module.modules.movement;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;

public class HighJump extends Module {
    private final NumberSetting boost = new NumberSetting("Boost", 0.4, 0.1, 2.0, 0.05);
    private final MinecraftClient mc = MinecraftClient.getInstance();
    private boolean boostApplied;

    public HighJump() {
        super("High Jump", "Adds one configurable upward boost per jump", Category.MOVEMENT);
        addSettings(boost);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) {
            boostApplied = false;
            return;
        }
        if (mc.player.isOnGround()) {
            boostApplied = false;
            return;
        }
        if (!boostApplied && mc.player.getVelocity().y > 0.08) {
            var velocity = mc.player.getVelocity();
            mc.player.setVelocity(velocity.x, velocity.y + boost.getValue(), velocity.z);
            boostApplied = true;
        }
    }

    @Override
    protected void onDisable() {
        boostApplied = false;
    }
}

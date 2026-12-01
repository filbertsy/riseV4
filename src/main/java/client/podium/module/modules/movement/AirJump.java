package client.podium.module.modules.movement;

import client.podium.event.EventHandler;
import client.podium.event.events.KeyInputEvent;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;

public class AirJump extends Module {
    private final NumberSetting maxJumps = new NumberSetting("Max Jumps", 2, 1, 5, 1);
    private final MinecraftClient mc = MinecraftClient.getInstance();
    private int jumpsUsed;

    public AirJump() {
        super("Air Jump", "Allows a limited number of additional mid-air jumps", Category.MOVEMENT);
        addSettings(maxJumps);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) {
            jumpsUsed = 0;
            return;
        }
        if (mc.player.isOnGround() || mc.player.isClimbing() || mc.player.isTouchingWater()) {
            jumpsUsed = 0;
        }
    }

    @EventHandler
    public void onKey(KeyInputEvent event) {
        if (!event.isPress() || mc.player == null || mc.currentScreen != null) return;
        if (!mc.options.jumpKey.matchesKey(event.getKey(), 0)) return;
        if (mc.player.isOnGround() || jumpsUsed >= maxJumps.getIntValue()) return;

        var velocity = mc.player.getVelocity();
        mc.player.setVelocity(velocity.x, 0.42, velocity.z);
        mc.player.velocityModified = true;
        jumpsUsed++;
    }

    @Override
    protected void onDisable() {
        jumpsUsed = 0;
    }
}

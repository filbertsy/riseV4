package client.podium.module.modules.movement;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;

public class Spider extends Module {
    private final NumberSetting speed = new NumberSetting("Climb Speed", 0.2, 0.05, 0.5, 0.05);
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public Spider() {
        super("Spider", "Climbs slowly when pressed against a solid wall", Category.MOVEMENT);
        addSettings(speed);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null || mc.player.hasVehicle()) return;
        if (!mc.player.horizontalCollision || mc.player.isOnGround()
            || mc.player.isTouchingWater() || mc.player.isInLava()) return;

        var velocity = mc.player.getVelocity();
        if (velocity.y < speed.getValue()) {
            mc.player.setVelocity(velocity.x, speed.getValue(), velocity.z);
        }
    }
}

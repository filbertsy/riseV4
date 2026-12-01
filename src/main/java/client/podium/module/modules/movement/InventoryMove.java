package client.podium.module.modules.movement;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;

public class InventoryMove extends Module {
    private final NumberSetting speed = new NumberSetting("Speed", 0.2, 0.05, 0.6, 0.05);
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public InventoryMove() {
        super("Inventory Move", "Allows movement while the player inventory is open", Category.MOVEMENT);
        addSettings(speed);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null || !(mc.currentScreen instanceof InventoryScreen)) return;

        float forward = mc.player.input.movementForward;
        float sideways = mc.player.input.movementSideways;
        if (forward == 0 && sideways == 0) return;

        double yaw = Math.toRadians(mc.player.getYaw());
        double x = -Math.sin(yaw) * forward + Math.cos(yaw) * sideways;
        double z = Math.cos(yaw) * forward + Math.sin(yaw) * sideways;
        double length = Math.sqrt(x * x + z * z);
        if (length == 0) return;

        double amount = speed.getValue();
        mc.player.setVelocity(x / length * amount, mc.player.getVelocity().y, z / length * amount);
    }
}

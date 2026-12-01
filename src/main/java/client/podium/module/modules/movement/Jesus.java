package client.podium.module.modules.movement;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.ModeSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

public class Jesus extends Module {

    public enum JesusMode { VANILLA, SOLID, SNEAK }

    private final ModeSetting<JesusMode> mode =
        new ModeSetting<>("Mode", JesusMode.VANILLA, JesusMode.values());

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public Jesus() {
        super("Jesus", "Allows walking on water surfaces", Category.MOVEMENT);
        addSettings(mode);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) return;
        boolean inFluid = mc.player.isTouchingWater() || mc.player.isInLava();
        if (!inFluid) return;

        switch (mode.getValue()) {
            case VANILLA -> {
                Vec3d vel = mc.player.getVelocity();
                if (vel.y < 0) {
                    mc.player.setVelocity(vel.x, Math.min(vel.y + 0.1, 0.1), vel.z);
                }
            }
            case SOLID -> {
                mc.player.setVelocity(mc.player.getVelocity().x, 0.1,
                                      mc.player.getVelocity().z);
            }
            case SNEAK -> {
                if (mc.options.sneakKey.isPressed()) return;
                mc.player.setVelocity(mc.player.getVelocity().x, 0.05,
                                      mc.player.getVelocity().z);
            }
        }
    }
}

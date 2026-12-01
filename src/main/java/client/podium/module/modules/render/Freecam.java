package client.podium.module.modules.render;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public class Freecam extends Module {

    private final NumberSetting speed = new NumberSetting("Speed", 0.5, 0.1, 5.0, 0.1);
    private Vec3d savedPos;
    private float savedYaw, savedPitch;
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public Freecam() {
        super("Freecam", "Detaches camera allowing free exploration", Category.RENDER);
        addSettings(speed);
    }

    @Override
    protected void onEnable() {
        if (mc.player != null) {
            savedPos   = mc.player.getPos();
            savedYaw   = mc.player.getYaw();
            savedPitch = mc.player.getPitch();
        }
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null) return;
        double spd = speed.getValue();
        double yaw = Math.toRadians(mc.player.getYaw());
        double vx = 0, vy = 0, vz = 0;
        if (mc.options.forwardKey.isPressed()) { vx += -Math.sin(yaw) * spd; vz += Math.cos(yaw) * spd; }
        if (mc.options.backKey.isPressed())    { vx +=  Math.sin(yaw) * spd; vz -= Math.cos(yaw) * spd; }
        if (mc.options.jumpKey.isPressed())    vy =  spd;
        if (mc.options.sneakKey.isPressed())   vy = -spd;
        mc.player.setVelocity(vx, vy, vz);
        mc.player.noClip = true;
    }

    @Override
    protected void onDisable() {
        if (mc.player == null) return;
        mc.player.noClip = false;
        if (savedPos != null) mc.player.setPos(savedPos.x, savedPos.y, savedPos.z);
        mc.player.setYaw(savedYaw);
        mc.player.setPitch(savedPitch);
        mc.player.setVelocity(Vec3d.ZERO);
    }
}

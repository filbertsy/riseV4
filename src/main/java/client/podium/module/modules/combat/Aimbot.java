package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.BooleanSetting;
import client.podium.setting.NumberSetting;
import client.podium.util.player.EntityUtil;
import client.podium.util.player.RotationUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

import java.util.Comparator;

public class Aimbot extends Module {
    private final NumberSetting range = new NumberSetting("Range", 5.0, 1.0, 10.0, 0.1);
    private final NumberSetting speed = new NumberSetting("Speed", 3.0, 0.5, 15.0, 0.5);
    private final NumberSetting fov = new NumberSetting("FOV", 90.0, 5.0, 180.0, 5.0);
    private final BooleanSetting players = new BooleanSetting("Players", true);
    private final BooleanSetting mobs = new BooleanSetting("Mobs", false);
    private final BooleanSetting onlyAttacking = new BooleanSetting("Only Attacking", false);
    private final BooleanSetting lineOfSight = new BooleanSetting("Line of Sight", true);

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public Aimbot() {
        super("Aimbot", "Smoothly aims at valid targets within the configured field of view", Category.COMBAT);
        addSettings(range, speed, fov, players, mobs, onlyAttacking, lineOfSight);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (onlyAttacking.getValue() && !mc.options.attackKey.isPressed()) return;

        LivingEntity target = findTarget();
        if (target == null) return;

        float[] angles = RotationUtil.getRotations(target);
        float[] smoothed = RotationUtil.smoothRotation(
            mc.player.getYaw(), mc.player.getPitch(),
            angles[0], angles[1], speed.getFloatValue()
        );

        mc.player.setYaw(smoothed[0]);
        mc.player.setPitch(smoothed[1]);
    }

    private LivingEntity findTarget() {
        double maxFov = fov.getValue();
        return EntityUtil.getSortedTargets(
            range.getValue(),
            entity -> {
                if (entity instanceof PlayerEntity && !players.getValue()) return false;
                if (entity instanceof MobEntity && !mobs.getValue()) return false;
                if (!EntityUtil.isValidTarget(entity)) return false;
                if (lineOfSight.getValue() && !mc.player.canSee(entity)) return false;

                float[] angles = RotationUtil.getRotations(entity);
                float yawDelta = Math.abs(MathHelper.wrapDegrees(angles[0] - mc.player.getYaw()));
                float pitchDelta = Math.abs(MathHelper.wrapDegrees(angles[1] - mc.player.getPitch()));
                double angularDistance = Math.hypot(yawDelta, pitchDelta);
                return angularDistance <= maxFov * 0.5;
            },
            Comparator.comparingDouble(entity -> {
                float[] angles = RotationUtil.getRotations(entity);
                float yawDelta = MathHelper.wrapDegrees(angles[0] - mc.player.getYaw());
                float pitchDelta = MathHelper.wrapDegrees(angles[1] - mc.player.getPitch());
                return Math.hypot(yawDelta, pitchDelta);
            })
        ).stream().findFirst().orElse(null);
    }
}

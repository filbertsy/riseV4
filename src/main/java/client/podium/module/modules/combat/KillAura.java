package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.math.Timer;
import client.podium.util.player.EntityUtil;
import client.podium.util.player.RotationUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;

import java.util.Comparator;
import java.util.List;

public class KillAura extends Module {

    public enum SortMode  { DISTANCE, HEALTH, ANGLE }
    public enum RotMode   { SILENT, LEGIT, NONE }
    public enum SwingMode { MAIN, OFF, NONE }

    private final NumberSetting range       = new NumberSetting("Range",         3.5, 1.0, 6.0, 0.05);
    private final NumberSetting cps         = new NumberSetting("CPS",           12,  1,   20,  1);
    private final ModeSetting<SortMode> sort   = new ModeSetting<>("Sort",   SortMode.DISTANCE, SortMode.values());
    private final ModeSetting<RotMode>  rotate = new ModeSetting<>("Rotate", RotMode.SILENT,    RotMode.values());
    private final ModeSetting<SwingMode> swing = new ModeSetting<>("Swing",  SwingMode.MAIN,    SwingMode.values());
    private final BooleanSetting players    = new BooleanSetting("Players",      true);
    private final BooleanSetting mobs       = new BooleanSetting("Mobs",         false);
    private final BooleanSetting raytrace   = new BooleanSetting("Raytrace",     true);
    private final BooleanSetting thruWalls  = new BooleanSetting("Thru Walls",   false);
    private final BooleanSetting autoWeapon = new BooleanSetting("Auto Weapon",  false);
    private final NumberSetting fov         = new NumberSetting("FOV",           360, 10, 360, 5);
    private final BooleanSetting sprintReset= new BooleanSetting("Sprint Reset", false);
    private final BooleanSetting onlyFullCD = new BooleanSetting("Full Cooldown",false);

    private final Timer attackTimer = new Timer();
    private LivingEntity target;
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public KillAura() {
        super("Kill Aura", "Attacks nearby entities automatically", Category.COMBAT);
        addSettings(range, cps, sort, rotate, swing, players, mobs,
                    raytrace, thruWalls, autoWeapon, fov, sprintReset, onlyFullCD);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null || mc.currentScreen != null) return;

        target = findTarget();
        if (target == null) return;

        long msPerAttack = (long)(1000.0 / cps.getValue());
        if (!attackTimer.hasPassed(msPerAttack)) return;
        if (onlyFullCD.getValue() && mc.player.getAttackCooldownProgress(0f) < 1f) return;

        // Auto-weapon
        if (autoWeapon.getValue()) {
            int best = -1; float bestDmg = 0;
            for (int i = 0; i < 9; i++) {
                var stack = mc.player.getInventory().getStack(i);
                float dmg = stack.getItem() instanceof net.minecraft.item.SwordItem ? 7
                          : stack.getItem() instanceof net.minecraft.item.AxeItem   ? 9 : 1;
                if (dmg > bestDmg) { bestDmg = dmg; best = i; }
            }
            if (best >= 0) mc.player.getInventory().selectedSlot = best;
        }

        // Rotate
        if (rotate.getValue() != RotMode.NONE) {
            float[] angles = RotationUtil.getRotations(target);
            if (rotate.getValue() == RotMode.SILENT) {
                RotationUtil.setSilentRotation(angles[0], angles[1]);
            } else {
                mc.player.setYaw(angles[0]);
                mc.player.setPitch(angles[1]);
            }
        }

        // Raytrace / through-walls check
        boolean canHit = thruWalls.getValue() ||
            !raytrace.getValue() || mc.player.canSee(target);
        if (!canHit) return;

        // Sprint reset
        if (sprintReset.getValue()) mc.player.setSprinting(false);

        mc.interactionManager.attackEntity(mc.player, target);
        switch (swing.getValue()) {
            case MAIN -> mc.player.swingHand(Hand.MAIN_HAND);
            case OFF  -> mc.player.swingHand(Hand.OFF_HAND);
            case NONE -> {}
        }

        if (sprintReset.getValue()) mc.player.setSprinting(true);
        attackTimer.reset();
    }

    private LivingEntity findTarget() {
        Comparator<LivingEntity> cmp = switch (sort.getValue()) {
            case HEALTH  -> Comparator.comparingDouble(LivingEntity::getHealth);
            case ANGLE   -> Comparator.comparingDouble(e -> {
                float[] r = RotationUtil.getRotations(e);
                return Math.abs(r[0] - mc.player.getYaw()) + Math.abs(r[1] - mc.player.getPitch());
            });
            default -> Comparator.comparingDouble(e -> e.squaredDistanceTo(mc.player));
        };

        return EntityUtil.getSortedTargets(range.getValue(), e -> {
            if (!EntityUtil.isValidTarget(e)) return false;
            if (e instanceof PlayerEntity  && !players.getValue()) return false;
            if (e instanceof MobEntity     && !mobs.getValue())    return false;
            if (!(e instanceof PlayerEntity) && !(e instanceof MobEntity)) return false;
            // FOV check
            if (fov.getValue() < 360) {
                float[] r = RotationUtil.getRotations(e);
                float diff = Math.abs(net.minecraft.util.math.MathHelper.wrapDegrees(
                    r[0] - mc.player.getYaw()));
                if (diff > fov.getValue() / 2f) return false;
            }
            return true;
        }, cmp).stream().findFirst().orElse(null);
    }

    @Override
    protected void onDisable() {
        target = null;
        RotationUtil.clearSilentRotation();
    }

    public LivingEntity getTarget() { return target; }
}

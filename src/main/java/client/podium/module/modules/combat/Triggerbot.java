package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.math.Timer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

public class Triggerbot extends Module {

    private final NumberSetting minDelay = new NumberSetting("Min Delay (ms)", 30,  0, 500, 5);
    private final NumberSetting maxDelay = new NumberSetting("Max Delay (ms)", 100, 0, 500, 5);
    private final NumberSetting cps      = new NumberSetting("CPS Limit", 14, 1, 20, 1);
    private final BooleanSetting players  = new BooleanSetting("Players",  true);
    private final BooleanSetting mobs     = new BooleanSetting("Mobs",     false);
    private final BooleanSetting heldKey  = new BooleanSetting("Held Key", false);
    private final BooleanSetting onlyFullCD = new BooleanSetting("Full Cooldown", false);

    private final Timer attackTimer = new Timer();
    private final Timer delayTimer  = new Timer();
    private boolean waiting = false;
    private long pendingDelay = 0;
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public Triggerbot() {
        super("Triggerbot", "Attacks entities when crosshair is on them", Category.COMBAT);
        addSettings(minDelay, maxDelay, cps, players, mobs, heldKey, onlyFullCD);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (heldKey.getValue() && !mc.options.attackKey.isPressed()) { waiting = false; return; }

        HitResult hit = mc.crosshairTarget;
        if (hit == null || hit.getType() != HitResult.Type.ENTITY) { waiting = false; return; }

        EntityHitResult ehr = (EntityHitResult) hit;
        if (!(ehr.getEntity() instanceof LivingEntity target)) { waiting = false; return; }
        if (target instanceof PlayerEntity && !players.getValue()) { waiting = false; return; }
        if (target instanceof MobEntity   && !mobs.getValue())    { waiting = false; return; }
        if (!(target instanceof PlayerEntity) && !(target instanceof MobEntity)) { waiting = false; return; }
        if (!target.isAlive()) { waiting = false; return; }

        if (onlyFullCD.getValue() && mc.player.getAttackCooldownProgress(0f) < 1f) return;

        if (!waiting) {
            pendingDelay = (long)(minDelay.getValue() +
                Math.random() * (maxDelay.getValue() - minDelay.getValue()));
            delayTimer.reset();
            waiting = true;
        }
        if (!delayTimer.hasPassed(pendingDelay)) return;

        long msPerAttack = (long)(1000.0 / cps.getValue());
        if (!attackTimer.hasPassed(msPerAttack)) return;

        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
        attackTimer.reset();
        waiting = false;
    }
}

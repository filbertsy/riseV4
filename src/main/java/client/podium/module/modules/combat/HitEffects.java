package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.AttackEntityEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleTypes;

public class HitEffects extends Module {

    public enum EffectType { CRIT, SWEEP, MAGIC, DAMAGE }

    private final ModeSetting<EffectType> type  = new ModeSetting<>("Type", EffectType.CRIT, EffectType.values());
    private final NumberSetting           count = new NumberSetting("Count", 5, 1, 20, 1);

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public HitEffects() {
        super("Hit Effects", "Shows particle effects when hitting entities", Category.COMBAT);
        addSettings(type, count);
    }

    @EventHandler
    public void onAttack(AttackEntityEvent event) {
        Entity target = event.getTarget();
        if (mc.world == null) return;
        for (int i = 0; i < count.getIntValue(); i++) {
            double spread = 0.3;
            double ox = (Math.random() - 0.5) * spread;
            double oy = (Math.random() - 0.5) * spread + 1.0;
            double oz = (Math.random() - 0.5) * spread;
            switch (type.getValue()) {
                case CRIT   -> mc.world.addParticle(ParticleTypes.CRIT,  target.getX()+ox, target.getY()+oy, target.getZ()+oz, 0,0,0);
                case SWEEP  -> mc.world.addParticle(ParticleTypes.SWEEP_ATTACK, target.getX()+ox, target.getY()+oy, target.getZ()+oz, 0,0,0);
                case MAGIC  -> mc.world.addParticle(ParticleTypes.ENCHANTED_HIT, target.getX()+ox, target.getY()+oy, target.getZ()+oz, 0,0,0);
                case DAMAGE -> mc.world.addParticle(ParticleTypes.DAMAGE_INDICATOR, target.getX()+ox, target.getY()+oy, target.getZ()+oz, 0,0,0);
            }
        }
    }
}

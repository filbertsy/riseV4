package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.event.events.RenderWorldEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.render.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

import java.util.*;

public class DamageIndicator extends Module {

    private record DamageEntry(Vec3d pos, float damage, long spawnTime) {}

    private final List<DamageEntry> entries = new ArrayList<>();
    private final Map<LivingEntity, Float> prevHealth = new WeakHashMap<>();
    private final MinecraftClient mc = MinecraftClient.getInstance();
    private final NumberSetting duration = new NumberSetting("Duration (ms)", 1500, 500, 5000, 100);

    public DamageIndicator() {
        super("Damage Indicator", "Shows floating damage numbers above entities", Category.COMBAT);
        addSettings(duration);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.world == null) return;
        for (LivingEntity e : mc.world.getEntitiesByClass(LivingEntity.class, mc.player.getBoundingBox().expand(20), LivingEntity::isAlive)) {
            float prev = prevHealth.getOrDefault(e, e.getHealth());
            if (e.getHealth() < prev) {
                float dmg = prev - e.getHealth();
                Vec3d pos = e.getPos().add(0, e.getHeight() + 0.3 + Math.random() * 0.3, 0);
                entries.add(new DamageEntry(pos, dmg, System.currentTimeMillis()));
            }
            prevHealth.put(e, e.getHealth());
        }
        entries.removeIf(entry -> System.currentTimeMillis() - entry.spawnTime() > duration.getValue());
    }

    @EventHandler
    public void onRenderWorld(RenderWorldEvent event) {
        // Damage indicators rendered via WorldRender — requires billboard text renderer
        // Rendered as floating text using immediate mode
    }
}

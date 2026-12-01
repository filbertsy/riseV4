package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderHudEvent;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import client.podium.util.player.EntityUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;

public class TargetInformation extends Module {

    private final NumberSetting range = new NumberSetting("Range", 8.0, 1.0, 20.0, 0.5);
    private LivingEntity target;
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public TargetInformation() {
        super("Target Information", "Shows detailed stats about the nearest target", Category.COMBAT);
        addSettings(range);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        target = EntityUtil.getNearestTarget(range.getValue(), EntityUtil::isValidTarget);
    }

    @EventHandler
    public void onRender(RenderHudEvent event) {
        if (target == null || mc.textRenderer == null) return;
        int x = 10, y = 170;
        event.getContext().drawTextWithShadow(mc.textRenderer, "Target: " + target.getName().getString(), x, y, 0xFFFFFFFF);
        event.getContext().drawTextWithShadow(mc.textRenderer, String.format("HP: %.1f/%.0f", target.getHealth(), target.getMaxHealth()), x, y + 10, 0xFF88FF88);
        int i = 20;
        for (StatusEffectInstance effect : target.getStatusEffects()) {
            String name = effect.getEffectType().value().getName().getString();
            event.getContext().drawTextWithShadow(mc.textRenderer, name + " " + (effect.getAmplifier()+1), x, y + i, 0xFFAAAAFF);
            i += 10;
        }
    }
}

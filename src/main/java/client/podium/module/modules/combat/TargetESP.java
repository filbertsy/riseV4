package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderWorldEvent;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.player.EntityUtil;
import client.podium.util.render.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

public class TargetESP extends Module {

    private final NumberSetting range = new NumberSetting("Range", 8.0, 1.0, 20.0, 0.5);
    private final BooleanSetting players = new BooleanSetting("Players", true);
    private final BooleanSetting mobs    = new BooleanSetting("Mobs",    false);
    private final ColorSetting   color   = new ColorSetting("Color", new java.awt.Color(0xFF4466FF));

    private LivingEntity target;
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public TargetESP() {
        super("Target ESP", "Highlights your current combat target", Category.COMBAT);
        addSettings(range, players, mobs, color);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) { target = null; return; }
        target = EntityUtil.getNearestTarget(range.getValue(), e -> {
            if (e instanceof PlayerEntity && !players.getValue()) return false;
            if (!(e instanceof PlayerEntity) && !mobs.getValue()) return false;
            return EntityUtil.isValidTarget(e);
        });
    }

    @EventHandler
    public void onRenderWorld(RenderWorldEvent event) {
        if (target == null) return;
        float[] rgba = RenderUtil.argbToRGBA(color.getARGB());
        RenderUtil.drawBox(event.getMatrixStack(), target.getBoundingBox().expand(0.05),
            rgba[0], rgba[1], rgba[2], rgba[3]);
    }
}

package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderHudEvent;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.player.EntityUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

public class TargetHUD extends Module {

    private final NumberSetting range   = new NumberSetting("Range",   8.0, 1.0, 20.0, 0.5);
    private final BooleanSetting players = new BooleanSetting("Players", true);
    private final BooleanSetting mobs    = new BooleanSetting("Mobs",    false);
    private final NumberSetting  x      = new NumberSetting("X", 10, 0, 1920, 1);
    private final NumberSetting  y      = new NumberSetting("Y", 10, 0, 1080, 1);

    private LivingEntity target;
    private float healthAnim = 1f;
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public TargetHUD() {
        super("Target HUD", "Displays detailed info about the nearest enemy", Category.COMBAT);
        addSettings(range, players, mobs, x, y);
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
    public void onRender(RenderHudEvent event) {
        if (target == null || mc.textRenderer == null) return;
        DrawContext ctx = event.getContext();
        int px = x.getIntValue(), py = y.getIntValue();
        int w = 170, h = 46;

        // Background
        ctx.fill(px, py, px + w, py + h, 0xDD0A0A18);
        // Top accent
        ctx.fill(px, py, px + w, py + 2, 0xFFDD5555);
        // Bottom fill bar bg
        ctx.fill(px, py + h - 5, px + w, py + h, 0x44000000);

        // Health bar
        float maxHp = target.getMaxHealth();
        float curHp = Math.max(0, target.getHealth());
        float pct   = curHp / maxHp;
        healthAnim += (pct - healthAnim) * 0.12f;

        int barW = w - 2;
        int barFill = (int)(barW * healthAnim);
        int barCol = pct > 0.6f ? 0xFF55DD55 : pct > 0.3f ? 0xFFDDCC00 : 0xFFDD3333;
        ctx.fill(px + 1, py + h - 5, px + 1 + barFill, py + h, barCol);

        // Name
        ctx.drawTextWithShadow(mc.textRenderer, target.getName().getString(),
                               px + 6, py + 5, 0xFFFFFFFF);
        // HP
        String hp = String.format("%.1f / %.0f HP", curHp, maxHp);
        ctx.drawTextWithShadow(mc.textRenderer, hp,
                               px + 6, py + 16, 0xFFCCCCCC);
        // Distance
        String dist = String.format("%.1f m", mc.player.distanceTo(target));
        ctx.drawTextWithShadow(mc.textRenderer, dist,
                               px + w - mc.textRenderer.getWidth(dist) - 6, py + 5, 0xFF888888);
        // Armor
        String armor = "Armor: " + target.getArmor();
        ctx.drawTextWithShadow(mc.textRenderer, armor,
                               px + 6, py + 27, 0xFF8888FF);
    }
}

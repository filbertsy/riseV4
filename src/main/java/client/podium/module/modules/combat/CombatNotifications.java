package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.AttackEntityEvent;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.BooleanSetting;
import client.podium.util.player.PlayerUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;

public class CombatNotifications extends Module {

    private final BooleanSetting onKill  = new BooleanSetting("On Kill",  true);
    private final BooleanSetting onAttack = new BooleanSetting("On Hit",  false);

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public CombatNotifications() {
        super("Combat Notifications", "Chat alerts for combat events", Category.COMBAT);
        addSettings(onKill, onAttack);
    }

    @EventHandler
    public void onAttackEntity(AttackEntityEvent event) {
        Entity e = event.getTarget();
        if (onAttack.getValue()) {
            PlayerUtil.sendMessage("§c[Podium] §fHit: §a" + e.getName().getString());
        }
    }
}

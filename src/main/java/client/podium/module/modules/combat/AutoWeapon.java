package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.AttackEntityEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.*;

public class AutoWeapon extends Module {

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public AutoWeapon() {
        super("Auto Weapon", "Switches to best weapon before attacking", Category.COMBAT);
    }

    @EventHandler
    public void onAttack(AttackEntityEvent event) {
        if (mc.player == null) return;
        int bestSlot = -1;
        float bestDmg = -1f;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            float dmg = getWeaponDamage(stack);
            if (dmg > bestDmg) { bestDmg = dmg; bestSlot = i; }
        }
        if (bestSlot >= 0) mc.player.getInventory().selectedSlot = bestSlot;
    }

    private float getWeaponDamage(ItemStack stack) {
        return stack.getItem() instanceof SwordItem  ? 7f :
               stack.getItem() instanceof AxeItem    ? 9f :
               stack.getItem() instanceof TridentItem? 9f : 1f;
    }
}

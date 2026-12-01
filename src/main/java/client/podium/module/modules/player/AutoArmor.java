package client.podium.module.modules.player;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.math.Timer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;

public class AutoArmor extends Module {

    private final NumberSetting delay = new NumberSetting("Delay (ms)", 150, 20, 1000, 10);
    private final Timer timer = new Timer();
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public AutoArmor() {
        super("Auto Armor", "Automatically equips the best armor from your inventory", Category.PLAYER);
        addSettings(delay);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (!timer.hasPassed(delay.getLongValue())) return;
        if (mc.player == null || mc.currentScreen != null) return;

        for (int armorSlot = 0; armorSlot < 4; armorSlot++) {
            ItemStack current = mc.player.getInventory().getArmorStack(armorSlot);
            int bestInv = -1;
            int bestProt = current.isEmpty() ? -1 : getProtection(current);

            for (int i = 9; i < 36; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                if (stack.isEmpty()) continue;
                EquippableComponent equip = stack.get(DataComponentTypes.EQUIPPABLE);
                if (equip == null) continue;
                if (equip.slot() != getEquipmentSlot(armorSlot)) continue;
                int prot = getProtection(stack);
                if (prot > bestProt) { bestProt = prot; bestInv = i; }
            }

            if (bestInv >= 0) {
                mc.interactionManager.clickSlot(
                    mc.player.playerScreenHandler.syncId, bestInv, 0,
                    SlotActionType.QUICK_MOVE, mc.player);
                timer.reset();
                return;
            }
        }
        timer.reset();
    }

    private EquipmentSlot getEquipmentSlot(int armorIdx) {
        return switch (armorIdx) {
            case 0 -> EquipmentSlot.FEET;
            case 1 -> EquipmentSlot.LEGS;
            case 2 -> EquipmentSlot.CHEST;
            case 3 -> EquipmentSlot.HEAD;
            default -> EquipmentSlot.FEET;
        };
    }

    private int getProtection(ItemStack stack) {
        var attr = stack.get(DataComponentTypes.ATTRIBUTE_MODIFIERS);
        if (attr == null) return 0;
        // Sum all armor modifiers as a simple heuristic
        return (int) attr.modifiers().stream()
            .filter(e -> e.attribute().getIdAsString().contains("armor"))
            .mapToDouble(e -> e.modifier().value())
            .sum();
    }
}

package client.podium.util.player;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.*;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.screen.slot.SlotActionType;

public class InventoryUtil {

    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public static int findInHotbar(Class<? extends Item> itemClass) {
        if (mc.player == null) return -1;
        for (int i = 0; i < 9; i++) {
            if (itemClass.isInstance(mc.player.getInventory().getStack(i).getItem())) return i;
        }
        return -1;
    }

    public static int findFood() {
        if (mc.player == null) return -1;
        // Check hotbar first
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).get(DataComponentTypes.FOOD) != null) return i;
        }
        // Then main inventory
        for (int i = 9; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).get(DataComponentTypes.FOOD) != null) return i;
        }
        return -1;
    }

    public static void swapToSlot(int slot) {
        if (mc.player == null) return;
        mc.player.getInventory().selectedSlot = slot;
    }

    public static void clickSlot(int syncId, int slot, int button, SlotActionType action) {
        if (mc.player == null || mc.interactionManager == null) return;
        mc.interactionManager.clickSlot(syncId, slot, button, action, mc.player);
    }

    public static int getBestArmorSlot(int armorSlot) {
        // Returns inventory index of best armor piece for slot (0=boots, 1=legs, 2=chest, 3=head)
        if (mc.player == null) return -1;
        int bestSlot = -1;
        int bestProtection = -1;
        for (int i = 9; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() instanceof ArmorItem armor) {
                if (stack.get(DataComponentTypes.EQUIPPABLE) != null
                        && stack.get(DataComponentTypes.EQUIPPABLE).slot().getEntitySlotId() == armorSlot) {
                    int prot = stack.getMaxDamage() - stack.getDamage();
                    if (prot > bestProtection) {
                        bestProtection = prot;
                        bestSlot = i;
                    }
                }
            }
        }
        return bestSlot;
    }

    public static boolean isFull() {
        if (mc.player == null) return false;
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isEmpty()) return false;
        }
        return true;
    }
}

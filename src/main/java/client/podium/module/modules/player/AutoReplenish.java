package client.podium.module.modules.player;
import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;
public class AutoReplenish extends Module {
    private final NumberSetting threshold = new NumberSetting("Threshold", 8, 1, 32, 1);
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public AutoReplenish() { super("Auto Replenish", "Refills hotbar items from main inventory when low", Category.PLAYER); addSettings(threshold); }
    @EventHandler public void onTick(TickEvent event) {
        if (mc.player == null) return;
        for (int i = 0; i < 9; i++) {
            ItemStack hotbarStack = mc.player.getInventory().getStack(i);
            if (hotbarStack.isEmpty() || hotbarStack.getCount() > threshold.getIntValue()) continue;
            // Find matching item in inventory
            for (int j = 9; j < 36; j++) {
                ItemStack inv = mc.player.getInventory().getStack(j);
                if (inv.getItem() == hotbarStack.getItem()) {
                    // Swap to refill — simple approach: drop current on that slot
                    mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, j, i, SlotActionType.SWAP, mc.player);
                    return;
                }
            }
        }
    }
}

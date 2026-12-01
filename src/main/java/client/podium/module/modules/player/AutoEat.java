package client.podium.module.modules.player;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;

public class AutoEat extends Module {

    private final NumberSetting threshold  = new NumberSetting("Hunger Threshold", 16, 1, 20, 1);
    private final NumberSetting hpThreshold = new NumberSetting("HP Threshold",    6,  0, 20, 1);
    private final BooleanSetting bestFirst  = new BooleanSetting("Best Food First", true);

    private int savedSlot = -1;
    private boolean eating = false;
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public AutoEat() {
        super("Auto Eat", "Automatically eats food when hunger or HP drops low", Category.PLAYER);
        addSettings(threshold, hpThreshold, bestFirst);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null) return;
        int hunger = mc.player.getHungerManager().getFoodLevel();
        float hp   = mc.player.getHealth();

        boolean shouldEat = hunger < threshold.getIntValue() || hp < hpThreshold.getFloatValue();

        if (!shouldEat) {
            if (eating) stopEating();
            return;
        }

        if (!eating) {
            int slot = findBestFood();
            if (slot < 0) return;
            savedSlot = mc.player.getInventory().selectedSlot;
            mc.player.getInventory().selectedSlot = slot;
            eating = true;
        }

        mc.options.useKey.setPressed(true);
        if (hunger >= 20) stopEating();
    }

    private void stopEating() {
        eating = false;
        if (mc.player == null) return;
        mc.options.useKey.setPressed(false);
        if (savedSlot >= 0) mc.player.getInventory().selectedSlot = savedSlot;
        savedSlot = -1;
    }

    private int findBestFood() {
        if (mc.player == null) return -1;
        int bestSlot = -1;
        int bestNutrition = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            var food = stack.get(DataComponentTypes.FOOD);
            if (food == null) continue;
            int nutrition = food.nutrition();
            if (!bestFirst.getValue()) return i;
            if (nutrition > bestNutrition) { bestNutrition = nutrition; bestSlot = i; }
        }
        return bestSlot;
    }

    @Override
    protected void onDisable() { stopEating(); }
}

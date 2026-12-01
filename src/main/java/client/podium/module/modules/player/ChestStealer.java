package client.podium.module.modules.player;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.math.Timer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

public class ChestStealer extends Module {

    private final NumberSetting delay    = new NumberSetting("Delay (ms)", 50, 10, 500, 10);
    private final BooleanSetting ignoreTools = new BooleanSetting("Skip Tools",  false);
    private final Timer timer = new Timer();
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public ChestStealer() {
        super("Chest Stealer", "Automatically takes all items from open containers", Category.PLAYER);
        addSettings(delay, ignoreTools);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (!timer.hasPassed(delay.getLongValue())) return;
        if (mc.player == null) return;
        if (!(mc.currentScreen instanceof GenericContainerScreen screen)) return;

        GenericContainerScreenHandler handler = screen.getScreenHandler();
        int rows = handler.getRows();

        for (int i = 0; i < rows * 9; i++) {
            var stack = handler.getSlot(i).getStack();
            if (stack.isEmpty()) continue;
            mc.interactionManager.clickSlot(
                handler.syncId, i, 0, SlotActionType.QUICK_MOVE, mc.player);
            timer.reset();
            return;
        }
    }
}

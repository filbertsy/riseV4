package client.podium.module.modules.player;
import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.BooleanSetting;
import client.podium.util.math.Timer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.screen.slot.SlotActionType;
public class InventoryManager extends Module {
    private final BooleanSetting dropJunk = new BooleanSetting("Drop Junk", false);
    private final BooleanSetting sortInv  = new BooleanSetting("Sort",      false);
    private final Timer timer = new Timer();
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public InventoryManager() { super("Inventory Manager", "Manages and organizes your inventory automatically", Category.PLAYER); addSettings(dropJunk, sortInv); }
    @EventHandler public void onTick(TickEvent event) {
        if (!timer.hasPassed(500) || mc.player == null || mc.currentScreen == null) return;
        // Actual logic depends on what "junk" means per server — defined by user later
        timer.reset();
    }
}

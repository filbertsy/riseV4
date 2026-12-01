package client.podium.module.modules.player;
import client.podium.event.EventHandler;
import client.podium.event.events.RenderHudEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import client.podium.util.render.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
public class InventoryHUD extends Module {
    private final NumberSetting x = new NumberSetting("X", 10, 0, 1920, 1);
    private final NumberSetting y = new NumberSetting("Y", 350, 0, 1080, 1);
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public InventoryHUD() { super("Inventory HUD", "Displays main inventory on the HUD", Category.PLAYER); addSettings(x, y); }
    @EventHandler public void onRender(RenderHudEvent event) {
        if (mc.player == null) return;
        int px = x.getIntValue(), py = y.getIntValue();
        RenderUtil.fillRoundedRect(event.getContext(), px, py, 162, 54, 4, 0xCC111122);
        for (int i = 9; i < 45; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            int row = (i - 9) / 9, col = (i - 9) % 9;
            int sx = px + 2 + col * 18, sy = py + 2 + row * 18;
            event.getContext().drawItem(stack, sx, sy);
        }
    }
}

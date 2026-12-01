package client.podium.module.modules.player;
import client.podium.event.EventHandler;
import client.podium.event.events.RenderHudEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
public class HeldItemHUD extends Module {
    private final NumberSetting x = new NumberSetting("X", 10, 0, 1920, 1);
    private final NumberSetting y = new NumberSetting("Y", 180, 0, 1080, 1);
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public HeldItemHUD() { super("Held Item HUD", "Displays the name of the currently held item", Category.PLAYER); addSettings(x, y); }
    @EventHandler public void onRender(RenderHudEvent event) {
        if (mc.player == null) return;
        ItemStack stack = mc.player.getMainHandStack();
        if (stack.isEmpty()) return;
        event.getContext().drawTextWithShadow(mc.textRenderer, stack.getName().getString(), x.getIntValue(), y.getIntValue(), 0xFFFFFFFF);
    }
}

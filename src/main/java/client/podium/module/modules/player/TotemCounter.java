package client.podium.module.modules.player;
import client.podium.event.EventHandler;
import client.podium.event.events.RenderHudEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
public class TotemCounter extends Module {
    private final NumberSetting x = new NumberSetting("X", 10, 0, 1920, 1);
    private final NumberSetting y = new NumberSetting("Y", 190, 0, 1080, 1);
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public TotemCounter() { super("Totem Counter", "Counts totems of undying in your inventory", Category.PLAYER); addSettings(x, y); }
    @EventHandler public void onRender(RenderHudEvent event) {
        if (mc.player == null) return;
        int count = 0;
        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            if (mc.player.getInventory().getStack(i).getItem() == Items.TOTEM_OF_UNDYING) count++;
        }
        event.getContext().drawTextWithShadow(mc.textRenderer, "Totems: " + count, x.getIntValue(), y.getIntValue(), 0xFFFF55FF);
    }
}

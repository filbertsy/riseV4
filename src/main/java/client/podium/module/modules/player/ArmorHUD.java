package client.podium.module.modules.player;
import client.podium.event.EventHandler;
import client.podium.event.events.RenderHudEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.render.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
public class ArmorHUD extends Module {
    public enum Layout { HORIZONTAL, VERTICAL }
    private final ModeSetting<Layout> layout = new ModeSetting<>("Layout", Layout.HORIZONTAL, Layout.values());
    private final NumberSetting x = new NumberSetting("X", 10, 0, 1920, 1);
    private final NumberSetting y = new NumberSetting("Y", 50, 0, 1080, 1);
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public ArmorHUD() { super("Armor HUD", "Shows armor durability with icons and color indicators", Category.PLAYER); addSettings(layout, x, y); }
    @EventHandler public void onRender(RenderHudEvent event) {
        if (mc.player == null) return;
        for (int i = 0; i < 4; i++) {
            ItemStack stack = mc.player.getInventory().getArmorStack(i);
            int px = x.getIntValue(), py = y.getIntValue();
            if (layout.getValue() == Layout.HORIZONTAL) px += (3 - i) * 20;
            else py += (3 - i) * 20;
            event.getContext().drawItem(stack, px, py);
            if (!stack.isEmpty() && stack.isDamaged()) {
                int dur = stack.getMaxDamage() - stack.getDamage();
                float pct = (float) dur / stack.getMaxDamage();
                int col = pct > 0.5f ? 0xFF55DD55 : pct > 0.25f ? 0xFFDDBB00 : 0xFFDD3333;
                event.getContext().drawTextWithShadow(mc.textRenderer, dur + "", px, py + 12, col);
            }
        }
    }
}

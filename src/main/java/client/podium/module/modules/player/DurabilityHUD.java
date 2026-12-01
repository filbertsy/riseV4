package client.podium.module.modules.player;
import client.podium.event.EventHandler;
import client.podium.event.events.RenderHudEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
public class DurabilityHUD extends Module {
    private final NumberSetting x = new NumberSetting("X", 10, 0, 1920, 1);
    private final NumberSetting y = new NumberSetting("Y", 160, 0, 1080, 1);
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public DurabilityHUD() { super("Durability HUD", "Shows current item durability on the HUD", Category.PLAYER); addSettings(x, y); }
    @EventHandler public void onRender(RenderHudEvent event) {
        if (mc.player == null) return;
        ItemStack stack = mc.player.getMainHandStack();
        if (stack.isEmpty() || !stack.isDamaged()) return;
        int dur = stack.getMaxDamage() - stack.getDamage();
        float pct = (float) dur / stack.getMaxDamage();
        int col = pct > 0.5f ? 0xFF55DD55 : pct > 0.25f ? 0xFFDDBB00 : 0xFFDD3333;
        event.getContext().drawTextWithShadow(mc.textRenderer, "Dur: " + dur + "/" + stack.getMaxDamage(), x.getIntValue(), y.getIntValue(), col);
    }
}

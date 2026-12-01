package client.podium.module.modules.player;
import client.podium.event.EventHandler;
import client.podium.event.events.RenderHudEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
public class PlayerStatistics extends Module {
    private final NumberSetting x = new NumberSetting("X", 10, 0, 1920, 1);
    private final NumberSetting y = new NumberSetting("Y", 200, 0, 1080, 1);
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public PlayerStatistics() { super("Player Statistics", "Displays player health, food and XP stats", Category.PLAYER); addSettings(x, y); }
    @EventHandler public void onRender(RenderHudEvent event) {
        if (mc.player == null) return;
        int px = x.getIntValue(), py = y.getIntValue();
        event.getContext().drawTextWithShadow(mc.textRenderer, String.format("HP: %.1f/%.0f", mc.player.getHealth(), mc.player.getMaxHealth()), px, py, 0xFFFF5555);
        event.getContext().drawTextWithShadow(mc.textRenderer, "Food: " + mc.player.getHungerManager().getFoodLevel(), px, py+10, 0xFFFFAA00);
        event.getContext().drawTextWithShadow(mc.textRenderer, "XP: " + mc.player.totalExperience, px, py+20, 0xFF55FF55);
        event.getContext().drawTextWithShadow(mc.textRenderer, "Air: " + mc.player.getAir(), px, py+30, 0xFF5599FF);
    }
}

package client.podium.module.modules.player;
import client.podium.event.EventHandler;
import client.podium.event.events.RenderHudEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
public class PotionHUD extends Module {
    private final NumberSetting x = new NumberSetting("X", 10, 0, 1920, 1);
    private final NumberSetting y = new NumberSetting("Y", 130, 0, 1080, 1);
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public PotionHUD() { super("Potion HUD", "Displays active potion effects and durations", Category.PLAYER); addSettings(x, y); }
    @EventHandler public void onRender(RenderHudEvent event) {
        if (mc.player == null) return;
        int py = y.getIntValue();
        for (StatusEffectInstance effect : mc.player.getStatusEffects()) {
            String name = effect.getEffectType().value().getName().getString();
            int dur = effect.getDuration();
            String time = dur > 20 ? (dur / 20) + "s" : "< 1s";
            event.getContext().drawTextWithShadow(mc.textRenderer, name + " " + (effect.getAmplifier()+1) + " " + time, x.getIntValue(), py, 0xFFFFFFFF);
            py += 10;
        }
    }
}

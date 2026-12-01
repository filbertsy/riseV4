package client.podium.module.modules.world;
import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
public class Breaker extends Module {
    private final NumberSetting speed = new NumberSetting("Speed", 1.0, 0.5, 5.0, 0.1);
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public Breaker() { super("Breaker", "Increases block break speed multiplier", Category.WORLD); addSettings(speed); }
    @EventHandler public void onTick(TickEvent event) {
        if (mc.player == null || mc.crosshairTarget == null) return;
        if (mc.crosshairTarget.getType() != HitResult.Type.BLOCK) return;
        if (mc.options.attackKey.isPressed()) {
            BlockHitResult hit = (BlockHitResult) mc.crosshairTarget;
            // Apply break speed via repeated destroy-block packets
            for (int i = 0; i < speed.getIntValue(); i++) {
                mc.interactionManager.updateBlockBreakingProgress(hit.getBlockPos(), hit.getSide());
            }
        }
    }
}

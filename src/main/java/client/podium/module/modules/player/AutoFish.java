package client.podium.module.modules.player;
import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.util.math.Timer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.FishingRodItem;
public class AutoFish extends Module {
    private final Timer timer = new Timer();
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public AutoFish() { super("Auto Fish", "Automatically casts and retrieves the fishing rod", Category.PLAYER); }
    @EventHandler public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (!(mc.player.getMainHandStack().getItem() instanceof FishingRodItem)) return;
        FishingBobberEntity bobber = mc.player.fishHook;
        if (bobber == null) {
            if (timer.hasPassed(500)) { mc.interactionManager.interactItem(mc.player, net.minecraft.util.Hand.MAIN_HAND); timer.reset(); }
            return;
        }
        // Check if bobber dipped (velocity.y suddenly increases)
        if (bobber.getVelocity().y > 0.1 && timer.hasPassed(300)) {
            mc.interactionManager.interactItem(mc.player, net.minecraft.util.Hand.MAIN_HAND); // reel in
            timer.reset();
        }
    }
}

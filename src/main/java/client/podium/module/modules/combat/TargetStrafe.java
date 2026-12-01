package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.player.EntityUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public class TargetStrafe extends Module {

    private final NumberSetting range   = new NumberSetting("Range",   3.5, 1.0, 6.0, 0.1);
    private final NumberSetting speed   = new NumberSetting("Speed",   0.3, 0.1, 1.0, 0.05);
    private final BooleanSetting circle = new BooleanSetting("Circle", true);

    private int direction = 1;
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public TargetStrafe() {
        super("Target Strafe", "Automatically strafes around the target", Category.COMBAT);
        addSettings(range, speed, circle);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) return;
        LivingEntity target = EntityUtil.getNearestTarget(range.getValue(), EntityUtil::isValidTarget);
        if (target == null) return;

        Vec3d toTarget = target.getPos().subtract(mc.player.getPos()).normalize();
        // Strafe perpendicular to target direction
        double strafeX = -toTarget.z * direction * speed.getValue();
        double strafeZ =  toTarget.x * direction * speed.getValue();

        mc.player.setVelocity(mc.player.getVelocity().add(strafeX, 0, strafeZ));
    }
}

package client.podium.module.modules.movement;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.BooleanSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

public class NoSlow extends Module {
    private final BooleanSetting cobwebs = new BooleanSetting("Cobwebs", true);
    private final BooleanSetting soulsand = new BooleanSetting("Soul Sand", true);
    private final BooleanSetting eating = new BooleanSetting("Eating", true);
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public NoSlow() {
        super("No Slow", "Reduces local movement penalties from selected blocks and item use", Category.MOVEMENT);
        addSettings(cobwebs, soulsand, eating);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null || mc.currentScreen != null) return;

        BlockPos feet = mc.player.getBlockPos();
        boolean inCobweb = cobwebs.getValue() && mc.world.getBlockState(feet).isOf(net.minecraft.block.Blocks.COBWEB);
        boolean onSoulSand = soulsand.getValue()
            && mc.world.getBlockState(feet.down()).isOf(net.minecraft.block.Blocks.SOUL_SAND);

        if (inCobweb || onSoulSand) {
            float forward = mc.player.input.movementForward;
            float sideways = mc.player.input.movementSideways;
            if (forward != 0 || sideways != 0) {
                double yaw = Math.toRadians(mc.player.getYaw());
                double x = -Math.sin(yaw) * forward + Math.cos(yaw) * sideways;
                double z = Math.cos(yaw) * forward + Math.sin(yaw) * sideways;
                double length = Math.sqrt(x * x + z * z);
                if (length > 0) {
                    double baseSpeed = mc.player.getAbilities().getWalkSpeed();
                    var velocity = mc.player.getVelocity();
                    mc.player.setVelocity(x / length * baseSpeed, velocity.y, z / length * baseSpeed);
                }
            }
        }

        // Item-use slowdown is applied inside vanilla player movement. Do not cancel item use
        // or repeatedly mutate input here; that causes eating/drinking to stop or movement to spike.
    }
}

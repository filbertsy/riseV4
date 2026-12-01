package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.AttackEntityEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class Criticals extends Module {

    public enum Mode { PACKET, JUMP, MINI_JUMP }

    private final ModeSetting<Mode> mode = new ModeSetting<>("Mode", Mode.PACKET, Mode.values());
    private final BooleanSetting onlyFullCD = new BooleanSetting("Full Cooldown", true);

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public Criticals() {
        super("Criticals", "Forces critical hits on every attack for extra damage", Category.COMBAT);
        addSettings(mode, onlyFullCD);
    }

    @EventHandler
    public void onAttack(AttackEntityEvent event) {
        if (mc.player == null) return;
        if (mc.player.isTouchingWater() || mc.player.isSubmergedInWater()) return;
        if (mc.player.isClimbing()) return;
        if (onlyFullCD.getValue() && mc.player.getAttackCooldownProgress(0f) < 1f) return;

        switch (mode.getValue()) {
            case PACKET -> {
                if (mc.getNetworkHandler() == null) return;
                double px = mc.player.getX(), py = mc.player.getY(), pz = mc.player.getZ();
                mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                    px, py + 0.0625, pz, false, mc.player.horizontalCollision));
                mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                    px, py,          pz, false, mc.player.horizontalCollision));
            }
            case JUMP      -> mc.player.jump();
            case MINI_JUMP -> mc.player.addVelocity(0, 0.1, 0);
        }
    }
}

package client.podium.module.modules.movement;

import client.podium.event.EventHandler;
import client.podium.event.events.PacketSendEvent;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.ModeSetting;
import client.podium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class NoFall extends Module {

    public enum Mode { PACKET, SPOOF, CANCEL }

    private final ModeSetting<Mode>  mode     = new ModeSetting<>("Mode",      Mode.PACKET, Mode.values());
    private final NumberSetting      minFall  = new NumberSetting("Min Fall",  3.0, 1.0, 20.0, 0.5);

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public NoFall() {
        super("No Fall", "Prevents fall damage with multiple bypass methods", Category.MOVEMENT);
        addSettings(mode, minFall);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null) return;
        if (mode.getValue() == Mode.SPOOF && mc.player.fallDistance > minFall.getFloatValue()) {
            mc.player.fallDistance = 0f;
        }
        if (mode.getValue() == Mode.CANCEL) {
            mc.player.fallDistance = 0f;
        }
    }

    @EventHandler
    public void onPacketSend(PacketSendEvent event) {
        if (mode.getValue() != Mode.PACKET) return;
        if (!(event.getPacket() instanceof PlayerMoveC2SPacket pkt)) return;
        if (mc.player == null || mc.player.fallDistance <= minFall.getFloatValue()) return;
        event.setPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
            mc.player.getX(), mc.player.getY(), mc.player.getZ(),
            true, mc.player.horizontalCollision));
    }
}

package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.PacketReceiveEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;

public class Velocity extends Module {

    public enum Mode { CANCEL, MODIFY, LAGG }

    private final ModeSetting<Mode> mode       = new ModeSetting<>("Mode",       Mode.MODIFY,  Mode.values());
    private final NumberSetting     horizontal  = new NumberSetting("Horizontal %", 20, 0, 100, 5);
    private final NumberSetting     vertical    = new NumberSetting("Vertical %",   100, 0, 100, 5);
    private final BooleanSetting    explosions  = new BooleanSetting("Explosions",  true);

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public Velocity() {
        super("Velocity", "Reduces knockback received from attacks and explosions", Category.COMBAT);
        addSettings(mode, horizontal, vertical, explosions);
    }

    @EventHandler
    public void onPacket(PacketReceiveEvent event) {
        if (mc.player == null) return;

        if (event.getPacket() instanceof EntityVelocityUpdateS2CPacket pkt) {
            if (pkt.getEntityId() != mc.player.getId()) return;
            handleVelocity(event);
        }
        if (explosions.getValue() && event.getPacket() instanceof ExplosionS2CPacket) {
            handleVelocity(event);
        }
    }

    private void handleVelocity(PacketReceiveEvent event) {
        switch (mode.getValue()) {
            case CANCEL -> event.cancel();
            case MODIFY -> {
                // Velocity modification happens via the VelocityEvent from EntityMixin
                // The packet is let through, but EntityMixin intercepts setVelocity
            }
            case LAGG   -> { /* packet delayed — handled in Backtrack */ }
        }
    }

    public double getHorizontalFactor() { return horizontal.getValue() / 100.0; }
    public double getVerticalFactor()   { return vertical.getValue()   / 100.0; }
}

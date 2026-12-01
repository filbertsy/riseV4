package client.podium.event.events;

import client.podium.event.Event;
import net.minecraft.network.packet.Packet;

/**
 * Read-only notification for packets received by the client during PLAY.
 * This event is observational and must not cancel or mutate network traffic.
 */
public final class PacketReceiveEvent extends Event {
    private final Packet<?> packet;

    public PacketReceiveEvent(Packet<?> packet) {
        this.packet = packet;
    }

    public Packet<?> getPacket() {
        return packet;
    }
}

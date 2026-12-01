package client.podium.event.events;

import client.podium.event.CancellableEvent;
import net.minecraft.network.packet.Packet;

public class PacketSendEvent extends CancellableEvent {
    private Packet<?> packet;

    public PacketSendEvent(Packet<?> packet) { this.packet = packet; }

    public Packet<?> getPacket()              { return packet; }
    public void setPacket(Packet<?> packet)   { this.packet = packet; }
}

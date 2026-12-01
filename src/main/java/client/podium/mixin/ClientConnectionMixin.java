package client.podium.mixin;

import client.podium.PodiumClient;
import client.podium.event.events.PacketReceiveEvent;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import io.netty.channel.ChannelHandlerContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Observes inbound PLAY packets on the client connection.
 *
 * This hook deliberately posts a read-only event. It does not cancel packets
 * or touch world state from Netty's network thread.
 */
@Mixin(ClientConnection.class)
public abstract class ClientConnectionMixin {
    @Shadow
    private PacketListener packetListener;

    @Inject(method = "channelRead0", at = @At("HEAD"))
    private void podium$observeIncomingPacket(
        ChannelHandlerContext context,
        Packet<?> packet,
        CallbackInfo ci
    ) {
        if (!(packetListener instanceof ClientPlayNetworkHandler)) return;

        PodiumClient client = PodiumClient.get();
        if (client == null || client.getEventBus() == null) return;

        client.getEventBus().post(new PacketReceiveEvent(packet));
    }
}

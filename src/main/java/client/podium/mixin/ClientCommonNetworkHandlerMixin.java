package client.podium.mixin;

import client.podium.PodiumClient;
import client.podium.event.events.PacketSendEvent;
import net.minecraft.client.network.ClientCommonNetworkHandler;
import net.minecraft.network.packet.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientCommonNetworkHandler.class)
public abstract class ClientCommonNetworkHandlerMixin {

    @Inject(method = "sendPacket", at = @At("HEAD"), cancellable = true)
    private void onSendPacket(Packet<?> packet, CallbackInfo ci) {
        PodiumClient client = PodiumClient.get();
        if (client == null || client.getEventBus() == null) {
            return;
        }

        PacketSendEvent event = client.getEventBus().post(new PacketSendEvent(packet));
        if (event.isCancelled()) {
            ci.cancel();
        }
    }
}

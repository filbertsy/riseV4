package client.podium.mixin;

import client.podium.PodiumClient;
import client.podium.event.events.ChatSendEvent;
import client.podium.command.CommandManager;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {

    @Inject(method = "sendChatMessage", at = @At("HEAD"), cancellable = true)
    private void onSendChat(String message, CallbackInfo ci) {
        PodiumClient client = PodiumClient.get();
        if (client == null || client.getCommandManager() == null || client.getEventBus() == null) {
            return;
        }

        if (message.startsWith(".")) {
            CommandManager cm = client.getCommandManager();
            if (cm.handleCommand(message.substring(1))) {
                ci.cancel();
                return;
            }
        }

        ChatSendEvent event = client.getEventBus().post(new ChatSendEvent(message));
        if (event.isCancelled()) {
            ci.cancel();
        }
    }
}

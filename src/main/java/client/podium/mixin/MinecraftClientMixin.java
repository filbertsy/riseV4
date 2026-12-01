package client.podium.mixin;

import client.podium.PodiumClient;
import client.podium.event.events.GameJoinEvent;
import client.podium.event.events.DisconnectEvent;
import client.podium.module.modules.render.EntityOutlines;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {

    @Inject(method = "joinWorld", at = @At("TAIL"))
    private void onJoinWorld(CallbackInfo ci) {
        PodiumClient client = PodiumClient.get();
        if (client != null && client.getEventBus() != null) {
            client.getEventBus().post(new GameJoinEvent());
        }
    }

    @Inject(method = "disconnect()V", at = @At("TAIL"))
    private void onDisconnect(CallbackInfo ci) {
        PodiumClient client = PodiumClient.get();
        if (client != null && client.getEventBus() != null) {
            client.getEventBus().post(new DisconnectEvent());
        }
    }

    @Inject(method = "hasOutline", at = @At("HEAD"), cancellable = true)
    private void podium$enableEntityOutlines(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        PodiumClient client = PodiumClient.get();
        if (client == null || client.getModuleManager() == null) return;

        EntityOutlines outlines = client.getModuleManager().getModule(EntityOutlines.class);
        if (outlines != null && outlines.isEnabled() && outlines.shouldOutline(entity)) {
            cir.setReturnValue(true);
        }
    }
}

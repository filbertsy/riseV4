package client.podium.mixin;

import client.podium.PodiumClient;
import client.podium.event.events.AttackEntityEvent;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class ClientPlayerInteractionManagerMixin {
    @Inject(method = "attackEntity", at = @At("HEAD"), cancellable = true)
    private void podium$onAttackEntity(PlayerEntity player, Entity target, CallbackInfo ci) {
        PodiumClient client = PodiumClient.get();
        if (client == null || client.getEventBus() == null) return;

        AttackEntityEvent event = client.getEventBus().post(new AttackEntityEvent(target));
        if (event.isCancelled()) ci.cancel();
    }
}

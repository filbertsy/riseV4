package client.podium.mixin;

import client.podium.util.player.RotationUtil;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityMixin {
    private float podium$savedYaw;
    private float podium$savedPitch;
    private boolean podium$restoreRotation;

    @Inject(method = "sendMovementPackets", at = @At("HEAD"))
    private void podium$applySilentRotation(CallbackInfo ci) {
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        podium$restoreRotation = RotationUtil.hasSilentRotation();
        if (!podium$restoreRotation) return;

        podium$savedYaw = player.getYaw();
        podium$savedPitch = player.getPitch();
        player.setYaw(RotationUtil.getSilentYaw());
        player.setPitch(RotationUtil.getSilentPitch());
    }

    @Inject(method = "sendMovementPackets", at = @At("TAIL"))
    private void podium$restoreVisibleRotation(CallbackInfo ci) {
        if (!podium$restoreRotation) return;
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        player.setYaw(podium$savedYaw);
        player.setPitch(podium$savedPitch);
        podium$restoreRotation = false;
    }
}

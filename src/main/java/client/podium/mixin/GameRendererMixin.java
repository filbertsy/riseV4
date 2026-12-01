package client.podium.mixin;

import client.podium.PodiumClient;
import client.podium.event.events.FovEvent;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    @ModifyArg(method = "renderWorld", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/render/WorldRenderer;render(Lnet/minecraft/client/util/ObjectAllocator;Lnet/minecraft/client/render/RenderTickCounter;ZLnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/GameRenderer;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V"),
        index = 3)
    private Camera onRenderWorld(Camera camera) {
        // Allow Freecam to inject custom camera
        return camera;
    }

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void onGetFov(Camera camera, float tickDelta, boolean changingFov,
                          CallbackInfoReturnable<Float> cir) {
        PodiumClient client = PodiumClient.get();
        if (client == null || client.getEventBus() == null) {
            return;
        }

        FovEvent event = client.getEventBus().post(new FovEvent(cir.getReturnValue()));
        cir.setReturnValue(event.getFov());
    }
}

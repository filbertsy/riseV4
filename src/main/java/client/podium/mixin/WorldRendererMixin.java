package client.podium.mixin;

import client.podium.PodiumClient;
import client.podium.event.events.RenderWorldEvent;
import net.minecraft.client.render.*;
import net.minecraft.client.util.ObjectAllocator;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public abstract class WorldRendererMixin {

    @Inject(method = "render", at = @At("TAIL"))
    private void onRenderWorld(ObjectAllocator allocator, RenderTickCounter tickCounter,
                               boolean renderBlockOutline, Camera camera,
                               GameRenderer gameRenderer,
                               org.joml.Matrix4f positionMatrix,
                               org.joml.Matrix4f projectionMatrix,
                               CallbackInfo ci) {
        PodiumClient client = PodiumClient.get();
        if (client == null || client.getEventBus() == null) {
            return;
        }

        MatrixStack matrices = new MatrixStack();
        matrices.multiplyPositionMatrix(positionMatrix);
        float delta = tickCounter.getTickDelta(true);
        client.getEventBus().post(new RenderWorldEvent(matrices, delta, camera));
    }
}

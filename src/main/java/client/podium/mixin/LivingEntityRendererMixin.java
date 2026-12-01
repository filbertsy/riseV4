package client.podium.mixin;

import client.podium.PodiumClient;
import client.podium.module.modules.render.Chams;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    @Inject(method = "render", at = @At("HEAD"))
    private void onRenderHead(LivingEntityRenderState state, MatrixStack matrices,
                              VertexConsumerProvider vertexConsumers, int light,
                              CallbackInfo ci) {
        try {
            Chams chams = PodiumClient.get().getModuleManager().getModule(Chams.class);
            if (chams != null && chams.isEnabled()) {
                RenderSystem.disableDepthTest();
            }
        } catch (Exception ignored) {}
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void onRenderReturn(LivingEntityRenderState state, MatrixStack matrices,
                                VertexConsumerProvider vertexConsumers, int light,
                                CallbackInfo ci) {
        try {
            Chams chams = PodiumClient.get().getModuleManager().getModule(Chams.class);
            if (chams != null && chams.isEnabled()) {
                RenderSystem.enableDepthTest();
            }
        } catch (Exception ignored) {}
    }
}

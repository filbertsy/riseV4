package client.podium.mixin;

import client.podium.module.modules.render.Chams;
import client.podium.PodiumClient;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity> {

    @Inject(method = "render", at = @At("HEAD"))
    private void onRenderHead(T entity, float entityYaw, float tickDelta,
                              MatrixStack matrices, VertexConsumerProvider vcp,
                              int light, CallbackInfo ci) {
        try {
            Chams chams = PodiumClient.get().getModuleManager().getModule(Chams.class);
            if (chams != null && chams.isEnabled()) {
                RenderSystem.disableDepthTest();
            }
        } catch (Exception ignored) {}
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void onRenderReturn(T entity, float entityYaw, float tickDelta,
                                MatrixStack matrices, VertexConsumerProvider vcp,
                                int light, CallbackInfo ci) {
        try {
            Chams chams = PodiumClient.get().getModuleManager().getModule(Chams.class);
            if (chams != null && chams.isEnabled()) {
                RenderSystem.enableDepthTest();
            }
        } catch (Exception ignored) {}
    }
}

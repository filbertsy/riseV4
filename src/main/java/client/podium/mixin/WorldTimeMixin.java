package client.podium.mixin;

import client.podium.PodiumClient;
import client.podium.module.modules.render.TimeCustomization;
import net.minecraft.world.LunarWorldView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LunarWorldView.class)
public abstract class WorldTimeMixin {

    @Inject(method = "getSkyAngle(F)F", at = @At("RETURN"), cancellable = true)
    private void rxin$applyCustomSkyTime(float tickDelta, CallbackInfoReturnable<Float> cir) {
        PodiumClient client = PodiumClient.get();
        if (client == null || client.getModuleManager() == null) {
            return;
        }

        TimeCustomization module = client.getModuleManager().getModule(TimeCustomization.class);
        if (module == null || !module.isEnabled()) {
            return;
        }

        float time = module.getCustomTime() / 24000.0F - 0.25F;
        float vanillaCurve = 1.0F - (float) ((Math.cos(time * Math.PI) + 1.0) / 2.0);
        cir.setReturnValue(time + (vanillaCurve - time) / 3.0F);
    }
}
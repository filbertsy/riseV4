package client.podium.mixin;

import client.podium.PodiumClient;
import client.podium.module.ModuleManager;
import client.podium.module.modules.render.XRay;
import net.minecraft.block.AbstractBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractBlock.AbstractBlockState.class)
public abstract class AbstractBlockMixin {

    @Inject(method = "getOpacity", at = @At("RETURN"), cancellable = true)
    private void onGetOpacity(CallbackInfoReturnable<Integer> cir) {
        XRay xray = getXRay();
        if (xray != null && xray.isEnabled()
                && !xray.isOreBlock((AbstractBlock.AbstractBlockState) (Object) this)) {
            cir.setReturnValue(0);
        }
    }

    @Inject(method = "isOpaqueFullCube", at = @At("RETURN"), cancellable = true)
    private void onIsOpaqueFullCube(CallbackInfoReturnable<Boolean> cir) {
        XRay xray = getXRay();
        if (xray != null && xray.isEnabled()
                && !xray.isOreBlock((AbstractBlock.AbstractBlockState) (Object) this)) {
            cir.setReturnValue(false);
        }
    }

    private static XRay getXRay() {
        PodiumClient client = PodiumClient.get();
        if (client == null) {
            return null;
        }

        ModuleManager manager = client.getModuleManager();
        if (manager == null) {
            return null;
        }

        return manager.getModule(XRay.class);
    }
}

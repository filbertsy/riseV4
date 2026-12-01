package client.podium.mixin;

import client.podium.PodiumClient;
import client.podium.module.modules.combat.Reach;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityReachMixin {

    @Inject(method = "getEntityInteractionRange()D", at = @At("RETURN"), cancellable = true)
    private void podium$modifyEntityReach(CallbackInfoReturnable<Double> cir) {
        Reach reach = getReachModule();
        if (reach != null && reach.isEnabled()) {
            cir.setReturnValue(reach.getAttackReach());
        }
    }

    @Inject(method = "getBlockInteractionRange()D", at = @At("RETURN"), cancellable = true)
    private void podium$modifyBlockReach(CallbackInfoReturnable<Double> cir) {
        Reach reach = getReachModule();
        if (reach != null && reach.isEnabled()) {
            cir.setReturnValue(reach.getInteractReach());
        }
    }

    private Reach getReachModule() {
        PodiumClient client = PodiumClient.get();
        if (client == null || client.getModuleManager() == null) return null;
        return client.getModuleManager().getModule(Reach.class);
    }
}

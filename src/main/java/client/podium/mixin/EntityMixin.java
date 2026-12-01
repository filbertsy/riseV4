package client.podium.mixin;

import client.podium.PodiumClient;
import client.podium.event.events.VelocityEvent;
import client.podium.module.modules.combat.Hitbox;
import client.podium.module.modules.movement.Step;
import client.podium.module.modules.render.EntityOutlines;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @Inject(method = "setVelocity(DDD)V", at = @At("HEAD"), cancellable = true)
    private void onSetVelocity(double x, double y, double z, CallbackInfo ci) {
        Entity self = (Entity)(Object)this;
        if (self != MinecraftClient.getInstance().player) return;

        PodiumClient client = PodiumClient.get();
        if (client == null || client.getEventBus() == null) return;

        VelocityEvent event = client.getEventBus().post(new VelocityEvent(x, y, z));
        if (event.isCancelled()) ci.cancel();
    }

    @Inject(method = "getStepHeight()F", at = @At("RETURN"), cancellable = true)
    private void podium$overrideLocalStepHeight(CallbackInfoReturnable<Float> cir) {
        if (!((Object) this instanceof ClientPlayerEntity)) return;

        PodiumClient client = PodiumClient.get();
        if (client == null || client.getModuleManager() == null) return;

        Step step = client.getModuleManager().getModule(Step.class);
        if (step != null && step.isEnabled()) cir.setReturnValue(step.getHeight());
    }

    @Inject(method = "getBoundingBox()Lnet/minecraft/util/math/Box;", at = @At("RETURN"), cancellable = true)
    private void podium$expandHitbox(CallbackInfoReturnable<Box> cir) {
        Entity self = (Entity)(Object)this;
        MinecraftClient mc = MinecraftClient.getInstance();

        if (!(self instanceof LivingEntity) || self == mc.player) return;

        PodiumClient client = PodiumClient.get();
        if (client == null || client.getModuleManager() == null) return;

        Hitbox hitbox = client.getModuleManager().getModule(Hitbox.class);
        if (hitbox == null || !hitbox.isEnabled()) return;

        double expansion = hitbox.getExpansion();
        if (expansion > 0.0) cir.setReturnValue(cir.getReturnValue().expand(expansion));
    }

    @Inject(method = "isGlowing()Z", at = @At("RETURN"), cancellable = true)
    private void podium$enableEntityOutline(CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity)(Object)this;
        PodiumClient client = PodiumClient.get();
        if (client == null || client.getModuleManager() == null) return;

        EntityOutlines outlines = client.getModuleManager().getModule(EntityOutlines.class);
        if (outlines != null && outlines.isEnabled() && outlines.shouldOutline(self)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getTeamColorValue", at = @At("HEAD"), cancellable = true)
    private void podium$setOutlineColor(CallbackInfoReturnable<Integer> cir) {
        Entity self = (Entity)(Object)this;
        PodiumClient client = PodiumClient.get();
        if (client == null || client.getModuleManager() == null) return;

        EntityOutlines outlines = client.getModuleManager().getModule(EntityOutlines.class);
        if (outlines != null && outlines.isEnabled() && outlines.shouldOutline(self)) {
            cir.setReturnValue(outlines.getOutlineColor());
        }
    }
}

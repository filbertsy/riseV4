package client.podium.mixin;

import client.podium.PodiumClient;
import client.podium.module.modules.render.Zoom;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public abstract class MouseMixin {

    @ModifyArg(method = "updateMouse", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/network/ClientPlayerEntity;changeLookDirection(DD)V"), index = 0)
    private double onChangeLookDirX(double dx) {
        PodiumClient client = PodiumClient.get();
        if (client == null || client.getModuleManager() == null) return dx;
        Zoom zoom = client.getModuleManager().getModule(Zoom.class);
        if (zoom != null && zoom.isEnabled()) {
            return dx / zoom.getZoomFactor();
        }
        return dx;
    }

    @ModifyArg(method = "updateMouse", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/network/ClientPlayerEntity;changeLookDirection(DD)V"), index = 1)
    private double onChangeLookDirY(double dy) {
        PodiumClient client = PodiumClient.get();
        if (client == null || client.getModuleManager() == null) return dy;
        Zoom zoom = client.getModuleManager().getModule(Zoom.class);
        if (zoom != null && zoom.isEnabled()) {
            return dy / zoom.getZoomFactor();
        }
        return dy;
    }
}

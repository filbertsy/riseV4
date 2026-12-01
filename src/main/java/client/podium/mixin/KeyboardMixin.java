package client.podium.mixin;

import client.podium.PodiumClient;
import client.podium.event.events.KeyInputEvent;
import net.minecraft.client.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
public abstract class KeyboardMixin {

    @Inject(method = "onKey", at = @At("HEAD"))
    private void onKey(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
        PodiumClient client = PodiumClient.get();
        if (client == null) return;

        if (action == 1 && client.getModuleManager() != null) {
            client.getModuleManager().onKeyPress(key);
        }
        if (client.getEventBus() != null) {
            client.getEventBus().post(new KeyInputEvent(key, action, modifiers));
        }
    }
}

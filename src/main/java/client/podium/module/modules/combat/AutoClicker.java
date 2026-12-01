package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.math.Timer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.hit.HitResult;

public class AutoClicker extends Module {

    public enum ClickMode { LEFT, RIGHT, BOTH }

    private final NumberSetting    cpsMin   = new NumberSetting("CPS Min", 8,  1, 20, 1);
    private final NumberSetting    cpsMax   = new NumberSetting("CPS Max", 14, 1, 20, 1);
    private final ModeSetting<ClickMode> mode = new ModeSetting<>("Mode", ClickMode.LEFT, ClickMode.values());
    private final BooleanSetting   onlyHit  = new BooleanSetting("Only On Hit",  false);
    private final BooleanSetting   onlyHold = new BooleanSetting("Only Holding", false);

    private final Timer leftTimer  = new Timer();
    private final Timer rightTimer = new Timer();
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public AutoClicker() {
        super("Auto Clicker", "Automatically clicks at a configurable CPS rate", Category.COMBAT);
        addSettings(cpsMin, cpsMax, mode, onlyHit, onlyHold);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (onlyHold.getValue() && !mc.options.attackKey.isPressed()) return;

        double cps = cpsMin.getValue() + Math.random() * (cpsMax.getValue() - cpsMin.getValue());
        long ms    = (long)(1000.0 / cps);

        boolean hasTarget = mc.crosshairTarget != null && mc.crosshairTarget.getType() != HitResult.Type.MISS;

        if ((mode.getValue() == ClickMode.LEFT || mode.getValue() == ClickMode.BOTH)
                && leftTimer.hasPassed(ms)) {
            if (!onlyHit.getValue() || hasTarget) {
                KeyBinding.onKeyPressed(mc.options.attackKey.getDefaultKey());
            }
            leftTimer.reset();
        }

        if ((mode.getValue() == ClickMode.RIGHT || mode.getValue() == ClickMode.BOTH)
                && rightTimer.hasPassed(ms + 60)) {
            KeyBinding.onKeyPressed(mc.options.useKey.getDefaultKey());
            rightTimer.reset();
        }
    }
}

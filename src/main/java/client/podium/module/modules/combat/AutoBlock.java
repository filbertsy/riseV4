package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.AttackEntityEvent;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.ModeSetting;
import client.podium.util.math.Timer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ShieldItem;

public class AutoBlock extends Module {
    public enum Mode { NORMAL, OFF_HAND }

    private final ModeSetting<Mode> mode = new ModeSetting<>("Mode", Mode.NORMAL, Mode.values());
    private final Timer blockTimer = new Timer();
    private boolean blocking;
    private boolean forcedUseKey;
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public AutoBlock() {
        super("Auto Block", "Briefly raises an available shield after an attack", Category.COMBAT);
        addSettings(mode);
    }

    @EventHandler
    public void onAttack(AttackEntityEvent event) {
        if (mc.player == null) return;
        boolean offhandShield = mc.player.getOffHandStack().getItem() instanceof ShieldItem;
        boolean mainhandShield = mc.player.getMainHandStack().getItem() instanceof ShieldItem;
        blocking = mode.getValue() == Mode.OFF_HAND ? offhandShield : offhandShield || mainhandShield;
        if (blocking) blockTimer.reset();
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null) {
            blocking = false;
            forcedUseKey = false;
            return;
        }
        if (blocking && blockTimer.hasPassed(250L)) blocking = false;

        boolean userPressedUse = mc.options.useKey.isPressed() && !forcedUseKey;
        mc.options.useKey.setPressed(blocking || userPressedUse);
        forcedUseKey = blocking;
    }

    @Override
    protected void onDisable() {
        blocking = false;
        if (forcedUseKey && mc.player != null) mc.options.useKey.setPressed(false);
        forcedUseKey = false;
    }
}

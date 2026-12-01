package client.podium.module.modules.movement;

import client.podium.event.EventHandler;
import client.podium.event.events.KeyInputEvent;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.ModeSetting;
import net.minecraft.client.MinecraftClient;

public class Sneak extends Module {
    public enum Mode { ALWAYS, TOGGLE, EDGE }

    private final ModeSetting<Mode> mode = new ModeSetting<>("Mode", Mode.ALWAYS, Mode.values());
    private final MinecraftClient mc = MinecraftClient.getInstance();
    private boolean previousPressed;
    private boolean toggleState;

    public Sneak() {
        super("Sneak", "Forces sneak, toggles sneak, or sneaks near edges", Category.MOVEMENT);
        addSettings(mode);
    }

    @Override
    protected void onEnable() {
        previousPressed = mc.options.sneakKey.isPressed();
        toggleState = false;
    }

    @EventHandler
    public void onKey(KeyInputEvent event) {
        if (mode.getValue() != Mode.TOGGLE || !event.isPress() || mc.player == null) return;
        if (mc.options.sneakKey.matchesKey(event.getKey(), 0)) toggleState = !toggleState;
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) return;
        boolean force = switch (mode.getValue()) {
            case ALWAYS -> true;
            case TOGGLE -> toggleState;
            case EDGE -> {
                var pos = mc.player.getBlockPos().down();
                yield mc.world.getBlockState(pos).getCollisionShape(mc.world, pos).isEmpty();
            }
        };
        mc.options.sneakKey.setPressed(previousPressed || force);
    }

    @Override
    protected void onDisable() {
        mc.options.sneakKey.setPressed(previousPressed);
        toggleState = false;
    }
}

package client.podium.module.modules.movement;

import client.podium.event.EventHandler;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.ModeSetting;
import net.minecraft.client.MinecraftClient;

public class Sprint extends Module {

    public enum SprintMode { ALWAYS, LEGIT, MULTI_DIRECTION }

    private final ModeSetting<SprintMode> mode =
        new ModeSetting<>("Mode", SprintMode.ALWAYS, SprintMode.values());

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public Sprint() {
        super("Sprint", "Automatically sprints without needing to hold the sprint key", Category.MOVEMENT);
        addSettings(mode);
    }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null) return;
        if (mc.player.isTouchingWater())   return;
        if (mc.player.getHungerManager().getFoodLevel() <= 6) return;

        boolean forward = mc.player.input != null && mc.player.input.movementForward > 0;
        boolean anyDir  = mc.player.input != null &&
            (Math.abs(mc.player.input.movementForward) > 0 ||
             Math.abs(mc.player.input.movementSideways) > 0);

        switch (mode.getValue()) {
            case ALWAYS           -> mc.player.setSprinting(true);
            case LEGIT            -> { if (forward) mc.player.setSprinting(true); }
            case MULTI_DIRECTION  -> { if (anyDir)  mc.player.setSprinting(true); }
        }
    }
}

package client.podium.module.modules.render;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderWorldEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.render.ESPUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;

public class MobESP extends Module {
    private final BooleanSetting hostile = new BooleanSetting("Hostile", true);
    private final BooleanSetting passive = new BooleanSetting("Passive", false);
    private final ColorSetting hostileColor = new ColorSetting("Hostile Color", new java.awt.Color(0xFFFF4444));
    private final ColorSetting passiveColor = new ColorSetting("Passive Color", new java.awt.Color(0xFF44FF44));
    private final NumberSetting range = new NumberSetting("Range", 48, 10, 128, 2);
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public MobESP() {
        super("Mob ESP", "Clean interpolated boxes for hostile and passive mobs", Category.RENDER);
        addSettings(hostile, passive, hostileColor, passiveColor, range);
    }

    @EventHandler
    public void onRenderWorld(RenderWorldEvent event) {
        if (mc.world == null || mc.player == null) return;
        for (MobEntity mob : mc.world.getEntitiesByClass(MobEntity.class,
                mc.player.getBoundingBox().expand(range.getValue()), entity -> entity.isAlive())) {
            if (mob instanceof HostileEntity && hostile.getValue()) {
                ESPUtil.drawEntityBox(event, mob, hostileColor.getValue(), 0.025);
            } else if (mob instanceof AnimalEntity && passive.getValue()) {
                ESPUtil.drawEntityBox(event, mob, passiveColor.getValue(), 0.025);
            }
        }
    }
}

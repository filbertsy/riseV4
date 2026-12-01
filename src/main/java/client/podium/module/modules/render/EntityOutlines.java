package client.podium.module.modules.render;

import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.BooleanSetting;
import client.podium.setting.ColorSetting;

import java.awt.Color;

public class EntityOutlines extends Module {

    private final ColorSetting color = new ColorSetting("Color", new Color(0xFFFFFFFF));
    private final BooleanSetting players = new BooleanSetting("Players", true);
    private final BooleanSetting mobs = new BooleanSetting("Mobs", true);

    public EntityOutlines() {
        super("Entity Outlines", "Renders colored model outlines around players and mobs", Category.RENDER);
        addSettings(color, players, mobs);
    }

    public boolean shouldOutline(net.minecraft.entity.Entity entity) {
        if (entity == null || !entity.isAlive()) return false;
        if (entity instanceof net.minecraft.entity.player.PlayerEntity) return players.getValue();
        if (entity instanceof net.minecraft.entity.mob.MobEntity) return mobs.getValue();
        return false;
    }

    public int getOutlineColor() {
        return color.getARGB() & 0x00FFFFFF;
    }
}

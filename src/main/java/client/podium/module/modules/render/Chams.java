package client.podium.module.modules.render;

import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;

import java.awt.Color;

public class Chams extends Module {

    public enum ChamMode { SOLID, WIREFRAME, FLAT }

    private final ModeSetting<ChamMode> mode   = new ModeSetting<>("Mode", ChamMode.SOLID, ChamMode.values());
    private final ColorSetting          color  = new ColorSetting("Color", new Color(0x80FF4444));
    private final BooleanSetting        players = new BooleanSetting("Players", true);
    private final BooleanSetting        mobs    = new BooleanSetting("Mobs",    false);

    public Chams() {
        super("Chams", "Renders entity models through walls with custom color", Category.RENDER);
        addSettings(mode, color, players, mobs);
    }

    public int getColor()          { return color.getARGB(); }
    public ChamMode getChamMode()  { return mode.getValue(); }
    public boolean showPlayers()   { return players.getValue(); }
    public boolean showMobs()      { return mobs.getValue(); }
}

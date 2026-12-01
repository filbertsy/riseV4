package client.podium.module.modules.world;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
public class StructureFinder extends Module {
    public enum Structure { VILLAGE, DUNGEON, STRONGHOLD, MINESHAFT, OCEAN_MONUMENT, NETHER_FORTRESS }
    private final ModeSetting<Structure> target = new ModeSetting<>("Structure", Structure.VILLAGE, Structure.values());
    public StructureFinder() { super("Structure Finder", "Locates the nearest specified structure", Category.WORLD); addSettings(target); }
    // Uses world.locateStructure — requires server-side compat; displays result in chat
}

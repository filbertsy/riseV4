package client.podium.module.modules.misc;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.player.PlayerUtil;
public class ModuleNotifications extends Module {
    private final BooleanSetting sound = new BooleanSetting("Sound", true);
    private final BooleanSetting chat  = new BooleanSetting("Chat",  false);
    public ModuleNotifications() { super("Module Notifications", "Alerts when modules are toggled on or off", Category.MISC); addSettings(sound, chat); }
    // Called externally from Module.setEnabled() after toggle
    public void notify(String moduleName, boolean enabled) {
        String state = enabled ? "§aON" : "§cOFF";
        if (chat.getValue()) PlayerUtil.sendMessage("§7[Podium] " + moduleName + " " + state);
    }
}

package client.podium.module.modules.combat;

import client.podium.event.EventHandler;
import client.podium.event.events.KeyInputEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.KeybindSetting;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public class WeaponSwitcher extends Module {

    private final KeybindSetting nextWeapon = new KeybindSetting("Next Weapon", GLFW.GLFW_KEY_Z);
    private final KeybindSetting prevWeapon = new KeybindSetting("Prev Weapon", GLFW.GLFW_KEY_X);
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public WeaponSwitcher() {
        super("Weapon Switcher", "Hotkey cycling through hotbar weapons", Category.COMBAT);
        addSettings(nextWeapon, prevWeapon);
    }

    @EventHandler
    public void onKey(KeyInputEvent event) {
        if (!event.isPress() || mc.player == null) return;
        int cur = mc.player.getInventory().selectedSlot;
        if (event.getKey() == nextWeapon.getValue()) {
            mc.player.getInventory().selectedSlot = (cur + 1) % 9;
        } else if (event.getKey() == prevWeapon.getValue()) {
            mc.player.getInventory().selectedSlot = (cur + 8) % 9;
        }
    }
}

package client.podium.module.modules.misc;
import client.podium.event.EventHandler;
import client.podium.event.events.KeyInputEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.util.ScreenshotRecorder;
import org.lwjgl.glfw.GLFW;
public class ScreenshotUtility extends Module {
    private final BooleanSetting autoSave = new BooleanSetting("Auto Copy", true);
    private final KeybindSetting screenshotKey = new KeybindSetting("Key", GLFW.GLFW_KEY_F2);
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public ScreenshotUtility() { super("Screenshot Utility", "Enhanced screenshot capture with copy-to-clipboard", Category.MISC); addSettings(autoSave, screenshotKey); }
    @EventHandler public void onKey(KeyInputEvent event) {
        if (event.isPress() && event.getKey() == screenshotKey.getValue()) {
            ScreenshotRecorder.saveScreenshot(mc.runDirectory, mc.getFramebuffer(), text -> mc.inGameHud.getChatHud().addMessage(text));
        }
    }
}

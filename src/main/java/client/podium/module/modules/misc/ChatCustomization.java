package client.podium.module.modules.misc;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
public class ChatCustomization extends Module {
    private final BooleanSetting timestamps = new BooleanSetting("Timestamps", true);
    private final BooleanSetting prefix     = new BooleanSetting("Prefix", false);
    private final StringSetting  prefixText = new StringSetting("Prefix Text", "[Podium] ");
    private final BooleanSetting antiSpam   = new BooleanSetting("Anti Spam", false);
    public ChatCustomization() { super("Chat Customization", "Modifies chat with timestamps and custom prefix", Category.MISC); addSettings(timestamps, prefix, prefixText, antiSpam); }
}

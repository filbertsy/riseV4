package client.podium.module.modules.misc;
import client.podium.event.EventHandler;
import client.podium.event.events.ChatReceiveEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import net.minecraft.client.MinecraftClient;
public class ChatNotifications extends Module {
    private final StringSetting keyword = new StringSetting("Keyword", "");
    private final BooleanSetting nameAlert = new BooleanSetting("Name Alert", true);
    private final MinecraftClient mc = MinecraftClient.getInstance();
    public ChatNotifications() { super("Chat Notifications", "Alerts when keywords or your name appear in chat", Category.MISC); addSettings(keyword, nameAlert); }
    @EventHandler public void onChat(ChatReceiveEvent event) {
        String msg = event.getMessage().getString();
        if (nameAlert.getValue() && mc.player != null && msg.contains(mc.player.getName().getString())) {
            mc.player.playSound(net.minecraft.sound.SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP.value(), 1f, 1f);
        }
        if (!keyword.getValue().isEmpty() && msg.contains(keyword.getValue())) {
            if (mc.player != null) mc.player.playSound(net.minecraft.sound.SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(), 1f, 1f);
        }
    }
}

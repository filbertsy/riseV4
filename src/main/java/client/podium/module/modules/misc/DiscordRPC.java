package client.podium.module.modules.misc;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.StringSetting;
public class DiscordRPC extends Module {
    private final StringSetting details = new StringSetting("Details", "Playing Podium Client");
    private final StringSetting state   = new StringSetting("State",   "Minecraft 1.21.4");
    public DiscordRPC() { super("Discord RPC", "Shows Podium Client status in Discord", Category.MISC); addSettings(details, state); }
    // Discord RPC via IPC socket or discord-rpc library — requires extra dependency
    @Override protected void onEnable()  { /* initialize RPC */ }
    @Override protected void onDisable() { /* clear RPC */ }
}

package client.podium.module.modules.misc;
import client.podium.module.Category;
import client.podium.module.Module;
public class ConfigurationManager extends Module {
    public ConfigurationManager() { super("Configuration Manager", "In-GUI configuration save and load management", Category.MISC); }
    // Thin wrapper — actual logic lives in client.podium.config.ConfigManager
}

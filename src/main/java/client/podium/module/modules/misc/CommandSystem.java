package client.podium.module.modules.misc;
import client.podium.module.Category;
import client.podium.module.Module;
public class CommandSystem extends Module {
    public CommandSystem() { super("Command System", "Client-side command framework using the . prefix", Category.MISC); }
    // Actual logic lives in client.podium.command.CommandManager
}

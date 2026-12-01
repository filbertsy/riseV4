package client.podium.command;

import client.podium.PodiumClient;
import client.podium.module.Module;
import client.podium.util.player.PlayerUtil;
import org.lwjgl.glfw.GLFW;

import java.util.*;

public class CommandManager {

    private static final String PREFIX = "§7[§6Podium§7] §r";

    public boolean handleCommand(String input) {
        String[] parts = input.trim().split("\s+");
        if (parts.length == 0) return false;
        String cmd = parts[0].toLowerCase();
        String[] args = Arrays.copyOfRange(parts, 1, parts.length);

        return switch (cmd) {
            case "help"     -> cmdHelp(args);
            case "modules"  -> cmdModules(args);
            case "toggle","t" -> cmdToggle(args);
            case "bind","b"  -> cmdBind(args);
            case "config","cfg" -> cmdConfig(args);
            case "info"     -> cmdInfo(args);
            case "friends","friend" -> cmdFriends(args);
            case "clear"    -> cmdClear(args);
            case "enable"   -> cmdSetEnabled(args, true);
            case "disable"  -> cmdSetEnabled(args, false);
            default         -> { send("Unknown command. Try §e.help"); yield true; }
        };
    }

    // ── Commands ──────────────────────────────────────────────────────────────

    private boolean cmdHelp(String[] args) {
        send("§eCommands:");
        send("  §a.help §7— list commands");
        send("  §a.modules [category] §7— list modules");
        send("  §a.toggle <module> §7— toggle module");
        send("  §a.enable / .disable <module>");
        send("  §a.bind <module> <key> §7— set keybind");
        send("  §a.config save/load/list [name]");
        send("  §a.friends add/remove/list <name>");
        send("  §a.clear §7— clear chat");
        send("  §a.info §7— client info");
        return true;
    }

    private boolean cmdModules(String[] args) {
        var mm = PodiumClient.get().getModuleManager();
        if (args.length > 0) {
            try {
                var cat = client.podium.module.Category.valueOf(args[0].toUpperCase());
                var mods = mm.getModules(cat);
                send("§e" + cat.getDisplayName() + " (" + mods.size() + "):");
                StringBuilder sb = new StringBuilder();
                for (Module m : mods) {
                    sb.append(m.isEnabled() ? "§a" : "§7").append(m.getName()).append("§r, ");
                }
                send(sb.length() > 2 ? sb.substring(0, sb.length() - 2) : "(none)");
            } catch (IllegalArgumentException e) {
                send("§cUnknown category: " + args[0]);
            }
        } else {
            send("§eAll modules: " + mm.getModules().size() + " total, " + mm.getEnabledModules().size() + " enabled");
        }
        return true;
    }

    private boolean cmdToggle(String[] args) {
        if (args.length == 0) { send("§cUsage: .toggle <module>"); return true; }
        Module m = PodiumClient.get().getModuleManager().getModule(String.join("", args));
        if (m == null) { send("§cModule not found: " + args[0]); return true; }
        m.toggle();
        send(m.getName() + " " + (m.isEnabled() ? "§aON" : "§cOFF"));
        return true;
    }

    private boolean cmdSetEnabled(String[] args, boolean enabled) {
        if (args.length == 0) { send("§cUsage: .(enable|disable) <module>"); return true; }
        Module m = PodiumClient.get().getModuleManager().getModule(String.join("", args));
        if (m == null) { send("§cModule not found"); return true; }
        m.setEnabled(enabled);
        send(m.getName() + " " + (enabled ? "§aON" : "§cOFF"));
        return true;
    }

    private boolean cmdBind(String[] args) {
        if (args.length < 2) { send("§cUsage: .bind <module> <key>"); return true; }
        Module m = PodiumClient.get().getModuleManager().getModule(args[0]);
        if (m == null) { send("§cModule not found: " + args[0]); return true; }
        int key = GLFW.glfwGetKeyScancode(GLFW.glfwGetKeyScancode(parseKey(args[1])));
        int keyCode = parseKey(args[1]);
        m.getKeybind().setValue(keyCode);
        send("§aBound §e" + m.getName() + " §ato §e" + args[1].toUpperCase());
        return true;
    }

    private boolean cmdConfig(String[] args) {
        var cfg = PodiumClient.get().getConfigManager();
        if (args.length == 0) { send("§cUsage: .config save/load/list [name]"); return true; }
        String sub = args[0].toLowerCase();
        String name = args.length > 1 ? args[1] + ".json" : "default.json";
        switch (sub) {
            case "save"  -> { cfg.save(name); send("§aSaved config: §e" + name); }
            case "load"  -> { cfg.load(name); send("§aLoaded config: §e" + name); }
            case "list"  -> { send("§eConfigs: " + String.join(", ", cfg.listConfigs())); }
            default      -> send("§cUnknown subcommand: " + sub);
        }
        return true;
    }

    private boolean cmdInfo(String[] args) {
        send("§e" + PodiumClient.NAME + " v" + PodiumClient.VERSION);
        send("Modules: " + PodiumClient.get().getModuleManager().getModules().size());
        return true;
    }

    private boolean cmdFriends(String[] args) {
        var fm = PodiumClient.get().getModuleManager().getModule(
            client.podium.module.modules.misc.FriendManager.class);
        if (fm == null) { send("§cFriend Manager not available"); return true; }
        if (args.length == 0) { send("§cUsage: .friends add/remove/list [name]"); return true; }
        switch (args[0].toLowerCase()) {
            case "add"    -> { if (args.length > 1) { fm.addFriend(args[1]); send("§aAdded friend: §e" + args[1]); } }
            case "remove" -> { if (args.length > 1) { fm.removeFriend(args[1]); send("§cRemoved friend: §e" + args[1]); } }
            case "list"   -> send("§eFriends: " + String.join(", ", fm.getFriends()));
        }
        return true;
    }

    private boolean cmdClear(String[] args) {
        if (net.minecraft.client.MinecraftClient.getInstance().inGameHud != null) {
            net.minecraft.client.MinecraftClient.getInstance().inGameHud.getChatHud().clear(true);
        }
        return true;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void send(String message) {
        PlayerUtil.sendMessage(PREFIX + message);
    }

    private int parseKey(String name) {
        // Map common key names to GLFW key codes
        return switch (name.toLowerCase()) {
            case "none"       -> GLFW.GLFW_KEY_UNKNOWN;
            case "insert"     -> GLFW.GLFW_KEY_INSERT;
            case "delete"     -> GLFW.GLFW_KEY_DELETE;
            case "home"       -> GLFW.GLFW_KEY_HOME;
            case "end"        -> GLFW.GLFW_KEY_END;
            case "pageup"     -> GLFW.GLFW_KEY_PAGE_UP;
            case "pagedown"   -> GLFW.GLFW_KEY_PAGE_DOWN;
            case "tab"        -> GLFW.GLFW_KEY_TAB;
            case "caps"       -> GLFW.GLFW_KEY_CAPS_LOCK;
            case "lshift"     -> GLFW.GLFW_KEY_LEFT_SHIFT;
            case "rshift"     -> GLFW.GLFW_KEY_RIGHT_SHIFT;
            case "lctrl"      -> GLFW.GLFW_KEY_LEFT_CONTROL;
            case "rctrl"      -> GLFW.GLFW_KEY_RIGHT_CONTROL;
            case "lalt"       -> GLFW.GLFW_KEY_LEFT_ALT;
            case "ralt"       -> GLFW.GLFW_KEY_RIGHT_ALT;
            default -> name.length() == 1 ? (int) name.toUpperCase().charAt(0) : GLFW.GLFW_KEY_UNKNOWN;
        };
    }
}

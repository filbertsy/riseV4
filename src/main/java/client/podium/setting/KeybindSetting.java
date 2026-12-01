package client.podium.setting;

import org.lwjgl.glfw.GLFW;

public class KeybindSetting extends Setting<Integer> {

    public KeybindSetting(String name, int defaultKey) {
        super(name, "", defaultKey);
    }

    public boolean isNone() { return value == GLFW.GLFW_KEY_UNKNOWN; }

    public String getKeyName() {
        if (isNone()) return "NONE";
        String name = GLFW.glfwGetKeyName(value, 0);
        return name != null ? name.toUpperCase() : "KEY_" + value;
    }

    @Override public String serialize()            { return String.valueOf(value); }
    @Override public void   deserialize(String raw) { setValue(Integer.parseInt(raw)); }
}

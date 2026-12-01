package client.podium.setting;

public class BooleanSetting extends Setting<Boolean> {

    public BooleanSetting(String name, boolean defaultValue) {
        super(name, "", defaultValue);
    }

    public BooleanSetting(String name, String description, boolean defaultValue) {
        super(name, description, defaultValue);
    }

    public void toggle() { setValue(!value); }

    @Override public String serialize()            { return String.valueOf(value); }
    @Override public void   deserialize(String raw) { setValue(Boolean.parseBoolean(raw)); }
}

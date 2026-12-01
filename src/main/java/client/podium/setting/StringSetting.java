package client.podium.setting;

public class StringSetting extends Setting<String> {
    private final int maxLength;

    public StringSetting(String name, String defaultValue) {
        super(name, "", defaultValue);
        this.maxLength = 64;
    }

    public StringSetting(String name, String defaultValue, int maxLength) {
        super(name, "", defaultValue);
        this.maxLength = maxLength;
    }

    public int getMaxLength() { return maxLength; }

    @Override public String serialize()            { return value; }
    @Override public void   deserialize(String raw) { setValue(raw.substring(0, Math.min(raw.length(), maxLength))); }
}

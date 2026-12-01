package client.podium.setting;

import java.awt.Color;

public class ColorSetting extends Setting<Color> {
    private boolean rainbow;

    public ColorSetting(String name, Color defaultValue) {
        super(name, "", defaultValue);
    }

    public boolean isRainbow()          { return rainbow; }
    public void    setRainbow(boolean r) { this.rainbow = r; }

    public int getARGB() {
        if (rainbow) {
            long time = System.currentTimeMillis() % 2000;
            float hue  = (float) time / 2000f;
            return Color.HSBtoRGB(hue, 0.8f, 0.9f) | 0xFF000000;
        }
        return value.getRGB();
    }

    @Override
    public String serialize() {
        return String.format("%d,%d,%d,%d,%b",
            value.getRed(), value.getGreen(), value.getBlue(), value.getAlpha(), rainbow);
    }

    @Override
    public void deserialize(String raw) {
        String[] parts = raw.split(",");
        if (parts.length >= 4) {
            setValue(new Color(
                Integer.parseInt(parts[0]),
                Integer.parseInt(parts[1]),
                Integer.parseInt(parts[2]),
                Integer.parseInt(parts[3])
            ));
            if (parts.length >= 5) rainbow = Boolean.parseBoolean(parts[4]);
        }
    }
}

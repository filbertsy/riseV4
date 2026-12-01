package client.podium.module;

import java.awt.Color;

public enum Category {
    COMBAT  ("Combat",   new Color(0xE05555)),
    MOVEMENT("Movement", new Color(0x55B0E0)),
    RENDER  ("Render",   new Color(0x9B55E0)),
    PLAYER  ("Player",   new Color(0x55E07F)),
    WORLD   ("World",    new Color(0xE0C055)),
    MISC    ("Misc",     new Color(0xE07F55)),
    EXPLOIT ("Exploit",  new Color(0xE0E055));

    private final String displayName;
    private final Color  color;

    Category(String displayName, Color color) {
        this.displayName = displayName;
        this.color       = color;
    }

    public String getDisplayName() { return displayName; }
    public Color  getColor()       { return color; }
}

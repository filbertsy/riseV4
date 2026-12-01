package client.podium.event.events;

import client.podium.event.Event;

public class KeyInputEvent extends Event {
    private final int key;
    private final int action;
    private final int mods;

    public KeyInputEvent(int key, int action, int mods) {
        this.key    = key;
        this.action = action;
        this.mods   = mods;
    }

    public int getKey()    { return key; }
    public int getAction() { return action; }
    public int getMods()   { return mods; }
    public boolean isPress()   { return action == 1; }
    public boolean isRelease() { return action == 0; }
}

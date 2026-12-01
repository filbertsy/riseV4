package client.podium.event.events;

import client.podium.event.Event;
import net.minecraft.client.gui.DrawContext;

public class RenderHudEvent extends Event {
    private final DrawContext context;
    private final float delta;

    public RenderHudEvent(DrawContext context, float delta) {
        this.context = context;
        this.delta   = delta;
    }

    public DrawContext getContext() { return context; }
    public float       getDelta()   { return delta; }
}

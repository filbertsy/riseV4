package client.podium.event.events;

import client.podium.event.Event;

public class FovEvent extends Event {
    private float fov;

    public FovEvent(float fov) { this.fov = fov; }
    public float getFov()         { return fov; }
    public void  setFov(float f)  { this.fov = f; }
}

package client.podium.event.events;

import client.podium.event.CancellableEvent;
import net.minecraft.util.math.Vec3d;

public class PlayerMoveEvent extends CancellableEvent {
    private double x, y, z;

    public PlayerMoveEvent(double x, double y, double z) {
        this.x = x; this.y = y; this.z = z;
    }

    public double getX()       { return x; }
    public double getY()       { return y; }
    public double getZ()       { return z; }
    public void setX(double x) { this.x = x; }
    public void setY(double y) { this.y = y; }
    public void setZ(double z) { this.z = z; }

    public Vec3d getMovement() { return new Vec3d(x, y, z); }
    public void  setMovement(Vec3d v) { x = v.x; y = v.y; z = v.z; }
}

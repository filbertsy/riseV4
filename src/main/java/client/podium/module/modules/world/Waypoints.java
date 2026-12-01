package client.podium.module.modules.world;
import client.podium.module.Category;
import client.podium.module.Module;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
public class Waypoints extends Module {
    public record Waypoint(String name, BlockPos pos, Color color) {
        public Vec3d getCenter() { return new Vec3d(pos.getX()+0.5, pos.getY()+0.5, pos.getZ()+0.5); }
    }
    private final List<Waypoint> waypoints = new ArrayList<>();
    public Waypoints() { super("Waypoints", "Saves and manages named location waypoints", Category.WORLD); }
    public void addWaypoint(String name, BlockPos pos, Color color) { waypoints.add(new Waypoint(name, pos, color)); }
    public void removeWaypoint(String name) { waypoints.removeIf(w -> w.name().equalsIgnoreCase(name)); }
    public List<Waypoint> getWaypoints() { return waypoints; }
}

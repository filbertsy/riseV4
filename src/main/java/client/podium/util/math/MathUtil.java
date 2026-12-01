package client.podium.util.math;

import net.minecraft.util.math.Vec3d;

public class MathUtil {

    public static double lerp(double a, double b, double t) { return a + (b - a) * t; }
    public static float  lerp(float  a, float  b, float  t) { return a + (b - a) * t; }

    public static float clamp(float v, float min, float max) { return Math.max(min, Math.min(max, v)); }
    public static double clamp(double v, double min, double max) { return Math.max(min, Math.min(max, v)); }
    public static int    clamp(int v, int min, int max)         { return Math.max(min, Math.min(max, v)); }

    public static float wrapDegrees(float deg) {
        deg %= 360f;
        if (deg >= 180f)  deg -= 360f;
        if (deg < -180f)  deg += 360f;
        return deg;
    }

    public static double distance2D(double x1, double z1, double x2, double z2) {
        double dx = x2 - x1, dz = z2 - z1;
        return Math.sqrt(dx * dx + dz * dz);
    }

    public static boolean isPowerOfTwo(int n) { return n > 0 && (n & (n - 1)) == 0; }

    public static Vec3d interpolate(Vec3d prev, Vec3d curr, float delta) {
        return new Vec3d(
            lerp(prev.x, curr.x, delta),
            lerp(prev.y, curr.y, delta),
            lerp(prev.z, curr.z, delta)
        );
    }
}

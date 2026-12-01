package client.podium.util.render;

public class AnimationUtil {

    public static float lerp(float current, float target, float speed) {
        return current + (target - current) * speed;
    }

    public static double lerp(double current, double target, double speed) {
        return current + (target - current) * speed;
    }

    public static float easeInOut(float t) {
        return t < 0.5f ? 2f * t * t : -1f + (4f - 2f * t) * t;
    }

    public static float easeOut(float t) {
        return 1f - (1f - t) * (1f - t);
    }

    public static float easeIn(float t) {
        return t * t;
    }

    public static float clamp01(float t) {
        return Math.max(0f, Math.min(1f, t));
    }
}

package client.podium.util.player;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class RotationUtil {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private static float silentYaw = Float.NaN;
    private static float silentPitch = Float.NaN;

    private RotationUtil() {}

    public static float[] getRotations(Entity entity) {
        if (entity == null) return new float[] {0.0F, 0.0F};
        Box box = entity.getBoundingBox();
        Vec3d eye = mc.player == null ? Vec3d.ZERO : mc.player.getEyePos();
        Vec3d aimPoint = new Vec3d(
            MathHelper.clamp(eye.x, box.minX + 0.05, box.maxX - 0.05),
            box.minY + (box.maxY - box.minY) * 0.55,
            MathHelper.clamp(eye.z, box.minZ + 0.05, box.maxZ - 0.05)
        );
        return getRotations(aimPoint);
    }

    public static float[] getRotationsCenter(Entity entity) {
        return entity == null
            ? new float[] {0.0F, 0.0F}
            : getRotations(entity.getBoundingBox().getCenter());
    }

    public static float[] getRotations(Vec3d target) {
        if (mc.player == null || target == null) return new float[] {0.0F, 0.0F};
        Vec3d eye = mc.player.getEyePos();
        double dx = target.x - eye.x;
        double dy = target.y - eye.y;
        double dz = target.z - eye.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, horizontal));
        return new float[] {
            MathHelper.wrapDegrees(yaw),
            MathHelper.clamp(pitch, -90.0F, 90.0F)
        };
    }

    public static float[] smoothRotation(
        float yaw, float pitch, float targetYaw, float targetPitch, float speed
    ) {
        float yawDelta = MathHelper.wrapDegrees(targetYaw - yaw);
        float pitchDelta = MathHelper.wrapDegrees(targetPitch - pitch);
        float step = Math.max(0.01F, speed);
        return new float[] {
            MathHelper.wrapDegrees(yaw + MathHelper.clamp(yawDelta, -step, step)),
            MathHelper.clamp(pitch + MathHelper.clamp(pitchDelta, -step, step), -90.0F, 90.0F)
        };
    }

    public static void setSilentRotation(float yaw, float pitch) {
        silentYaw = MathHelper.wrapDegrees(yaw);
        silentPitch = MathHelper.clamp(pitch, -90.0F, 90.0F);
    }

    public static void clearSilentRotation() {
        silentYaw = Float.NaN;
        silentPitch = Float.NaN;
    }

    public static boolean hasSilentRotation() { return !Float.isNaN(silentYaw) && !Float.isNaN(silentPitch); }
    public static float getSilentYaw() { return silentYaw; }
    public static float getSilentPitch() { return silentPitch; }

    public static Vec3d getClosestPointOnBox(Box box, Vec3d from) {
        return new Vec3d(
            MathHelper.clamp(from.x, box.minX, box.maxX),
            MathHelper.clamp(from.y, box.minY, box.maxY),
            MathHelper.clamp(from.z, box.minZ, box.maxZ)
        );
    }
}

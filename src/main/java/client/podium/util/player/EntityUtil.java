package client.podium.util.player;

import client.podium.PodiumClient;
import client.podium.module.modules.misc.FriendManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

public final class EntityUtil {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private EntityUtil() {}

    public static List<LivingEntity> getEntities(double range, Predicate<LivingEntity> filter) {
        if (mc.player == null || mc.world == null || range < 0.0) return new ArrayList<>();
        double rangeSquared = range * range;
        Box searchBox = mc.player.getBoundingBox().expand(range);
        return mc.world.getEntitiesByClass(LivingEntity.class, searchBox, entity ->
            entity != mc.player
                && !entity.isRemoved()
                && entity.isAlive()
                && entity.squaredDistanceTo(mc.player) <= rangeSquared
                && filter.test(entity)
        );
    }

    public static List<LivingEntity> getSortedTargets(
        double range, Predicate<LivingEntity> filter, Comparator<LivingEntity> sort
    ) {
        List<LivingEntity> targets = getEntities(range, filter);
        targets.sort(sort);
        return targets;
    }

    public static LivingEntity getNearestTarget(double range, Predicate<LivingEntity> filter) {
        List<LivingEntity> targets = getSortedTargets(
            range, filter, Comparator.comparingDouble(entity -> entity.squaredDistanceTo(mc.player))
        );
        return targets.isEmpty() ? null : targets.get(0);
    }

    public static boolean isPlayer(Entity entity) { return entity instanceof PlayerEntity; }
    public static boolean isMob(Entity entity) { return entity instanceof MobEntity; }
    public static boolean isAnimal(Entity entity) { return entity instanceof AnimalEntity; }

    public static boolean isFriendly(LivingEntity entity) {
        if (!(entity instanceof PlayerEntity player)) return false;
        PodiumClient client = PodiumClient.get();
        if (client == null || client.getModuleManager() == null) return false;
        FriendManager friends = client.getModuleManager().getModule(FriendManager.class);
        return friends != null && friends.isFriend(player.getName().getString());
    }

    public static boolean isValidTarget(LivingEntity entity) {
        return entity != null
            && entity != mc.player
            && entity.isAlive()
            && !entity.isRemoved()
            && !entity.isSpectator()
            && !(entity instanceof PlayerEntity player && (player.isCreative() || isFriendly(player)));
    }

    public static double squaredDistanceTo(Entity entity) {
        return mc.player == null ? Double.MAX_VALUE : mc.player.squaredDistanceTo(entity);
    }
}

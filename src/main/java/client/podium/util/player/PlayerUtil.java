package client.podium.util.player;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.*;
import net.minecraft.util.Hand;

public class PlayerUtil {

    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public static ClientPlayerEntity player() { return mc.player; }

    public static boolean isAlive() { return mc.player != null && mc.player.isAlive(); }
    public static boolean isNull()  { return mc.player == null || mc.world == null; }

    public static double getSpeed() {
        if (mc.player == null) return 0;
        double dx = mc.player.getX() - mc.player.prevX;
        double dz = mc.player.getZ() - mc.player.prevZ;
        return Math.sqrt(dx * dx + dz * dz) * 20; // blocks/second
    }

    public static boolean isOnGround() {
        return mc.player != null && mc.player.isOnGround();
    }

    public static boolean isInWater() {
        return mc.player != null && mc.player.isTouchingWater();
    }

    public static boolean isHoldingWeapon() {
        if (mc.player == null) return false;
        Item item = mc.player.getMainHandStack().getItem();
        return item instanceof SwordItem || item instanceof AxeItem || item instanceof TridentItem;
    }

    public static int getArmorValue() {
        if (mc.player == null) return 0;
        return mc.player.getArmor();
    }

    public static boolean hasEffect(net.minecraft.registry.entry.RegistryEntry<net.minecraft.entity.effect.StatusEffect> effect) {
        return mc.player != null && mc.player.hasStatusEffect(effect);
    }

    public static void sendMessage(String message) {
        if (mc.player != null) {
            mc.player.sendMessage(net.minecraft.text.Text.literal(message), false);
        }
    }

    public static void sendChatMessage(String message) {
        if (mc.player != null && mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().sendChatMessage(message);
        }
    }
}

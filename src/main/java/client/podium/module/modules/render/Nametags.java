package client.podium.module.modules.render;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderWorldEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.BooleanSetting;
import client.podium.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;

public class Nametags extends Module {

    private final BooleanSetting health = new BooleanSetting("Health", true);
    private final BooleanSetting armor = new BooleanSetting("Armor", true);
    private final BooleanSetting ping = new BooleanSetting("Ping", false);
    private final NumberSetting scale = new NumberSetting("Scale", 1.0, 0.5, 3.0, 0.1);
    private final NumberSetting range = new NumberSetting("Range", 64, 10, 256, 2);
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public Nametags() {
        super("Nametags", "Renders player names with health, armor and ping", Category.RENDER);
        addSettings(health, armor, ping, scale, range);
    }

    @EventHandler
    public void onRenderWorld(RenderWorldEvent event) {
        if (mc.world == null || mc.player == null || event.getCamera() == null) return;

        Vec3d cameraPos = event.getCamera().getPos();
        VertexConsumerProvider.Immediate consumers = mc.getBufferBuilders().getEntityVertexConsumers();
        TextRenderer renderer = mc.textRenderer;

        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player || !player.isAlive()) continue;
            if (player.squaredDistanceTo(cameraPos) > range.getValue() * range.getValue()) continue;

            StringBuilder label = new StringBuilder(player.getName().getString());
            if (health.getValue()) {
                label.append(" §c").append(formatHealth(player.getHealth()));
                if (player.getAbsorptionAmount() > 0.0F) {
                    label.append(" §6+").append(formatHealth(player.getAbsorptionAmount()));
                }
            }
            if (armor.getValue()) label.append(" §b").append(player.getArmor()).append("A");
            if (ping.getValue()) {
                PlayerListEntry entry = mc.getNetworkHandler() == null
                    ? null : mc.getNetworkHandler().getPlayerListEntry(player.getUuid());
                if (entry != null) label.append(" §7").append(entry.getLatency()).append("ms");
            }

            Vec3d interpolated = player.getLerpedPos(event.getTickDelta());
            Vec3d relative = interpolated.subtract(cameraPos);
            double yOffset = player.getHeight() + 0.45;

            event.getMatrixStack().push();
            try {
                event.getMatrixStack().translate(relative.x, relative.y + yOffset, relative.z);
                Quaternionf rotation = new Quaternionf(event.getCamera().getRotation());
                event.getMatrixStack().multiply(rotation);
                float textScale = 0.025F * scale.getFloatValue();
                event.getMatrixStack().scale(-textScale, -textScale, textScale);

                String text = label.toString();
                float x = -renderer.getWidth(text) / 2.0F;
                renderer.draw(
                    text, x, 0.0F, 0xFFFFFFFF, true,
                    event.getMatrixStack().peek().getPositionMatrix(),
                    consumers, TextRenderer.TextLayerType.SEE_THROUGH,
                    0x70000000, 0xF000F0
                );
            } finally {
                event.getMatrixStack().pop();
            }
        }

        consumers.draw();
    }

    private static String formatHealth(float value) {
        return value == (int) value ? Integer.toString((int) value) : String.format(java.util.Locale.ROOT, "%.1f", value);
    }
}

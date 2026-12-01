package client.podium.module.modules.render;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderWorldEvent;
import client.podium.event.events.TickEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.render.RenderUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.AxeItem;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.Color;
import java.util.ArrayDeque;
import java.util.Deque;

public class SwordTrail extends Module {

    private final NumberSetting length = new NumberSetting("Length", 12, 3, 30, 1);
    private final NumberSetting width  = new NumberSetting("Width",  2.0, 0.5, 6.0, 0.5);
    private final ColorSetting  color  = new ColorSetting("Color", new Color(0xAA7B6CFF, true));
    private final BooleanSetting rainbow = new BooleanSetting("Rainbow", false);
    private final BooleanSetting onlyWeapon = new BooleanSetting("Only Weapon", true);

    private final Deque<Vec3d[]> trail = new ArrayDeque<>();
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public SwordTrail() {
        super("Sword Trail", "Renders a colored trail when swinging a weapon", Category.RENDER);
        addSettings(length, width, color, rainbow, onlyWeapon);
    }

    @Override protected void onDisable() { trail.clear(); }

    @EventHandler
    public void onTick(TickEvent event) {
        if (mc.player == null) return;
        boolean hasWeapon = !onlyWeapon.getValue() ||
            mc.player.getMainHandStack().getItem() instanceof SwordItem ||
            mc.player.getMainHandStack().getItem() instanceof AxeItem;

        if (!mc.player.handSwinging || !hasWeapon) {
            if (!trail.isEmpty()) trail.clear();
            return;
        }

        float yaw   = (float) Math.toRadians(mc.player.getYaw());
        float pitch = (float) Math.toRadians(mc.player.getPitch());
        Vec3d eye   = mc.player.getEyePos();

        // Approximate blade tip and base positions
        Vec3d handOff = new Vec3d(
            Math.sin(yaw - Math.PI / 2) * 0.4,
            -0.4,
            -Math.cos(yaw - Math.PI / 2) * 0.4
        );
        Vec3d look = new Vec3d(
            -Math.sin(yaw) * Math.cos(pitch),
            -Math.sin(pitch),
             Math.cos(yaw) * Math.cos(pitch)
        );
        Vec3d base = eye.add(handOff);
        Vec3d tip  = base.add(look.multiply(1.0));

        trail.addFirst(new Vec3d[]{tip, base});
        while (trail.size() > length.getIntValue()) trail.removeLast();
    }

    @EventHandler
    public void onRenderWorld(RenderWorldEvent event) {
        if (trail.size() < 2) return;
        MatrixStack ms = event.getMatrixStack();
        Vec3d cam     = mc.gameRenderer.getCamera().getPos();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.lineWidth(width.getFloatValue());

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.TRIANGLE_STRIP,
                                        VertexFormats.POSITION_COLOR);
        Matrix4f mat = ms.peek().getPositionMatrix();

        Vec3d[] prev = null;
        int i = 0;
        int total = trail.size();
        for (Vec3d[] seg : trail) {
            float t     = 1f - (float) i / total;
            float alpha = t * 0.85f;
            int   argb  = rainbow.getValue()
                ? rainbowColor(i * 20L, alpha)
                : withAlpha(color.getARGB(), alpha);
            float r = ((argb >> 16) & 0xFF) / 255f;
            float g = ((argb >>  8) & 0xFF) / 255f;
            float b = ( argb        & 0xFF) / 255f;
            float a = ((argb >> 24) & 0xFF) / 255f;

            Vec3d tip  = seg[0].subtract(cam);
            Vec3d base = seg[1].subtract(cam);
            buf.vertex(mat, (float) tip.x,  (float) tip.y,  (float) tip.z).color(r, g, b, a);
            buf.vertex(mat, (float) base.x, (float) base.y, (float) base.z).color(r, g, b, 0f);
            i++;
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());

        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    private int rainbowColor(long offset, float alpha) {
        long t = (System.currentTimeMillis() + offset) % 2000;
        int rgb = Color.HSBtoRGB(t / 2000f, 0.8f, 1.0f);
        int a = (int)(alpha * 255);
        return (a << 24) | (rgb & 0x00FFFFFF);
    }

    private int withAlpha(int color, float alpha) {
        return (color & 0x00FFFFFF) | ((int)(alpha * 255) << 24);
    }
}

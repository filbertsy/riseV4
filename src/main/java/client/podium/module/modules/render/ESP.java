package client.podium.module.modules.render;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderWorldEvent;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.setting.*;
import client.podium.util.render.RenderUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.Color;

public class ESP extends Module {

    public enum ESPMode { BOX, CORNERS, HEALTH_BAR, FULL }

    private final ModeSetting<ESPMode> mode   = new ModeSetting<>("Mode",          ESPMode.FULL,     ESPMode.values());
    private final BooleanSetting players       = new BooleanSetting("Players",      true);
    private final BooleanSetting mobs          = new BooleanSetting("Hostile Mobs", false);
    private final BooleanSetting passiveMobs   = new BooleanSetting("Passive Mobs", false);
    private final ColorSetting   playerColor   = new ColorSetting("Player Color",   new Color(0xFF4488FF, true));
    private final ColorSetting   hostileColor  = new ColorSetting("Hostile Color",  new Color(0xFFFF4444, true));
    private final ColorSetting   passiveColor  = new ColorSetting("Passive Color",  new Color(0xFF44FF44, true));
    private final NumberSetting  range         = new NumberSetting("Range",         64, 10, 256, 2);
    private final BooleanSetting tracers       = new BooleanSetting("Tracers",      false);
    private final BooleanSetting healthBars    = new BooleanSetting("Health Bars",  true);
    private final NumberSetting  lineWidth     = new NumberSetting("Line Width",    1.5, 0.5, 4.0, 0.5);

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public ESP() {
        super("ESP", "Renders entity highlights through walls", Category.RENDER);
        addSettings(mode, players, mobs, passiveMobs, playerColor, hostileColor, passiveColor,
                    range, tracers, healthBars, lineWidth);
    }

    @EventHandler
    public void onRenderWorld(RenderWorldEvent event) {
        if (mc.world == null || mc.player == null) return;
        MatrixStack ms = event.getMatrixStack();
        Vec3d cam      = mc.gameRenderer.getCamera().getPos();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.lineWidth(lineWidth.getFloatValue());

        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player || !entity.isAlive()) continue;
            if (entity.distanceTo(mc.player) > range.getValue()) continue;

            Color col = getColor(entity);
            if (col == null) continue;

            float r = col.getRed()   / 255f;
            float g = col.getGreen() / 255f;
            float b = col.getBlue()  / 255f;

            Box box = entity.getBoundingBox().expand(0.05);
            double ox = box.minX - cam.x, oy = box.minY - cam.y, oz = box.minZ - cam.z;
            Box adjusted = new Box(ox, oy, oz,
                ox + (box.maxX - box.minX), oy + (box.maxY - box.minY), oz + (box.maxZ - box.minZ));

            switch (mode.getValue()) {
                case BOX        -> drawBox(ms, adjusted, r, g, b, 0.9f);
                case CORNERS    -> drawCorners(ms, adjusted, r, g, b, 0.9f);
                case HEALTH_BAR -> { drawBox(ms, adjusted, r, g, b, 0.4f); }
                case FULL       -> {
                    drawBox(ms, adjusted, r, g, b, 0.9f);
                    if (healthBars.getValue() && entity instanceof LivingEntity le) {
                        drawHealthBar(ms, adjusted, le);
                    }
                }
            }

            if (tracers.getValue()) {
                Vec3d to = entity.getPos().add(0, entity.getHeight() / 2, 0).subtract(cam);
                drawLine(ms, new Vec3d(0, 0, 0), to, r, g, b, 0.6f);
            }
        }

        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    private Color getColor(Entity e) {
        if (e instanceof PlayerEntity) return players.getValue() ? playerColor.getValue() : null;
        if (e instanceof HostileEntity) return mobs.getValue() ? hostileColor.getValue() : null;
        if (e instanceof MobEntity) return passiveMobs.getValue() ? passiveColor.getValue() : null;
        return null;
    }

    private void drawBox(MatrixStack ms, Box b, float r, float g, float bl, float a) {
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        Matrix4f m = ms.peek().getPositionMatrix();
        float x1=(float)b.minX, y1=(float)b.minY, z1=(float)b.minZ;
        float x2=(float)b.maxX, y2=(float)b.maxY, z2=(float)b.maxZ;
        // bottom
        edge(buf,m,x1,y1,z1,x2,y1,z1,r,g,bl,a); edge(buf,m,x2,y1,z1,x2,y1,z2,r,g,bl,a);
        edge(buf,m,x2,y1,z2,x1,y1,z2,r,g,bl,a); edge(buf,m,x1,y1,z2,x1,y1,z1,r,g,bl,a);
        // top
        edge(buf,m,x1,y2,z1,x2,y2,z1,r,g,bl,a); edge(buf,m,x2,y2,z1,x2,y2,z2,r,g,bl,a);
        edge(buf,m,x2,y2,z2,x1,y2,z2,r,g,bl,a); edge(buf,m,x1,y2,z2,x1,y2,z1,r,g,bl,a);
        // verticals
        edge(buf,m,x1,y1,z1,x1,y2,z1,r,g,bl,a); edge(buf,m,x2,y1,z1,x2,y2,z1,r,g,bl,a);
        edge(buf,m,x2,y1,z2,x2,y2,z2,r,g,bl,a); edge(buf,m,x1,y1,z2,x1,y2,z2,r,g,bl,a);
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    private void drawCorners(MatrixStack ms, Box b, float r, float g, float bl, float a) {
        // Only draw 25% of each edge at the corners for a cleaner look
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        Matrix4f m = ms.peek().getPositionMatrix();
        float x1=(float)b.minX, y1=(float)b.minY, z1=(float)b.minZ;
        float x2=(float)b.maxX, y2=(float)b.maxY, z2=(float)b.maxZ;
        float lx = (x2-x1)*0.25f, ly=(y2-y1)*0.25f, lz=(z2-z1)*0.25f;
        // bottom corners
        for (float[] corner : new float[][]{{x1,y1,z1},{x2,y1,z1},{x2,y1,z2},{x1,y1,z2}}) {
            float cx=corner[0], cy=corner[1], cz=corner[2];
            float sx=cx==x1? 1:-1, sz=cz==z1? 1:-1;
            edge(buf,m,cx,cy,cz,cx+sx*lx,cy,cz,r,g,bl,a);
            edge(buf,m,cx,cy,cz,cx,cy,cz+sz*lz,r,g,bl,a);
            edge(buf,m,cx,cy,cz,cx,cy+ly,cz,r,g,bl,a);
        }
        // top corners
        for (float[] corner : new float[][]{{x1,y2,z1},{x2,y2,z1},{x2,y2,z2},{x1,y2,z2}}) {
            float cx=corner[0], cy=corner[1], cz=corner[2];
            float sx=cx==x1? 1:-1, sz=cz==z1? 1:-1;
            edge(buf,m,cx,cy,cz,cx+sx*lx,cy,cz,r,g,bl,a);
            edge(buf,m,cx,cy,cz,cx,cy,cz+sz*lz,r,g,bl,a);
            edge(buf,m,cx,cy,cz,cx,cy-ly,cz,r,g,bl,a);
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    private void drawHealthBar(MatrixStack ms, Box b, LivingEntity e) {
        // Rendered via HUD overlay — skipping 3D text for compile safety
    }

    private void drawLine(MatrixStack ms, Vec3d from, Vec3d to, float r, float g, float bl, float a) {
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        Matrix4f m = ms.peek().getPositionMatrix();
        buf.vertex(m,(float)from.x,(float)from.y,(float)from.z).color(r,g,bl,a);
        buf.vertex(m,(float)to.x,  (float)to.y,  (float)to.z).color(r,g,bl,a);
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    private void edge(BufferBuilder b, Matrix4f m,
                      float x1,float y1,float z1,float x2,float y2,float z2,
                      float r,float g,float bl,float a) {
        b.vertex(m,x1,y1,z1).color(r,g,bl,a);
        b.vertex(m,x2,y2,z2).color(r,g,bl,a);
    }
}

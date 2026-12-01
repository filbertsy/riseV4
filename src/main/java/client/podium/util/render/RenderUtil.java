package client.podium.util.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.Color;
import java.util.List;

public class RenderUtil {

    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public record Line(Vec3d from, Vec3d to, float r, float g, float b, float a) {}

    public static void fillRect(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + h, color);
    }

    public static void fillRoundedRect(DrawContext ctx, int x, int y, int w, int h, int radius, int color) {
        ctx.fill(x + radius, y, x + w - radius, y + h, color);
        ctx.fill(x, y + radius, x + radius, y + h - radius, color);
        ctx.fill(x + w - radius, y + radius, x + w, y + h - radius, color);
        fillCircleQuadrant(ctx, x + radius, y + radius, radius, 0, color);
        fillCircleQuadrant(ctx, x + w - radius, y + radius, radius, 1, color);
        fillCircleQuadrant(ctx, x + w - radius, y + h - radius, radius, 2, color);
        fillCircleQuadrant(ctx, x + radius, y + h - radius, radius, 3, color);
    }

    private static void fillCircleQuadrant(DrawContext ctx, int cx, int cy, int r, int quadrant, int color) {
        for (int px = 0; px <= r; px++) for (int py = 0; py <= r; py++) {
            if (px * px + py * py <= r * r) {
                int dx = quadrant == 0 || quadrant == 3 ? -px : px;
                int dy = quadrant == 0 || quadrant == 1 ? -py : py;
                ctx.fill(cx + dx, cy + dy, cx + dx + 1, cy + dy + 1, color);
            }
        }
    }

    public static void drawOutline(DrawContext ctx, int x, int y, int w, int h, int thickness, int color) {
        ctx.fill(x, y, x + w, y + thickness, color);
        ctx.fill(x, y + h - thickness, x + w, y + h, color);
        ctx.fill(x, y, x + thickness, y + h, color);
        ctx.fill(x + w - thickness, y, x + w, y + h, color);
    }

    public static void drawGradientRect(DrawContext ctx, int x, int y, int w, int h, int colorTop, int colorBottom) {
        ctx.fillGradient(x, y, x + w, y + h, colorTop, colorBottom);
    }

    public static int withAlpha(int color, int alpha) { return (color & 0x00FFFFFF) | (alpha << 24); }
    public static int withAlpha(Color color, int alpha) { return (color.getRGB() & 0x00FFFFFF) | (alpha << 24); }
    public static int multiplyAlpha(int color, float factor) {
        int a = (int)(((color >> 24) & 0xFF) * factor);
        return (color & 0x00FFFFFF) | (a << 24);
    }

    public static int lerpColor(int c1, int c2, float t) {
        int r1=(c1>>16)&255, g1=(c1>>8)&255, b1=c1&255, a1=(c1>>>24)&255;
        int r2=(c2>>16)&255, g2=(c2>>8)&255, b2=c2&255, a2=(c2>>>24)&255;
        return ((int)(a1+(a2-a1)*t)<<24) | ((int)(r1+(r2-r1)*t)<<16)
            | ((int)(g1+(g2-g1)*t)<<8) | (int)(b1+(b2-b1)*t);
    }

    public static void drawBox(MatrixStack matrices, Box box, float r, float g, float b, float a) {
        drawBox(matrices, box, r, g, b, a, 1.5F);
    }

    public static void drawBox(MatrixStack matrices, Box box, float r, float g, float b, float a, float width) {
        if (matrices == null || box == null || mc.gameRenderer == null) return;
        Vec3d camera = mc.gameRenderer.getCamera().getPos();
        Box relative = box.offset(-camera.x, -camera.y, -camera.z);
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        beginOverlayLines(width);
        try {
            BufferBuilder buffer = Tessellator.getInstance().begin(
                VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR
            );
            drawBoxEdges(buffer, matrix, relative, r, g, b, a);
            BufferRenderer.drawWithGlobalProgram(buffer.end());
        } finally {
            endOverlayLines();
        }
    }

    private static void drawBoxEdges(BufferBuilder buffer, Matrix4f matrix, Box box,
                                     float r, float g, float b, float a) {
        float x1=(float)box.minX, y1=(float)box.minY, z1=(float)box.minZ;
        float x2=(float)box.maxX, y2=(float)box.maxY, z2=(float)box.maxZ;
        line(buffer,matrix,x1,y1,z1,x2,y1,z1,r,g,b,a); line(buffer,matrix,x2,y1,z1,x2,y1,z2,r,g,b,a);
        line(buffer,matrix,x2,y1,z2,x1,y1,z2,r,g,b,a); line(buffer,matrix,x1,y1,z2,x1,y1,z1,r,g,b,a);
        line(buffer,matrix,x1,y2,z1,x2,y2,z1,r,g,b,a); line(buffer,matrix,x2,y2,z1,x2,y2,z2,r,g,b,a);
        line(buffer,matrix,x2,y2,z2,x1,y2,z2,r,g,b,a); line(buffer,matrix,x1,y2,z2,x1,y2,z1,r,g,b,a);
        line(buffer,matrix,x1,y1,z1,x1,y2,z1,r,g,b,a); line(buffer,matrix,x2,y1,z1,x2,y2,z1,r,g,b,a);
        line(buffer,matrix,x2,y1,z2,x2,y2,z2,r,g,b,a); line(buffer,matrix,x1,y1,z2,x1,y2,z2,r,g,b,a);
    }

    private static void line(BufferBuilder buffer, Matrix4f matrix,
                             float x1,float y1,float z1,float x2,float y2,float z2,
                             float r,float g,float b,float a) {
        buffer.vertex(matrix,x1,y1,z1).color(r,g,b,a);
        buffer.vertex(matrix,x2,y2,z2).color(r,g,b,a);
    }

    public static void drawLine(MatrixStack matrices, Vec3d from, Vec3d to,
                                float r, float g, float b, float a) {
        drawLines(matrices, List.of(new Line(from, to, r, g, b, a)));
    }

    public static void drawLines(MatrixStack matrices, List<Line> lines) {
        if (matrices == null || lines == null || lines.isEmpty() || mc.gameRenderer == null) return;
        Vec3d camera = mc.gameRenderer.getCamera().getPos();
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        beginOverlayLines(1.5F);
        try {
            BufferBuilder buffer = Tessellator.getInstance().begin(
                VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR
            );
            for (Line line : lines) {
                if (line == null || line.from() == null || line.to() == null) continue;
                Vec3d from = line.from().subtract(camera);
                Vec3d to = line.to().subtract(camera);
                buffer.vertex(matrix,(float)from.x,(float)from.y,(float)from.z)
                    .color(line.r(),line.g(),line.b(),line.a());
                buffer.vertex(matrix,(float)to.x,(float)to.y,(float)to.z)
                    .color(line.r(),line.g(),line.b(),line.a());
            }
            BufferRenderer.drawWithGlobalProgram(buffer.end());
        } finally {
            endOverlayLines();
        }
    }

    private static void beginOverlayLines(float width) {
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.lineWidth(Math.max(1.0F, width));
    }

    private static void endOverlayLines() {
        RenderSystem.lineWidth(1.0F);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    public static int[] argbToFloatArray(int argb) {
        return new int[]{(argb>>>24)&255,(argb>>16)&255,(argb>>8)&255,argb&255};
    }

    public static float[] argbToRGBA(int argb) {
        return new float[]{((argb>>16)&255)/255f,((argb>>8)&255)/255f,(argb&255)/255f,((argb>>>24)&255)/255f};
    }
}

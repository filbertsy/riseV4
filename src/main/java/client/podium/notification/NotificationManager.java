package client.podium.notification;

import client.podium.event.EventHandler;
import client.podium.event.events.RenderHudEvent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;

public class NotificationManager {

    private record Notification(String title, String message, long created,
                                long duration, int color) {}

    private final Deque<Notification> queue = new ArrayDeque<>();
    private final MinecraftClient mc = MinecraftClient.getInstance();

    public void push(String title, String message, int color) {
        queue.addFirst(new Notification(title, message, System.currentTimeMillis(), 2500, color));
        while (queue.size() > 5) queue.removeLast();
    }

    public void pushModule(String name, boolean on) {
        int col = on ? 0xFF55DD55 : 0xFFDD5555;
        push(on ? "Enabled" : "Disabled", name, col);
    }

    @EventHandler
    public void onRenderHud(RenderHudEvent event) {
        if (mc == null) return;
        DrawContext ctx   = event.getContext();
        int sw            = mc.getWindow().getScaledWidth();
        int notifW        = 160;
        int x             = sw - notifW - 6;
        int y             = mc.getWindow().getScaledHeight() - 12;
        long now          = System.currentTimeMillis();

        Iterator<Notification> it = queue.iterator();
        while (it.hasNext()) {
            Notification n = it.next();
            long elapsed   = now - n.created();
            if (elapsed > n.duration()) { it.remove(); continue; }

            float progress = (float) elapsed / n.duration();
            float alpha;
            if (progress < 0.1f)      alpha = progress / 0.1f;
            else if (progress > 0.8f) alpha = 1f - (progress - 0.8f) / 0.2f;
            else                      alpha = 1f;

            int a   = (int)(alpha * 220);
            int bg  = (a << 24) | 0x0C0C18;
            int bar = (a << 24) | (n.color() & 0x00FFFFFF);

            int h   = 24, py = y - h - 2;
            ctx.fill(x,     py, x + notifW, py + h, bg);
            ctx.fill(x,     py, x + 2,      py + h, bar);
            // Fill bar based on time remaining
            float rem = 1f - progress;
            ctx.fill(x + 2, py + h - 2, x + 2 + (int)((notifW - 2) * rem), py + h, bar);

            if (mc.textRenderer != null) {
                int ta = (int)(alpha * 255);
                ctx.drawTextWithShadow(mc.textRenderer, n.title(),
                        x + 7, py + 4, (ta << 24) | (n.color() & 0x00FFFFFF));
                ctx.drawTextWithShadow(mc.textRenderer, n.message(),
                        x + 7, py + 13, (ta << 24) | 0xAAAAAA);
            }
            y = py;
        }
    }
}

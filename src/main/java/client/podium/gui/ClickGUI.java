package client.podium.gui;

import client.podium.PodiumClient;
import client.podium.module.Category;
import client.podium.module.Module;
import client.podium.module.ModuleManager;
import client.podium.setting.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.*;

public class ClickGUI extends Screen {

    // ── Palette ───────────────────────────────────────────────────────────────
    private static final int BG          = 0xF0070711;
    private static final int PANEL_BG    = 0xF00C0C1A;
    private static final int ROW_BG      = 0xFF0F0F1E;
    private static final int ROW_HOVER   = 0xFF181828;
    private static final int HEADER_BG   = 0xFF0A0A18;
    private static final int TRACK_OFF   = 0xFF2A2A3A;
    private static final int SET_BG      = 0xFF0A0A16;
    private static final int TEXT_ON     = 0xFFEEEEFF;
    private static final int TEXT_DIM    = 0xFF7777AA;
    private static final int TEXT_TINY   = 0xFF555577;

    // ── Layout ────────────────────────────────────────────────────────────────
    private static final int PANEL_W   = 490;
    private static final int HEADER_H  = 24;
    private static final int ROW_H     = 19;
    private static final int SET_H     = 20;
    private static final int SLIDER_H  = 28;
    private static final int MODE_H    = 28;
    private static final int GAP       = 6;
    private static final int START_X   = 0;
    private static final int START_Y   = 50;
    private static final int TAB_H     = 22;

    // ── State ─────────────────────────────────────────────────────────────────
    public static class PanelState {
        public int x, y;
        public final Set<Module> expanded = new HashSet<>();
    }

    private final Map<Category, PanelState> panels = new LinkedHashMap<>();
    private String search = "";
    private boolean searchFocused = false;
    private Category activeCategory = Category.values()[0];
    private int scrollOffset = 0;

    // Drag
    private PanelState dragPanel;
    private int dragOffX, dragOffY;
    private NumberSetting dragSlider;
    private int dragSliderX, dragSliderW;

    // Animations — toggle knob position per module (0.0 = off, 1.0 = on)
    private final Map<Module, Float> toggleAnim = new WeakHashMap<>();
    // Per-panel vertical open animation
    private final Map<Category, Float> panelAnim = new WeakHashMap<>();
    // Global GUI open animation
    private float openAnim = 0f;
    private long lastMs = System.currentTimeMillis();

    public ClickGUI() {
        super(Text.literal("Podium"));
        Category[] cats = Category.values();
        for (Category cat : cats) {
            PanelState s = new PanelState();
            s.x = -1;
            s.y = -1;
            panels.put(cat, s);
        }
    }

    public Map<Category, PanelState> getPanels() { return panels; }

    @Override public void renderBackground(DrawContext ctx, int mx, int my, float delta) {}
    @Override public boolean shouldPause() { return false; }

    // ── Render ────────────────────────────────────────────────────────────────

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        long now = System.currentTimeMillis();
        float dt = Math.min((now - lastMs) / 1000f, 0.1f);
        lastMs = now;

        openAnim = lerp(openAnim, 1f, dt * 10f);

        // Subtle dim behind one compact floating window.
        ctx.fill(0, 0, width, height, colorAlpha(0xFF05070C, (int)(openAnim * 0x88)));

        drawSearch(ctx, mx, my);

        ModuleManager mm = PodiumClient.get().getModuleManager();
        PanelState st = panels.get(activeCategory);
        if (st.x < 0) st.x = (width - PANEL_W) / 2;
        if (st.y < 0) st.y = START_Y;
        int boxX = st.x;
        drawCategoryTabs(ctx, mx, my, boxX, st.y - TAB_H - 1);
        drawPanel(ctx, mx, my, dt, activeCategory, st,
                  mm.getModules(activeCategory), activeCategory.ordinal());

        super.render(ctx, mx, my, delta);
    }

    private void drawSearch(DrawContext ctx, int mx, int my) {
        int w = 190, h = 18;
        int x = width / 2 - w / 2, y = 5;
        int border = searchFocused ? 0xFF8866FF : 0xFF2A2A44;
        ctx.fill(x - 1, y - 1, x + w + 1, y + h + 1, border);
        ctx.fill(x, y, x + w, y + h, 0xFF0D111A);
        String txt = search.isEmpty() ? "search..." : search + (searchFocused ? "|" : "");
        int col = search.isEmpty() ? TEXT_TINY : TEXT_ON;
        ctx.drawTextWithShadow(textRenderer, txt, x + 7, y + 5, col);
    }

    private void drawCategoryTabs(DrawContext ctx, int mx, int my, int x, int y) {
        Category[] cats = Category.values();
        int tabW = PANEL_W / cats.length;
        for (int i = 0; i < cats.length; i++) {
            Category cat = cats[i];
            int tx = x + i * tabW;
            boolean selected = cat == activeCategory;
            int accent = cat.getColor().getRGB() | 0xFF000000;
            boolean hovered = mx >= tx && mx < tx + tabW && my >= y && my < y + TAB_H;
            ctx.fill(tx, y, tx + tabW - 2, y + TAB_H, selected ? 0xFF171D2A : (hovered ? 0xFF111722 : 0xFF0A0E15));
            if (selected) ctx.fill(tx, y + TAB_H - 2, tx + tabW - 2, y + TAB_H, accent);
            String label = cat.getDisplayName().toUpperCase();
            int maxWidth = tabW - 8;
            while (textRenderer.getWidth(label) > maxWidth && label.length() > 3)
                label = label.substring(0, label.length() - 1);
            int lx = tx + (tabW - textRenderer.getWidth(label)) / 2;
            ctx.drawTextWithShadow(textRenderer, label, lx, y + 7, selected ? TEXT_ON : TEXT_DIM);
        }
    }

    private List<Module> visible(List<Module> mods) {
        if (search.isEmpty()) return mods;
        String q = search.toLowerCase();
        return mods.stream().filter(m -> m.getName().toLowerCase().contains(q)
                || m.getDescription().toLowerCase().contains(q)).toList();
    }

    private void drawPanel(DrawContext ctx, int mx, int my, float dt,
                           Category cat, PanelState st, List<Module> all, int catIdx) {
        // Per-panel open animation
        float pa = panelAnim.getOrDefault(cat, 0f);
        pa = lerp(pa, 1f, dt * 12f);
        panelAnim.put(cat, pa);

        List<Module> vis = visible(all);
        int accent = cat.getColor().getRGB() | 0xFF000000;
        int px = st.x;
        int py = st.y + (int)((1f - easeOut(pa)) * -18);

        int fullPanelH = computeHeight(st, vis);
        int panelH = Math.min(fullPanelH, Math.max(HEADER_H + ROW_H, height - py - 10));
        int maxScroll = Math.max(0, fullPanelH - panelH);
        scrollOffset = Math.max(0, Math.min(scrollOffset, maxScroll));

        // Shadow
        ctx.fill(px + 2, py + 2, px + PANEL_W + 2, py + panelH + 2, 0x44000000);
        ctx.fill(px + 1, py + 1, px + PANEL_W + 1, py + panelH + 1, 0x22000000);
        // Panel body
        ctx.fill(px, py, px + PANEL_W, py + panelH, PANEL_BG);
        // Top accent bar
        ctx.fill(px, py, px + PANEL_W, py + 2, accent);

        // Header
        ctx.fill(px, py + 2, px + PANEL_W, py + HEADER_H, HEADER_BG);
        String num = String.format("%02d", catIdx + 1);
        ctx.drawTextWithShadow(textRenderer, num, px + 6, py + 8, withAlpha(accent, 0xAA));
        ctx.drawTextWithShadow(textRenderer, " · " + cat.getDisplayName().toUpperCase(),
                               px + 6 + textRenderer.getWidth(num), py + 8, accent);
        long enabled = all.stream().filter(Module::isEnabled).count();
        String badge = enabled + "/" + all.size();
        int bw = textRenderer.getWidth(badge) + 6;
        int bx = px + PANEL_W - bw - 18;
        ctx.fill(bx - 2, py + 6, bx + bw, py + HEADER_H - 6, withAlpha(accent, 0x33));
        ctx.drawTextWithShadow(textRenderer, badge, bx, py + 8, withAlpha(accent, 0xCC));
        // Chevron
        ctx.drawTextWithShadow(textRenderer, "v", px + PANEL_W - 12, py + 8, TEXT_TINY);
        // Header separator
        ctx.fill(px, py + HEADER_H - 1, px + PANEL_W, py + HEADER_H, withAlpha(accent, 0x44));

        ctx.enableScissor(px, py + HEADER_H, px + PANEL_W, py + panelH - 1);
        int y = py + HEADER_H - scrollOffset;
        for (Module m : vis) {
            y = drawModule(ctx, mx, my, dt, st, px, y, m, accent);
        }
        ctx.disableScissor();
        // Bottom border
        ctx.fill(px, py + panelH - 1, px + PANEL_W, py + panelH, withAlpha(accent, 0x33));
    }

    private int drawModule(DrawContext ctx, int mx, int my, float dt,
                           PanelState st, int px, int y, Module m, int accent) {
        boolean hovered = mx >= px && mx < px + PANEL_W && my >= y && my < y + ROW_H;
        ctx.fill(px, y, px + PANEL_W, y + ROW_H, hovered ? ROW_HOVER : ROW_BG);
        // Left accent sliver when enabled
        if (m.isEnabled()) ctx.fill(px, y, px + 2, y + ROW_H, accent);

        // Name
        int nameCol = m.isEnabled() ? TEXT_ON : TEXT_DIM;
        ctx.drawTextWithShadow(textRenderer, m.getName(), px + 8, y + 6, nameCol);

        // Expand arrow
        boolean expanded = st.expanded.contains(m);
        ctx.drawTextWithShadow(textRenderer, expanded ? "^" : ">",
                               px + PANEL_W - 36, y + 6, TEXT_TINY);

        // Animated toggle
        float ta = toggleAnim.getOrDefault(m, m.isEnabled() ? 1f : 0f);
        float target = m.isEnabled() ? 1f : 0f;
        ta = lerp(ta, target, dt * 12f);
        toggleAnim.put(m, ta);
        drawAnimatedToggle(ctx, px + PANEL_W - 28, y + 5, ta, accent);

        y += ROW_H;
        if (expanded) {
            for (Setting<?> s : m.getSettings()) {
                if (!s.isVisible()) continue;
                y = drawSetting(ctx, px, y, s, accent);
            }
            // Keybind row
            ctx.fill(px, y, px + PANEL_W, y + SET_H, SET_BG);
            ctx.fill(px, y, px + 1, y + SET_H, withAlpha(accent, 0x66));
            ctx.drawTextWithShadow(textRenderer, "bind", px + 8, y + 6, TEXT_TINY);
            String kn = "[" + m.keybind.getKeyName() + "]";
            ctx.drawTextWithShadow(textRenderer, kn,
                                   px + PANEL_W - textRenderer.getWidth(kn) - 6, y + 6, TEXT_DIM);
            y += SET_H;
            ctx.fill(px, y, px + PANEL_W, y + 1, withAlpha(accent, 0x22));
        }
        return y;
    }

    private void drawAnimatedToggle(DrawContext ctx, int x, int y, float t, int accent) {
        // Track
        int trackColor = blendColor(TRACK_OFF, accent, t);
        ctx.fill(x, y, x + 22, y + 10, trackColor);
        // Knob position lerped
        int kx = x + 2 + (int)(t * 10);
        // Knob shadow
        ctx.fill(kx + 1, y + 2, kx + 9, y + 10, 0x44000000);
        // Knob
        ctx.fill(kx, y + 1, kx + 8, y + 9, 0xFFEEEEFF);
    }

    private int drawSetting(DrawContext ctx, int px, int y, Setting<?> s, int accent) {
        if (s instanceof BooleanSetting bs) {
            ctx.fill(px, y, px + PANEL_W, y + SET_H, SET_BG);
            ctx.fill(px, y, px + 1, y + SET_H, withAlpha(accent, 0x66));
            ctx.drawTextWithShadow(textRenderer, bs.getName(), px + 8, y + 6, TEXT_DIM);
            // small square toggle
            int sq = bs.getValue() ? accent : TRACK_OFF;
            ctx.fill(px + PANEL_W - 18, y + 5, px + PANEL_W - 8, y + 15, sq);
            if (bs.getValue()) {
                ctx.drawTextWithShadow(textRenderer, "x",
                        px + PANEL_W - 16, y + 5, 0xFFFFFFFF);
            }
            return y + SET_H;
        }
        if (s instanceof NumberSetting ns) {
            ctx.fill(px, y, px + PANEL_W, y + SLIDER_H, SET_BG);
            ctx.fill(px, y, px + 1, y + SLIDER_H, withAlpha(accent, 0x66));
            ctx.drawTextWithShadow(textRenderer, ns.getName(), px + 8, y + 4, TEXT_DIM);
            String val = ns.format();
            ctx.drawTextWithShadow(textRenderer, val,
                    px + PANEL_W - textRenderer.getWidth(val) - 6, y + 4, TEXT_ON);
            int bx = px + 8, bw = PANEL_W - 16, by = y + 18, bh = 3;
            double ratio = (ns.getValue() - ns.getMin()) / (ns.getMax() - ns.getMin());
            ratio = Math.max(0, Math.min(1, ratio));
            int fill = (int)(bw * ratio);
            ctx.fill(bx, by, bx + bw, by + bh, TRACK_OFF);
            ctx.fill(bx, by, bx + fill, by + bh, accent);
            int hx = bx + fill - 3;
            ctx.fill(hx + 1, by - 2, hx + 7, by + bh + 2, 0x44000000); // knob shadow
            ctx.fill(hx, by - 3, hx + 6, by + bh + 3, 0xFFDDDDFF);    // knob
            return y + SLIDER_H;
        }
        if (s instanceof ModeSetting<?> ms) {
            ctx.fill(px, y, px + PANEL_W, y + MODE_H, SET_BG);
            ctx.fill(px, y, px + 1, y + MODE_H, withAlpha(accent, 0x66));
            ctx.drawTextWithShadow(textRenderer, ms.getName(), px + 8, y + 4, TEXT_DIM);
            Object[] vals = ms.getValues();
            int sw = (PANEL_W - 16) / Math.max(1, vals.length);
            int by = y + 14;
            for (int i = 0; i < vals.length; i++) {
                int sx = px + 8 + i * sw;
                boolean sel = vals[i] == ms.getValue();
                ctx.fill(sx, by, sx + sw - 2, by + 10, sel ? accent : TRACK_OFF);
                String lbl = vals[i].toString().toLowerCase();
                int lx = sx + (sw - 2 - textRenderer.getWidth(lbl)) / 2;
                ctx.drawTextWithShadow(textRenderer, lbl, lx, by + 2,
                        sel ? 0xFFFFFFFF : TEXT_DIM);
            }
            return y + MODE_H;
        }
        if (s instanceof ColorSetting cs) {
            ctx.fill(px, y, px + PANEL_W, y + SET_H, SET_BG);
            ctx.fill(px, y, px + 1, y + SET_H, withAlpha(accent, 0x66));
            ctx.drawTextWithShadow(textRenderer, cs.getName(), px + 8, y + 6, TEXT_DIM);
            ctx.fill(px + PANEL_W - 24, y + 4, px + PANEL_W - 8, y + 16, cs.getARGB());
            ctx.fill(px + PANEL_W - 25, y + 3, px + PANEL_W - 7, y + 17, 0xFF555566);
            ctx.fill(px + PANEL_W - 24, y + 4, px + PANEL_W - 8, y + 16, cs.getARGB());
            return y + SET_H;
        }
        if (s instanceof StringSetting ss) {
            ctx.fill(px, y, px + PANEL_W, y + SET_H, SET_BG);
            ctx.fill(px, y, px + 1, y + SET_H, withAlpha(accent, 0x66));
            ctx.drawTextWithShadow(textRenderer, ss.getName(), px + 8, y + 2, TEXT_DIM);
            String v = ss.getValue();
            if (v.length() > 10) v = v.substring(0, 10) + "...";
            ctx.drawTextWithShadow(textRenderer, v, px + 8, y + 11, TEXT_ON);
            return y + SET_H;
        }
        // fallback
        ctx.fill(px, y, px + PANEL_W, y + SET_H, SET_BG);
        ctx.drawTextWithShadow(textRenderer, s.getName() + ": " + s.getValue(),
                               px + 8, y + 6, TEXT_DIM);
        return y + SET_H;
    }

    // ── Hit testing & input ───────────────────────────────────────────────────

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        searchFocused = false;

        // Search bar
        int sw = 190, sx = width / 2 - sw / 2;
        if (mx >= sx && mx < sx + sw && my >= 5 && my < 5 + 18) {
            searchFocused = true;
            return true;
        }

        // Category tabs
        int boxX = panels.get(activeCategory).x;
        int tabW = PANEL_W / Category.values().length;
        int tabsY = st.y - TAB_H - 1;
        if (my >= tabsY && my < tabsY + TAB_H && mx >= boxX && mx < boxX + PANEL_W) {
            int tab = Math.min(Category.values().length - 1, (int)(mx - boxX) / tabW);
            activeCategory = Category.values()[tab];
            scrollOffset = 0;
            return true;
        }

        ModuleManager mm = PodiumClient.get().getModuleManager();
        Category cat = activeCategory;
        PanelState st = panels.get(cat);
        List<Module> vis = visible(mm.getModules(cat));

        int px = st.x, py = st.y;
            // Header drag
            if (mx >= px && mx < px + PANEL_W && my >= py && my < py + HEADER_H) {
                dragPanel = st;
                dragOffX = (int)mx - px;
                dragOffY = (int)my - py;
                return true;
            }
            int y = py + HEADER_H - scrollOffset;
            for (Module m : vis) {
                if (my >= y && my < y + ROW_H && mx >= px && mx < px + PANEL_W) {
                    int toggleX = px + PANEL_W - 28;
                    if (mx >= toggleX && mx < toggleX + 24) {
                        m.toggle();
                    } else {
                        if (st.expanded.contains(m)) st.expanded.remove(m);
                        else st.expanded.add(m);
                    }
                    return true;
                }
                y += ROW_H;
                if (st.expanded.contains(m)) {
                    for (Setting<?> s : m.getSettings()) {
                        if (!s.isVisible()) continue;
                        int sh = settingHeight(s);
                        if (my >= y && my < y + sh && mx >= px && mx < px + PANEL_W) {
                            handleSettingClick(s, px, y, (int)mx, (int)my, button);
                            return true;
                        }
                        y += sh;
                    }
                    y += SET_H; // keybind row
                }
            }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontalAmount, double verticalAmount) {
        PanelState st = panels.get(activeCategory);
        int maxScroll = Math.max(0, computeHeight(st, visible(
                PodiumClient.get().getModuleManager().getModules(activeCategory)))
                - (height - st.y - 10));
        scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset - (int)(verticalAmount * ROW_H * 3)));
        return true;
    }

    @SuppressWarnings({"unchecked","rawtypes"})
    private void handleSettingClick(Setting<?> s, int px, int y, int mx, int my, int button) {
        if (s instanceof BooleanSetting bs) { bs.toggle(); }
        else if (s instanceof ModeSetting ms) {
            if (button == 0) ms.cycle();
            else {
                Object[] v = ms.getValues();
                int idx = java.util.Arrays.asList(v).indexOf(ms.getValue());
                ms.setValue(v[((idx - 1) + v.length) % v.length]);
            }
        } else if (s instanceof NumberSetting ns) {
            int bx = px + 8, bw = PANEL_W - 16;
            dragSlider = ns; dragSliderX = bx; dragSliderW = bw;
            applySlider((double)mx);
        }
    }

    private void applySlider(double mx) {
        if (dragSlider == null) return;
        double r = Math.max(0, Math.min(1, (mx - dragSliderX) / (double)dragSliderW));
        dragSlider.setValue(dragSlider.getMin() + r * (dragSlider.getMax() - dragSlider.getMin()));
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragPanel != null) {
            dragPanel.x = Math.max(0, Math.min(width - PANEL_W, (int)mx - dragOffX));
            dragPanel.y = Math.max(0, Math.min(height - HEADER_H, (int)my - dragOffY));
            return true;
        }
        if (dragSlider != null) { applySlider(mx); return true; }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragPanel = null; dragSlider = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == 256) { close(); return true; }
        if (searchFocused) {
            if (key == 259 && !search.isEmpty()) search = search.substring(0, search.length() - 1);
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (searchFocused && c >= 32) { search += c; return true; }
        return super.charTyped(c, mods);
    }

    // ── Utilities ─────────────────────────────────────────────────────────────

    private int computeHeight(PanelState st, List<Module> vis) {
        int h = HEADER_H;
        for (Module m : vis) {
            h += ROW_H;
            if (st.expanded.contains(m)) {
                for (Setting<?> s : m.getSettings())
                    if (s.isVisible()) h += settingHeight(s);
                h += SET_H; // keybind
                h += 1;     // separator
            }
        }
        return h + 2;
    }

    private int settingHeight(Setting<?> s) {
        if (s instanceof NumberSetting) return SLIDER_H;
        if (s instanceof ModeSetting)   return MODE_H;
        return SET_H;
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * Math.min(1f, t);
    }

    private static float easeOut(float t) {
        return 1f - (1f - t) * (1f - t);
    }

    private static int colorAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }

    private static int blendColor(int c1, int c2, float t) {
        int r1=(c1>>16)&0xFF, g1=(c1>>8)&0xFF, b1=c1&0xFF, a1=(c1>>24)&0xFF;
        int r2=(c2>>16)&0xFF, g2=(c2>>8)&0xFF, b2=c2&0xFF, a2=(c2>>24)&0xFF;
        return ((int)(a1+(a2-a1)*t)<<24)|((int)(r1+(r2-r1)*t)<<16)
              |((int)(g1+(g2-g1)*t)<<8)|(int)(b1+(b2-b1)*t);
    }
}

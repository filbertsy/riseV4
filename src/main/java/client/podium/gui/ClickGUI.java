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
    private static final int BG = 0xE6090D16;
    private static final int WINDOW = 0xFF0D111A;
    private static final int TITLE = 0xFF111722;
    private static final int SIDEBAR = 0xFF0B1019;
    private static final int CARD = 0xFF151C27;
    private static final int CARD_HOVER = 0xFF1A2431;
    private static final int ACCENT = 0xFF31577C;
    private static final int TEXT = 0xFFE5E9EF;
    private static final int MUTED = 0xFF8993A2;
    private static final int BORDER = 0xFF202A37;

    private static final int TITLE_H = 30;
    private static final int TOOLBAR_H = 54;
    private int sideW = 142;
    private static final int ROW_H = 58;

    public static final class PanelState {
        public int x;
        public int y;
    }

    private final Map<Category, PanelState> panels = new EnumMap<>(Category.class);
    public Map<Category, PanelState> getPanels() { return panels; }

    private Category activeCategory;
    private boolean favoritesSelected = true;
    private final Set<Module> favorites = new LinkedHashSet<>();
    private final Set<Module> expanded = new HashSet<>();
    private final Map<Module, Float> toggleAnimation = new WeakHashMap<>();
    private final Map<Module, Float> expandAnimation = new WeakHashMap<>();
    private final Map<Module, Integer> moduleYPositions = new HashMap<>();
    private String search = "";
    private boolean searchFocused;
    private int scrollOffset;
    private int sidebarScrollOffset;

    private int panelX, panelY, panelW, panelH;
    private int listX, listY, listW, listH;

    public ClickGUI() {
        super(Text.literal("RXINV4"));
        activeCategory = Category.COMBAT;
        for (Category category : Category.values()) panels.put(category, new PanelState());
    }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {}
    @Override public boolean shouldPause() { return false; }

    private void calculateBounds() {
        // Fit the actual Minecraft-scaled viewport, including iPad portrait mode.
        panelW = Math.max(280, Math.min(820, width - 20));
        panelH = Math.max(250, Math.min(560, height - 20));
        sideW = Math.min(142, Math.max(104, panelW / 4));
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
        listX = panelX + sideW + 18;
        listY = panelY + TITLE_H + TOOLBAR_H + 38;
        listW = panelW - sideW - 36;
        listH = panelY + panelH - 18 - listY;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        calculateBounds();
        ctx.fill(0, 0, width, height, BG);
        ctx.fill(panelX - 1, panelY - 1, panelX + panelW + 1, panelY + panelH + 1, BORDER);
        ctx.fill(panelX, panelY, panelX + panelW, panelY + panelH, WINDOW);
        drawTitleBar(ctx);
        drawToolbar(ctx, mx, my);
        drawSidebar(ctx, mx, my);
        drawModuleList(ctx, mx, my, delta);
        super.render(ctx, mx, my, delta);
    }

    private void drawTitleBar(DrawContext ctx) {
        ctx.fill(panelX, panelY, panelX + panelW, panelY + TITLE_H, TITLE);
        ctx.drawTextWithShadow(textRenderer, "RXINV4", panelX + 14, panelY + 11, TEXT);
        ctx.drawTextWithShadow(textRenderer, "—", panelX + panelW - 42, panelY + 10, MUTED);
        ctx.drawTextWithShadow(textRenderer, "×", panelX + panelW - 20, panelY + 10, MUTED);
    }

    private void drawToolbar(DrawContext ctx, int mx, int my) {
        int y = panelY + TITLE_H;
        ctx.fill(panelX, y, panelX + panelW, y + TOOLBAR_H, WINDOW);

        boolean compact = panelW < 540;
        drawTopButton(ctx, panelX + 12, y + 8, compact ? 62 : 72, "Home", true, mx, my);
        if (!compact) {
            drawTopButton(ctx, panelX + 92, y + 8, 32, "▣", false, mx, my);
            drawTopButton(ctx, panelX + 132, y + 8, 32, "⌕", false, mx, my);
            drawTopButton(ctx, panelX + 172, y + 8, 32, "</>", false, mx, my);
        }

        int searchY = y + 13;
        int gearX = panelX + panelW - 46;
        int searchX = compact ? panelX + 84 : panelX + 214;
        int searchW = Math.max(64, gearX - searchX - 8);
        ctx.fill(searchX, searchY, searchX + searchW, searchY + 28, 0xFF18212D);
        String placeholder = compact ? "Search" : "Search modules...";
        ctx.drawTextWithShadow(textRenderer, search.isEmpty() ? placeholder : search,
                searchX + 8, searchY + 10, search.isEmpty() ? MUTED : TEXT);
        drawTopButton(ctx, gearX, y + 8, 32, "⚙", false, mx, my);
    }

    private void drawTopButton(DrawContext ctx, int x, int y, int w, String label,
                               boolean selected, int mx, int my) {
        boolean hover = mx >= x && mx < x + w && my >= y && my < y + 38;
        int color = selected ? 0xFF202B39 : hover ? CARD_HOVER : 0xFF141B25;
        ctx.fill(x, y, x + w, y + 38, color);
        ctx.drawTextWithShadow(textRenderer, label,
                x + (w - textRenderer.getWidth(label)) / 2, y + 15,
                selected ? TEXT : MUTED);
    }

    private void drawSidebar(DrawContext ctx, int mx, int my) {
        int top = panelY + TITLE_H + TOOLBAR_H;
        ctx.fill(panelX, top, panelX + sideW, panelY + panelH, SIDEBAR);
        ctx.fill(panelX + sideW - 1, top, panelX + sideW, panelY + panelH, BORDER);

        int footerY = panelY + panelH - 28;
        int clipTop = top + 8;
        int clipBottom = footerY - 6;
        int contentHeight = 16 + 36 * (Category.values().length + 1);
        int viewportHeight = Math.max(0, clipBottom - clipTop);
        sidebarScrollOffset = Math.max(0, Math.min(sidebarScrollOffset,
                Math.max(0, contentHeight - viewportHeight)));

        ctx.enableScissor(panelX, clipTop, panelX + sideW, clipBottom);
        int y = top + 16 - sidebarScrollOffset;
        drawCategory(ctx, mx, my, y, "Favorites", favoritesSelected);
        y += 36;
        for (Category category : Category.values()) {
            drawCategory(ctx, mx, my, y, displayName(category),
                    !favoritesSelected && activeCategory == category);
            y += 36;
        }
        ctx.disableScissor();
        ctx.drawTextWithShadow(textRenderer, "RXINV4 CLIENT",
                panelX + 12, panelY + panelH - 17, 0xFF596575);
    }

    private void drawCategory(DrawContext ctx, int mx, int my, int y, String label, boolean selected) {
        int x = panelX + 10;
        int right = panelX + sideW - 10;
        boolean hover = mx >= x && mx < right && my >= y && my < y + 29;
        if (selected) {
            ctx.fill(x, y, right, y + 29, 0xFF192432);
            ctx.fill(x, y + 6, x + 3, y + 23, ACCENT);
        } else if (hover) {
            ctx.fill(x, y, right, y + 29, 0xFF141D28);
        }
        ctx.drawTextWithShadow(textRenderer, label, x + 12, y + 11, selected ? TEXT : MUTED);
    }

    private String displayName(Category category) {
        return switch (category) {
            case RENDER -> "Visual";
            case MISC -> "Utility";
            default -> category.getDisplayName();
        };
    }

    private List<Module> getVisibleModules() {
        ModuleManager manager = PodiumClient.get().getModuleManager();
        List<Module> source = favoritesSelected
                ? new ArrayList<>(favorites)
                : new ArrayList<>(manager.getModules(activeCategory));
        if (search.isBlank()) return source;
        String query = search.toLowerCase(Locale.ROOT);
        return source.stream().filter(m ->
                m.getName().toLowerCase(Locale.ROOT).contains(query)
                || (m.getDescription() != null
                && m.getDescription().toLowerCase(Locale.ROOT).contains(query))).toList();
    }

    private int settingsHeight(Module module) {
        return (int) module.getSettings().stream().filter(Setting::isVisible).count() * 27 + 8;
    }

    private void drawModuleList(DrawContext ctx, int mx, int my, float delta) {
        List<Module> modules = getVisibleModules();
        String heading = favoritesSelected ? "Favorites" : displayName(activeCategory);
        ctx.drawTextWithShadow(textRenderer, heading, listX, panelY + TITLE_H + TOOLBAR_H + 13, TEXT);
        String count = modules.size() + " modules";
        ctx.drawTextWithShadow(textRenderer, count, listX + listW - textRenderer.getWidth(count),
                panelY + TITLE_H + TOOLBAR_H + 13, MUTED);

        int total = 0;
        for (Module m : modules) {
            float v = expandAnimation.getOrDefault(m, 0f);
            float target = expanded.contains(m) ? 1f : 0f;
            v += (target - v) * Math.min(1f, delta * 14f);
            if (Math.abs(target - v) < 0.015f) v = target;
            expandAnimation.put(m, v);
            total += ROW_H + Math.round(settingsHeight(m) * v);
        }
        scrollOffset = Math.max(0, Math.min(scrollOffset, Math.max(0, total - listH)));
        ctx.enableScissor(listX, listY, listX + listW, listY + listH);
        moduleYPositions.clear();
        int y = listY - scrollOffset;
        for (Module module : modules) {
            moduleYPositions.put(module, y);
            int bottom = y + ROW_H - 5;
            boolean hover = mx >= listX && mx < listX + listW && my >= y && my < bottom;
            ctx.fill(listX, y, listX + listW, bottom, hover ? CARD_HOVER : CARD);
            if (module.isEnabled()) ctx.fill(listX, y + 9, listX + 3, bottom - 9, ACCENT);
            ctx.drawTextWithShadow(textRenderer, iconFor(module), listX + 13, y + 22, module.isEnabled() ? TEXT : MUTED);
            int nameX = listX + 42;
            int textWidth = Math.max(20, listW - 145);
            ctx.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(module.getName(), textWidth),
                    nameX, y + 12, module.isEnabled() ? TEXT : 0xFFB8C0CB);
            String desc = module.getDescription();
            if (desc != null && !desc.isBlank())
                ctx.drawText(textRenderer, textRenderer.trimToWidth(desc, textWidth), nameX, y + 30, MUTED, false);

            ctx.drawTextWithShadow(textRenderer, favorites.contains(module) ? "★" : "",
                    listX + listW - 83, y + 22, 0xFF9B8354);
            ctx.drawTextWithShadow(textRenderer, expanded.contains(module) ? "⌃" : "⋮",
                    listX + listW - 63, y + 22, MUTED);
            float t = toggleAnimation.getOrDefault(module, module.isEnabled() ? 1f : 0f);
            t += ((module.isEnabled() ? 1f : 0f) - t) * Math.min(1f, delta * 12f);
            toggleAnimation.put(module, t);
            drawToggle(ctx, listX + listW - 43, y + 17, t);

            int settingHeight = Math.round(settingsHeight(module) * expandAnimation.getOrDefault(module, 0f));
            if (settingHeight > 0) {
                ctx.enableScissor(listX, bottom, listX + listW, bottom + settingHeight);
                int sy = bottom + 4;
                for (Setting<?> setting : module.getSettings()) {
                    if (!setting.isVisible()) continue;
                    drawSetting(ctx, listX, listX + listW, sy, setting);
                    sy += 27;
                }
                ctx.disableScissor();
            }
            y += ROW_H + settingHeight;
        }
        ctx.disableScissor();
    }

    private String iconFor(Module module) {
        String name = module.getName().toLowerCase(Locale.ROOT);
        if (name.contains("fullbright") || name.contains("brightness")) return "☼";
        if (name.contains("reach") || name.contains("aim")) return "✣";
        if (name.contains("velocity") || name.contains("knockback")) return "⌁";
        if (name.contains("fly") || name.contains("speed")) return "⌁";
        if (name.contains("esp") || name.contains("tracer")) return "◉";
        if (name.contains("blink")) return "⋮";
        return "•";
    }

    private void drawToggle(DrawContext ctx, int x, int y, float t) {
        ctx.fill(x, y, x + 34, y + 18, t > 0.5f ? ACCENT : 0xFF29313D);
        int knobX = x + 2 + Math.round(t * 16);
        ctx.fill(knobX, y + 2, knobX + 14, y + 16, 0xFFE7EAF0);
    }

    private void drawSetting(DrawContext ctx, int left, int right, int y, Setting<?> setting) {
        ctx.fill(left + 1, y, right - 1, y + 25, 0xFF101720);
        ctx.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(setting.getName(),
                Math.max(24, (right - left) / 2)), left + 12, y + 8, MUTED);
        String value = setting instanceof BooleanSetting bs ? (bs.getValue() ? "ON" : "OFF")
                : setting instanceof NumberSetting ns ? ns.format() : String.valueOf(setting.getValue());
        ctx.drawTextWithShadow(textRenderer, value, right - textRenderer.getWidth(value) - 12, y + 8, TEXT);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        calculateBounds();
        if (button == 0 && mx >= panelX + panelW - 48 && mx < panelX + panelW - 14
                && my >= panelY + TITLE_H + 8 && my < panelY + TITLE_H + TOOLBAR_H) return true;

        boolean compact = panelW < 540;
        int gearX = panelX + panelW - 46;
        int searchX = compact ? panelX + 84 : panelX + 214;
        int searchW = Math.max(64, gearX - searchX - 8);
        int searchY = panelY + TITLE_H + 13;
        if (mx >= searchX && mx < searchX + searchW && my >= searchY && my < searchY + 28) {
            searchFocused = true;
            return true;
        }
        searchFocused = false;

        int sideTop = panelY + TITLE_H + TOOLBAR_H + 16;
        int sideClipTop = panelY + TITLE_H + TOOLBAR_H + 8;
        int sideClipBottom = panelY + panelH - 34;
        if (mx >= panelX + 10 && mx < panelX + sideW - 10
                && my >= sideClipTop && my < sideClipBottom) {
            int index = (int)(my - sideTop + sidebarScrollOffset) / 36;
            if (index == 0) {
                favoritesSelected = true;
                scrollOffset = 0;
                return true;
            }
            if (index > 0 && index <= Category.values().length) {
                activeCategory = Category.values()[index - 1];
                favoritesSelected = false;
                scrollOffset = 0;
                return true;
            }
        }

        if (mx >= listX && mx < listX + listW && my >= listY && my < listY + listH) {
            for (Module module : getVisibleModules()) {
                Integer rowY = moduleYPositions.get(module);
                if (rowY == null) continue;
                int rowBottom = rowY + ROW_H - 5;
                if (my >= rowY && my < rowBottom) {
                    int x = (int) mx - listX;
                    if (button == 1 || (x >= listW - 72 && x < listW - 45)) {
                        if (!expanded.add(module)) expanded.remove(module);
                    } else if (x >= listW - 44) module.toggle();
                    else if (x >= listW - 100 && x < listW - 73) {
                        if (!favorites.add(module)) favorites.remove(module);
                    } else module.toggle();
                    return true;
                }
                int sy = rowBottom + 4;
                int visible = 0;
                if (expanded.contains(module) && my >= sy && my < sy + settingsHeight(module)) {
                    int index = ((int) my - sy) / 27;
                    for (Setting<?> setting : module.getSettings()) {
                        if (!setting.isVisible()) continue;
                        if (visible++ != index) continue;
                        if (setting instanceof BooleanSetting bs) bs.toggle();
                        else if (setting instanceof ModeSetting<?> ms) ms.cycle();
                        else if (setting instanceof NumberSetting ns)
                            ns.setValue(ns.getValue() + (button == 0 ? ns.getStep() : -ns.getStep()));
                        return true;
                    }
                }
            }
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontalAmount, double verticalAmount) {
        calculateBounds();
        int sideTop = panelY + TITLE_H + TOOLBAR_H + 8;
        int sideBottom = panelY + panelH - 34;
        if (mx >= panelX && mx < panelX + sideW && my >= sideTop && my < sideBottom) {
            int contentHeight = 16 + 36 * (Category.values().length + 1);
            int viewportHeight = Math.max(0, sideBottom - sideTop - 6);
            int maxSidebarScroll = Math.max(0, contentHeight - viewportHeight);
            sidebarScrollOffset = Math.max(0, Math.min(maxSidebarScroll,
                    sidebarScrollOffset - (int)(verticalAmount * 36 * 2)));
            return true;
        }
        if (mx >= listX && mx <= listX + listW && my >= listY && my <= listY + listH) {
            int maxScroll = Math.max(0, getVisibleModules().stream().mapToInt(m -> ROW_H + (expanded.contains(m) ? settingsHeight(m) : 0)).sum() - listH);
            scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset - (int)(verticalAmount * ROW_H * 2)));
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (key == 256) {
            close();
            return true;
        }
        if (searchFocused) {
            if (key == 259 && !search.isEmpty()) search = search.substring(0, search.length() - 1);
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (searchFocused && chr >= 32) {
            search += chr;
            scrollOffset = 0;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }
}

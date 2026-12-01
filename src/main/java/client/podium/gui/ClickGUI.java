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
    private String search = "";
    private boolean searchFocused;
    private int scrollOffset;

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
        listW = panelW - SIDE_W - 36;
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
        ctx.fill(panelX, top, panelX + SIDE_W, panelY + panelH, SIDEBAR);
        ctx.fill(panelX + SIDE_W - 1, top, panelX + SIDE_W, panelY + panelH, BORDER);

        int y = top + 16;
        drawCategory(ctx, mx, my, y, "Favorites", favoritesSelected);
        y += 36;
        for (Category category : Category.values()) {
            if (y + 30 > panelY + panelH - 24) break;
            drawCategory(ctx, mx, my, y, displayName(category),
                    !favoritesSelected && activeCategory == category);
            y += 36;
        }
        ctx.drawTextWithShadow(textRenderer, "RXINV4 CLIENT",
                panelX + 12, panelY + panelH - 17, 0xFF596575);
    }

    private void drawCategory(DrawContext ctx, int mx, int my, int y, String label, boolean selected) {
        int x = panelX + 10;
        int right = panelX + SIDE_W - 10;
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

    private void drawModuleList(DrawContext ctx, int mx, int my, float delta) {
        List<Module> modules = getVisibleModules();
        String heading = favoritesSelected ? "Favorites" : displayName(activeCategory);
        ctx.drawTextWithShadow(textRenderer, heading, listX, panelY + TITLE_H + TOOLBAR_H + 13, TEXT);
        String count = modules.size() + " modules";
        ctx.drawTextWithShadow(textRenderer, count,
                listX + listW - textRenderer.getWidth(count), panelY + TITLE_H + TOOLBAR_H + 13, MUTED);

        int contentHeight = modules.size() * ROW_H;
        scrollOffset = Math.max(0, Math.min(scrollOffset, Math.max(0, contentHeight - listH)));
        ctx.enableScissor(listX, listY, listX + listW, listY + listH);

        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            int y = listY + i * ROW_H - scrollOffset;
            int rowBottom = y + ROW_H - 5;
            boolean hover = mx >= listX && mx < listX + listW && my >= y && my < rowBottom;
            ctx.fill(listX, y, listX + listW, rowBottom, hover ? CARD_HOVER : CARD);

            if (module.isEnabled()) ctx.fill(listX, y + 9, listX + 3, rowBottom - 9, ACCENT);

            String glyph = iconFor(module);
            ctx.drawTextWithShadow(textRenderer, glyph, listX + 13, y + 22,
                    module.isEnabled() ? TEXT : MUTED);

            int nameX = listX + 42;
            ctx.drawTextWithShadow(textRenderer, module.getName(), nameX, y + 13,
                    module.isEnabled() ? TEXT : 0xFFB8C0CB);
            String description = module.getDescription();
            if (description != null && !description.isBlank()) {
                if (description.length() > 48) description = description.substring(0, 45) + "...";
                ctx.drawText(textRenderer, description, nameX, y + 30, MUTED, false);
            }

            if (favorites.contains(module)) {
                ctx.drawTextWithShadow(textRenderer, "★", listX + listW - 83, y + 22, 0xFF9B8354);
            }
            ctx.drawTextWithShadow(textRenderer, expanded.contains(module) ? "⌃" : "⋮",
                    listX + listW - 63, y + 22, MUTED);

            float current = toggleAnimation.getOrDefault(module, module.isEnabled() ? 1f : 0f);
            float target = module.isEnabled() ? 1f : 0f;
            current += (target - current) * Math.min(1f, delta * 12f);
            toggleAnimation.put(module, current);
            drawToggle(ctx, listX + listW - 43, y + 17, current);

            if (expanded.contains(module)) {
                int settingY = rowBottom;
                for (Setting<?> setting : module.getSettings()) {
                    if (!setting.isVisible()) continue;
                    settingY = drawSetting(ctx, listX, listX + listW, settingY, setting);
                }
            }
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

    private int drawSetting(DrawContext ctx, int left, int right, int y, Setting<?> setting) {
        ctx.fill(left, y, right, y + 24, 0xFF101720);
        ctx.drawTextWithShadow(textRenderer, setting.getName(), left + 12, y + 8, MUTED);
        String value;
        if (setting instanceof BooleanSetting bs) value = bs.getValue() ? "ON" : "OFF";
        else if (setting instanceof NumberSetting ns) value = ns.format();
        else value = String.valueOf(setting.getValue());
        ctx.drawTextWithShadow(textRenderer, value,
                right - textRenderer.getWidth(value) - 12, y + 8, TEXT);
        return y + 24;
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
        if (mx >= panelX + 10 && mx < panelX + SIDE_W - 10) {
            int index = (int)(my - sideTop) / 36;
            if (my >= sideTop && index == 0) {
                favoritesSelected = true;
                scrollOffset = 0;
                return true;
            }
            if (my >= sideTop && my < sideTop + 36 * (Category.values().length + 1) && index > 0 && index <= Category.values().length) {
                activeCategory = Category.values()[index - 1];
                favoritesSelected = false;
                scrollOffset = 0;
                return true;
            }
        }

        if (mx >= listX && mx < listX + listW && my >= listY && my < listY + listH) {
            List<Module> modules = getVisibleModules();
            int index = ((int)my - listY + scrollOffset) / ROW_H;
            if (index >= 0 && index < modules.size()) {
                Module module = modules.get(index);
                int localX = (int)mx - listX;
                if (button == 1 || localX >= listW - 72 && localX < listW - 45) {
                    if (!expanded.add(module)) expanded.remove(module);
                } else if (localX >= listW - 44) {
                    module.toggle();
                } else if (localX >= listW - 100 && localX < listW - 73) {
                    if (!favorites.add(module)) favorites.remove(module);
                } else {
                    module.toggle();
                }
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontalAmount, double verticalAmount) {
        calculateBounds();
        if (mx >= listX && mx <= listX + listW && my >= listY && my <= listY + listH) {
            int maxScroll = Math.max(0, getVisibleModules().size() * ROW_H - listH);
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

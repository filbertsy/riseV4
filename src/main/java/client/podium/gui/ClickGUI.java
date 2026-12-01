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
    private static final int BG = 0xFF090D16;
    private static final int BAR = 0xFF0D111B;
    private static final int SIDEBAR = 0xFF0B101A;
    private static final int ROW_BG = 0xFF111722;
    private static final int ROW_HOVER = 0xFF172131;
    private static final int BLUE = 0xFF244D78;
    private static final int WHITE = 0xFFE6EAF0;
    private static final int MUTED = 0xFF777F8D;
    private static final int DIM = 0xFF465160;

    private static final int TITLE_H = 28;
    private static final int TOOLBAR_H = 76;
    private static final int SIDE_W = 198;
    private static final int ROW_HEIGHT = 98;

    public static final class PanelState {
        public int x;
        public int y;
    }

    private final Map<Category, PanelState> panels = new EnumMap<>(Category.class);

    public Map<Category, PanelState> getPanels() {
        return panels;
    }

    private Category activeCategory;
    private boolean favoritesSelected = true;
    private final Set<Module> favorites = new LinkedHashSet<>();
    private final Set<Module> expanded = new HashSet<>();
    private final Map<Module, Float> toggleAnimation = new WeakHashMap<>();
    private String search = "";
    private boolean searchFocused;
    private int scrollOffset;
    private NumberSetting draggingSlider;
    private int sliderX, sliderWidth;

    public ClickGUI() {
        super(Text.literal("RXINV4"));
        activeCategory = Category.COMBAT;
        for (Category category : Category.values()) panels.put(category, new PanelState());
    }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {}
    @Override public boolean shouldPause() { return false; }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, BG);
        drawTitleBar(ctx);
        drawToolbar(ctx, mx, my);
        drawSidebar(ctx, mx, my);
        drawModuleList(ctx, mx, my, delta);
        super.render(ctx, mx, my, delta);
    }

    private void drawTitleBar(DrawContext ctx) {
        ctx.fill(0, 0, width, TITLE_H, BAR);
        ctx.fill(0, TITLE_H - 1, width, TITLE_H, 0xFF1A2230);
        ctx.drawTextWithShadow(textRenderer, "RXINV4", 12, 9, WHITE);
        ctx.drawTextWithShadow(textRenderer, "—", width - 38, 8, MUTED);
        ctx.drawTextWithShadow(textRenderer, "×", width - 17, 8, MUTED);
    }

    private void drawToolbar(DrawContext ctx, int mx, int my) {
        int y = TITLE_H;
        ctx.fill(0, y, width, y + TOOLBAR_H, BG);
        drawToolButton(ctx, 14, y + 7, 68, "⌂  Home", true, mx, my);
        drawToolButton(ctx, 91, y + 7, 38, "▣", false, mx, my);
        drawToolButton(ctx, 137, y + 7, 38, "⌕", false, mx, my);
        drawToolButton(ctx, 183, y + 7, 38, "</>", false, mx, my);
        int rightX = width - 110;
        drawToolButton(ctx, rightX, y + 7, 38, "⚙", false, mx, my);
        drawToolButton(ctx, rightX + 46, y + 7, 38, "⟳", false, mx, my);

        int sw = Math.min(230, Math.max(140, width / 5));
        int sx = width - 110 - sw - 20;
        ctx.fill(sx, y + 18, sx + sw, y + 58, 0xFF141B27);
        ctx.drawTextWithShadow(textRenderer, search.isEmpty() ? "Search modules..." : search,
                sx + 14, y + 34, search.isEmpty() ? MUTED : WHITE);
    }

    private void drawToolButton(DrawContext ctx, int x, int y, int w, String label,
                                boolean selected, int mx, int my) {
        boolean hover = mx >= x && mx < x + w && my >= y && my < y + 58;
        ctx.fill(x, y, x + w, y + 58,
                selected ? 0xFF141B27 : hover ? 0xFF172131 : 0xFF111722);
        ctx.drawTextWithShadow(textRenderer, label, x + (w - textRenderer.getWidth(label)) / 2,
                y + 21, selected ? WHITE : MUTED);
    }

    private void drawSidebar(DrawContext ctx, int mx, int my) {
        int top = TITLE_H + TOOLBAR_H;
        ctx.fill(0, top, SIDE_W, height, SIDEBAR);
        ctx.fill(SIDE_W - 1, top, SIDE_W, height, 0xFF25232A);
        int y = top + 28;
        drawSideItem(ctx, mx, my, y, "Favorites", null, favoritesSelected);
        y += 69;
        Category[] cats = Category.values();
        for (Category cat : cats) {
            String label = displayName(cat);
            drawSideItem(ctx, mx, my, y, label, cat, !favoritesSelected && activeCategory == cat);
            y += 69;
        }
        ctx.drawTextWithShadow(textRenderer, "RXINV4 CLIENT", 12, height - 18, DIM);
    }

    private void drawSideItem(DrawContext ctx, int mx, int my, int y, String label,
                              Category cat, boolean selected) {
        boolean hover = mx >= 20 && mx < SIDE_W - 16 && my >= y && my < y + 42;
        if (selected) {
            ctx.fill(20, y, SIDE_W - 16, y + 42, 0xFF141D2A);
            ctx.fill(20, y + 9, 24, y + 33, BLUE);
        } else if (hover) {
            ctx.fill(20, y, SIDE_W - 16, y + 42, 0xFF111925);
        }
        int color = selected ? WHITE : MUTED;
        ctx.drawTextWithShadow(textRenderer, label, 32, y + 16, color);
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
        return source.stream().filter(m -> m.getName().toLowerCase(Locale.ROOT).contains(query)
                || m.getDescription().toLowerCase(Locale.ROOT).contains(query)).toList();
    }

    private void drawModuleList(DrawContext ctx, int mx, int my, float delta) {
        int left = SIDE_W + 30;
        int right = width - 26;
        int top = TITLE_H + TOOLBAR_H + 34;
        int rowWidth = Math.max(120, right - left);
        List<Module> modules = getVisibleModules();

        ctx.drawTextWithShadow(textRenderer,
                favoritesSelected ? "Favorites" : displayName(activeCategory),
                left + 2, top, WHITE);
        String count = modules.size() + " modules";
        ctx.drawTextWithShadow(textRenderer, count,
                right - textRenderer.getWidth(count), top, MUTED);

        int listTop = top + 40;
        int available = Math.max(ROW_HEIGHT, height - listTop - 20);
        int contentHeight = modules.size() * ROW_HEIGHT;
        int maxScroll = Math.max(0, contentHeight - available);
        scrollOffset = Math.max(0, Math.min(scrollOffset, maxScroll));

        ctx.enableScissor(left, listTop, right, listTop + available);
        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            int y = listTop + i * ROW_HEIGHT - scrollOffset;
            boolean hover = mx >= left && mx < right && my >= y && my < y + ROW_HEIGHT - 8;
            ctx.fill(left, y, right, y + ROW_HEIGHT - 8, hover ? ROW_HOVER : ROW_BG);
            if (module.isEnabled()) ctx.fill(left, y, left + 3, y + ROW_HEIGHT - 8, BLUE);

            String glyph = iconFor(module);
            ctx.drawTextWithShadow(textRenderer, glyph, left + 24, y + 38,
                    module.isEnabled() ? WHITE : MUTED);
            int nameX = left + 70;
            ctx.drawTextWithShadow(textRenderer, module.getName(), nameX, y + 30,
                    module.isEnabled() ? WHITE : 0xFFB1AEB8);
            String description = module.getDescription();
            if (description != null && !description.isBlank()) {
                if (description.length() > 58) description = description.substring(0, 55) + "...";
                ctx.drawText(textRenderer, description, nameX, y + 52, MUTED, false);
            }

            boolean isExpanded = expanded.contains(module);
            ctx.drawTextWithShadow(textRenderer, isExpanded ? "⌃" : "⋮",
                    right - 82, y + 38, MUTED);
            float current = toggleAnimation.getOrDefault(module, module.isEnabled() ? 1f : 0f);
            float target = module.isEnabled() ? 1f : 0f;
            current += (target - current) * Math.min(1f, delta * 12f);
            toggleAnimation.put(module, current);
            drawToggle(ctx, right - 58, y + 34, current);

            if (favorites.contains(module)) {
                ctx.drawTextWithShadow(textRenderer, "★", right - 116, y + 38, 0xFF9B8354);
            }

            if (isExpanded) {
                int settingY = y + ROW_HEIGHT - 8;
                for (Setting<?> setting : module.getSettings()) {
                    if (!setting.isVisible()) continue;
                    settingY = drawSetting(ctx, left, right, settingY, setting);
                }
                ctx.drawTextWithShadow(textRenderer, "Keybind: " + module.keybind.getKeyName(),
                        left + 14, settingY + 5, MUTED);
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
        int track = t > 0.5f ? BLUE : 0xFF252D3A;
        ctx.fill(x, y, x + 46, y + 24, track);
        int knobX = x + 3 + Math.round(t * 22);
        ctx.fill(knobX, y + 3, knobX + 18, y + 21, 0xFFE7EAF0);
    }

    private int drawSetting(DrawContext ctx, int left, int right, int y, Setting<?> setting) {
        ctx.fill(left, y, right, y + 25, 0xFF17161B);
        ctx.drawTextWithShadow(textRenderer, setting.getName(), left + 14, y + 9, MUTED);
        if (setting instanceof BooleanSetting bs) {
            ctx.drawTextWithShadow(textRenderer, bs.getValue() ? "ON" : "OFF",
                    right - 38, y + 9, bs.getValue() ? BLUE : MUTED);
        } else if (setting instanceof NumberSetting ns) {
            String value = ns.format();
            ctx.drawTextWithShadow(textRenderer, value, right - textRenderer.getWidth(value) - 12,
                    y + 9, WHITE);
        } else if (setting instanceof ModeSetting<?> ms) {
            String value = String.valueOf(ms.getValue());
            ctx.drawTextWithShadow(textRenderer, value, right - textRenderer.getWidth(value) - 12,
                    y + 9, WHITE);
        } else {
            String value = String.valueOf(setting.getValue());
            if (value.length() > 18) value = value.substring(0, 15) + "...";
            ctx.drawTextWithShadow(textRenderer, value, right - textRenderer.getWidth(value) - 12,
                    y + 9, WHITE);
        }
        return y + 25;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        searchFocused = false;
        int searchWidth = Math.min(230, Math.max(140, width / 5));
        int searchX = width - 110 - searchWidth - 20;
        int toolbarY = TITLE_H;
        if (mx >= searchX && mx < searchX + searchWidth
                && my >= toolbarY + 18 && my < toolbarY + 58) {
            searchFocused = true;
            return true;
        }

        int sideTop = TITLE_H + TOOLBAR_H;
        if (mx >= 8 && mx < SIDE_W - 8 && my >= sideTop + 28) {
            int index = (int)(my - (sideTop + 28)) / 69;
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

        List<Module> modules = getVisibleModules();
        int left = SIDE_W + 30;
        int right = width - 26;
        int listTop = TITLE_H + TOOLBAR_H + 34 + 40;
        int available = Math.max(ROW_HEIGHT, height - listTop - 20);
        if (mx >= left && mx < right && my >= listTop && my < listTop + available) {
            int contentY = (int)my - listTop + scrollOffset;
            int index = contentY / ROW_HEIGHT;
            if (index >= 0 && index < modules.size()) {
                Module module = modules.get(index);
                int localX = (int)mx - left;
                if (localX >= right - left - 42) {
                    module.toggle();
                } else if (localX >= right - left - 82) {
                    if (favorites.contains(module)) favorites.remove(module);
                    else favorites.add(module);
                } else {
                    if (expanded.contains(module)) expanded.remove(module);
                    else expanded.add(module);
                }
                return true;
            }
        }

        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontalAmount, double verticalAmount) {
        int listTop = TITLE_H + TOOLBAR_H + 74;
        int maxScroll = Math.max(0, getVisibleModules().size() * ROW_HEIGHT - (height - listTop - 12));
        scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset - (int)(verticalAmount * ROW_HEIGHT * 2)));
        return true;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void activateSetting(Setting<?> setting, int mouseX) {
        if (setting instanceof BooleanSetting bs) {
            bs.toggle();
        } else if (setting instanceof ModeSetting ms) {
            ms.cycle();
        } else if (setting instanceof NumberSetting ns) {
            draggingSlider = ns;
            sliderX = SIDE_W + 26;
            sliderWidth = Math.max(1, width - SIDE_W - 54);
            updateSlider(mouseX);
        }
    }

    private void updateSlider(int mouseX) {
        if (draggingSlider == null) return;
        double ratio = Math.max(0, Math.min(1, (mouseX - sliderX) / (double)sliderWidth));
        draggingSlider.setValue(draggingSlider.getMin()
                + ratio * (draggingSlider.getMax() - draggingSlider.getMin()));
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (draggingSlider != null) {
            updateSlider((int)mx);
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        draggingSlider = null;
        return super.mouseReleased(mx, my, button);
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

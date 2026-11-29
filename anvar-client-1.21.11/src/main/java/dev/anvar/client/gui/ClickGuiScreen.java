package dev.anvar.client.gui;

import dev.anvar.client.AnvarClient;
import dev.anvar.client.config.ConfigManager;
import dev.anvar.client.module.Category;
import dev.anvar.client.module.Module;
import dev.anvar.client.module.ModuleManager;
import dev.anvar.client.module.impl.misc.ClickGuiModule;
import dev.anvar.client.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.Locale;

public class ClickGuiScreen extends Screen {
    private static final int WIN_W = 476;
    private static final int WIN_H = 304;
    private static final int SIDEBAR_W = 114;
    private static final int TOPBAR_H = 38;
    private static final int CARD_W = 166;
    private static final int CARD_H = 44;
    private static final int CARD_GAP = 8;

    private Category selectedCategory = null; // null = All
    private Module inspectingModule = null;
    private Module bindingModule = null;
    private NumberSetting draggingSlider = null;
    private int sliderX = 0;
    private int sliderWidth = 140;

    private String searchQuery = "";
    private boolean searchFocused = false;
    private double scrollOffset = 0;

    private int winX = -1;
    private int winY = -1;
    private boolean draggingWindow = false;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;

    public ClickGuiScreen() {
        super(Text.literal("Anvar Client"));
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        ClickGuiModule guiMod = AnvarClient.getInstance().getModuleManager().getModule(ClickGuiModule.class);
        if (guiMod == null || guiMod.darkBackdrop.isEnabled()) {
            context.fill(0, 0, this.width, this.height, 0x8807080F);
        }
    }

    private void ensureWindowCentered() {
        if (winX < 0 || winY < 0) {
            winX = (this.width - WIN_W) / 2;
            winY = (this.height - WIN_H) / 2;
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        ensureWindowCentered();

        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        if (tr == null) return;

        ModuleManager mm = AnvarClient.getInstance().getModuleManager();
        ClickGuiModule guiMod = mm.getModule(ClickGuiModule.class);
        int c1 = guiMod != null ? guiMod.getAccentStart() : 0xFF8B5CF6;
        int c2 = guiMod != null ? guiMod.getAccentEnd() : 0xFF38BDF8;

        if (draggingSlider != null) {
            double pct = Math.max(0.0, Math.min(1.0, (double) (mouseX - sliderX) / sliderWidth));
            double val = draggingSlider.getMin() + pct * (draggingSlider.getMax() - draggingSlider.getMin());
            draggingSlider.setValue(val);
        }

        // Main Millida-style Dashboard Window
        RenderUtils.drawSoftShadow(ctx, winX, winY, WIN_W, WIN_H, 10, 6);
        RenderUtils.drawRoundedRect(ctx, winX, winY, WIN_W, WIN_H, 10, 0xF210121B);
        RenderUtils.drawRoundedRect(ctx, winX, winY, SIDEBAR_W, WIN_H, 10, 0xFF141724);
        // Square off sidebar right edge
        ctx.fill(winX + SIDEBAR_W - 6, winY, winX + SIDEBAR_W, winY + WIN_H, 0xFF141724);
        ctx.fill(winX + SIDEBAR_W, winY + 8, winX + SIDEBAR_W + 1, winY + WIN_H - 8, 0xFF22273A);

        // Top accent bar
        RenderUtils.drawHorizontalGradient(ctx, winX + 12, winY, WIN_W - 24, 2, c1, c2);

        // Brand Header in Sidebar
        RenderUtils.drawRoundedRect(ctx, winX + 10, winY + 12, 22, 22, 6, c1);
        ctx.drawText(tr, "A", winX + 18, winY + 19, 0xFFFFFFFF, true);
        ctx.drawText(tr, "ANVAR", winX + 38, winY + 14, 0xFFFFFFFF, true);
        ctx.drawText(tr, "1.21.11", winX + 38, winY + 25, 0xFF9CA3AF, true);

        // Category Tabs
        int tabY = winY + 46;
        drawSidebarTab(ctx, tr, winX + 8, tabY, SIDEBAR_W - 16, 22, "★ All Modules", selectedCategory == null, mouseX, mouseY, c1, c2);
        tabY += 25;
        for (Category cat : Category.values()) {
            boolean active = selectedCategory == cat;
            drawSidebarTab(ctx, tr, winX + 8, tabY, SIDEBAR_W - 16, 22, cat.getIcon() + " " + cat.getLabel(), active, mouseX, mouseY, c1, c2);
            tabY += 25;
        }

        // Sidebar Footer Buttons
        drawButton(ctx, tr, winX + 10, winY + WIN_H - 48, SIDEBAR_W - 20, 18, "Save Config", mouseX, mouseY, c1);
        drawButton(ctx, tr, winX + 10, winY + WIN_H - 26, SIDEBAR_W - 20, 18, "Reset Pos", mouseX, mouseY, 0xFF374151);

        // Top Bar (Search + Theme Pill)
        int contentX = winX + SIDEBAR_W + 12;
        int contentW = WIN_W - SIDEBAR_W - 24;
        int searchW = contentW - 88;
        int searchX = contentX;
        int searchY = winY + 10;
        RenderUtils.drawRoundedRect(ctx, searchX, searchY, searchW, 22, 6, 0xFF181C2B);
        if (searchFocused) {
            RenderUtils.drawHorizontalGradient(ctx, searchX + 6, searchY + 20, searchW - 12, 2, c1, c2);
        }
        String searchTxt = searchQuery.isEmpty() && !searchFocused
            ? "Search modules..."
            : searchQuery + (searchFocused && (System.currentTimeMillis() / 500) % 2 == 0 ? "_" : "");
        ctx.drawText(tr, searchTxt, searchX + 8, searchY + 7, searchQuery.isEmpty() && !searchFocused ? 0xFF6B7280 : 0xFFF3F4F6, true);

        // Theme Pill
        int themeX = searchX + searchW + 8;
        String themeName = guiMod != null ? guiMod.theme.getValue() : "Anvar";
        boolean themeHover = isInside(mouseX, mouseY, themeX, searchY, 80, 22);
        RenderUtils.drawRoundedRect(ctx, themeX, searchY, 80, 22, 6, themeHover ? RenderUtils.withAlpha(c1, 180) : 0xFF181C2B);
        ctx.drawText(tr, themeName, themeX + (80 - tr.getWidth(themeName)) / 2, searchY + 7, c2, true);

        // Main Content Area
        int bodyY = winY + TOPBAR_H + 4;
        int bodyH = WIN_H - TOPBAR_H - 14;

        ctx.enableScissor(contentX - 2, bodyY, contentX + contentW + 2, bodyY + bodyH);
        if (inspectingModule != null) {
            renderInspector(ctx, tr, inspectingModule, contentX, bodyY, contentW, bodyH, mouseX, mouseY, c1, c2);
        } else {
            renderModuleGrid(ctx, tr, mm, contentX, bodyY, contentW, bodyH, mouseX, mouseY, delta, c1, c2);
        }
        ctx.disableScissor();

        super.render(ctx, mouseX, mouseY, delta);
    }

    private void drawSidebarTab(DrawContext ctx, TextRenderer tr, int x, int y, int w, int h, String label, boolean active, int mouseX, int mouseY, int c1, int c2) {
        boolean hover = isInside(mouseX, mouseY, x, y, w, h);
        int bg = active ? RenderUtils.withAlpha(c1, 55) : (hover ? 0xFF1B2032 : 0x00000000);
        if (bg != 0) RenderUtils.drawRoundedRect(ctx, x, y, w, h, 6, bg);
        if (active) {
            ctx.fill(x, y + 4, x + 3, y + h - 4, RenderUtils.animatedGradient(c1, c2, 0));
        }
        ctx.drawText(tr, label, x + 8, y + 7, active ? 0xFFFFFFFF : 0xFF9CA3AF, true);
    }

    private void drawButton(DrawContext ctx, TextRenderer tr, int x, int y, int w, int h, String label, int mouseX, int mouseY, int color) {
        boolean hover = isInside(mouseX, mouseY, x, y, w, h);
        RenderUtils.drawRoundedRect(ctx, x, y, w, h, 5, hover ? color : 0xFF1B2032);
        ctx.drawText(tr, label, x + (w - tr.getWidth(label)) / 2, y + 5, 0xFFF3F4F6, true);
    }

    private List<Module> getFilteredModules(ModuleManager mm) {
        String query = searchQuery.toLowerCase(Locale.ROOT).trim();
        return mm.getModules().stream()
            .filter(m -> selectedCategory == null || m.getCategory() == selectedCategory)
            .filter(m -> query.isEmpty() || m.getName().toLowerCase(Locale.ROOT).contains(query) || m.getDescription().toLowerCase(Locale.ROOT).contains(query))
            .toList();
    }

    private void renderModuleGrid(DrawContext ctx, TextRenderer tr, ModuleManager mm, int x, int y, int w, int h, int mouseX, int mouseY, float delta, int c1, int c2) {
        List<Module> list = getFilteredModules(mm);
        int rows = (int) Math.ceil(list.size() / 2.0);
        int totalH = rows * (CARD_H + CARD_GAP);
        double maxScroll = Math.max(0, totalH - h);
        scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset));

        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            m.updateAnimation(delta);

            int col = i % 2;
            int row = i / 2;
            int cx = x + col * (CARD_W + CARD_GAP);
            int cy = (int) (y + row * (CARD_H + CARD_GAP) - scrollOffset);
            if (cy + CARD_H < y || cy > y + h) continue;

            boolean hover = isInside(mouseX, mouseY, cx, cy, CARD_W, CARD_H);
            int cardBg = m.isEnabled()
                ? RenderUtils.lerpColor(0xFF181D2E, RenderUtils.withAlpha(c1, 65), Math.max(0.4f, m.getToggleAnimation()))
                : (hover ? 0xFF1C2134 : 0xFF151927);

            RenderUtils.drawRoundedRect(ctx, cx, cy, CARD_W, CARD_H, 7, cardBg);
            if (m.isEnabled()) {
                ctx.fill(cx + 2, cy + 8, cx + 4, cy + CARD_H - 8, RenderUtils.animatedGradient(c1, c2, i));
            }

            ctx.drawText(tr, m.getName(), cx + 9, cy + 8, m.isEnabled() ? 0xFFFFFFFF : 0xFFE5E7EB, true);
            String desc = tr.trimToWidth(m.getDescription(), CARD_W - 44);
            ctx.drawText(tr, desc, cx + 9, cy + 21, 0xFF8B93A7, true);

            // Toggle Switch Pill
            int pillW = 24, pillH = 12;
            int pillX = cx + CARD_W - pillW - 8;
            int pillY = cy + 7;
            RenderUtils.drawRoundedRect(ctx, pillX, pillY, pillW, pillH, 6, m.isEnabled() ? c1 : 0xFF282E42);
            int knobX = m.isEnabled() ? pillX + pillW - 10 : pillX + 2;
            RenderUtils.drawRoundedRect(ctx, knobX, pillY + 2, 8, 8, 4, 0xFFFFFFFF);

            // Settings Gear Hint
            ctx.drawText(tr, "⚙", cx + CARD_W - 16, cy + 25, 0xFF9CA3AF, true);
        }
    }

    private void renderInspector(DrawContext ctx, TextRenderer tr, Module m, int x, int y, int w, int h, int mouseX, int mouseY, int c1, int c2) {
        // Header with Back button
        drawButton(ctx, tr, x, y, 52, 18, "← Back", mouseX, mouseY, c1);
        ctx.drawText(tr, m.getName() + " Settings", x + 60, y + 5, 0xFFFFFFFF, true);

        int curY = y + 26;
        for (Setting<?> s : m.getSettings()) {
            if (!s.isVisible()) continue;
            RenderUtils.drawRoundedRect(ctx, x, curY, w, 24, 6, 0xFF161A29);

            if (s instanceof BooleanSetting bs) {
                ctx.drawText(tr, bs.getName(), x + 10, curY + 8, 0xFFE5E7EB, true);
                int pillW = 24, pillH = 12, pillX = x + w - 34, pillY = curY + 6;
                RenderUtils.drawRoundedRect(ctx, pillX, pillY, pillW, pillH, 6, bs.isEnabled() ? c1 : 0xFF2B3042);
                RenderUtils.drawRoundedRect(ctx, bs.isEnabled() ? pillX + pillW - 10 : pillX + 2, pillY + 2, 8, 8, 4, 0xFFFFFFFF);
            } else if (s instanceof NumberSetting ns) {
                String valStr = ns.getStep() >= 1.0 ? String.valueOf(ns.getInt()) : String.format(Locale.ROOT, "%.1f", ns.getValue());
                ctx.drawText(tr, ns.getName(), x + 10, curY + 4, 0xFFE5E7EB, true);
                ctx.drawText(tr, valStr, x + w - tr.getWidth(valStr) - 10, curY + 4, c2, true);

                int barX = x + 10, barY = curY + 17, barW = w - 20;
                RenderUtils.drawRoundedRect(ctx, barX, barY, barW, 3, 1, 0xFF282D3E);
                double pct = (ns.getValue() - ns.getMin()) / Math.max(0.0001, ns.getMax() - ns.getMin());
                RenderUtils.drawHorizontalGradient(ctx, barX, barY, Math.max(3, (int) Math.round(barW * pct)), 3, c1, c2);
            } else if (s instanceof ModeSetting ms) {
                ctx.drawText(tr, ms.getName(), x + 10, curY + 8, 0xFFE5E7EB, true);
                String val = ms.getValue();
                ctx.drawText(tr, val, x + w - tr.getWidth(val) - 10, curY + 8, c2, true);
            } else if (s instanceof ColorSetting cs) {
                ctx.drawText(tr, cs.getName(), x + 10, curY + 8, 0xFFE5E7EB, true);
                RenderUtils.drawRoundedRect(ctx, x + w - 26, curY + 6, 16, 12, 3, cs.getValue());
            }
            curY += 28;
        }

        // Keybind row
        RenderUtils.drawRoundedRect(ctx, x, curY, w, 24, 6, 0xFF161A29);
        ctx.drawText(tr, "Keybind", x + 10, curY + 8, 0xFFE5E7EB, true);
        String keyName = (bindingModule == m) ? "Press any key..." : getKeyName(m.getKeyCode());
        ctx.drawText(tr, keyName, x + w - tr.getWidth(keyName) - 10, curY + 8, bindingModule == m ? c2 : 0xFF9CA3AF, true);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        ensureWindowCentered();
        double mx = click.x();
        double my = click.y();
        int button = click.button();

        ModuleManager mm = AnvarClient.getInstance().getModuleManager();
        ConfigManager cm = AnvarClient.getInstance().getConfigManager();
        ClickGuiModule guiMod = mm.getModule(ClickGuiModule.class);

        // Search bar focus
        int contentX = winX + SIDEBAR_W + 12;
        int contentW = WIN_W - SIDEBAR_W - 24;
        int searchW = contentW - 88;
        int searchY = winY + 10;
        searchFocused = isInside(mx, my, contentX, searchY, searchW, 22);

        // Theme pill
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && isInside(mx, my, contentX + searchW + 8, searchY, 80, 22)) {
            if (guiMod != null) guiMod.theme.cycleForward();
            return true;
        }

        // Sidebar tabs
        int tabY = winY + 46;
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && isInside(mx, my, winX + 8, tabY, SIDEBAR_W - 16, 22)) {
            selectedCategory = null;
            inspectingModule = null;
            scrollOffset = 0;
            return true;
        }
        tabY += 25;
        for (Category cat : Category.values()) {
            if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && isInside(mx, my, winX + 8, tabY, SIDEBAR_W - 16, 22)) {
                selectedCategory = cat;
                inspectingModule = null;
                scrollOffset = 0;
                return true;
            }
            tabY += 25;
        }

        // Sidebar footer buttons
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            if (isInside(mx, my, winX + 10, winY + WIN_H - 48, SIDEBAR_W - 20, 18)) {
                cm.save(mm);
                return true;
            }
            if (isInside(mx, my, winX + 10, winY + WIN_H - 26, SIDEBAR_W - 20, 18)) {
                winX = (this.width - WIN_W) / 2;
                winY = (this.height - WIN_H) / 2;
                return true;
            }
        }

        // Drag window by sidebar header
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && isInside(mx, my, winX, winY, SIDEBAR_W, 42)) {
            draggingWindow = true;
            dragOffsetX = (int) mx - winX;
            dragOffsetY = (int) my - winY;
            return true;
        }

        int bodyY = winY + TOPBAR_H + 4;
        int bodyH = WIN_H - TOPBAR_H - 14;
        if (isInside(mx, my, contentX, bodyY, contentW, bodyH)) {
            if (inspectingModule != null) {
                if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && isInside(mx, my, contentX, bodyY, 52, 18)) {
                    inspectingModule = null;
                    bindingModule = null;
                    return true;
                }
                int curY = bodyY + 26;
                for (Setting<?> s : inspectingModule.getSettings()) {
                    if (!s.isVisible()) continue;
                    if (isInside(mx, my, contentX, curY, contentW, 24)) {
                        if (s instanceof BooleanSetting bs && button == GLFW.GLFW_MOUSE_BUTTON_LEFT) bs.toggle();
                        else if (s instanceof NumberSetting ns && button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                            draggingSlider = ns;
                            sliderX = contentX + 10;
                            sliderWidth = contentW - 20;
                        } else if (s instanceof ModeSetting ms) {
                            if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) ms.cycleForward();
                            else if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) ms.cycleBackward();
                        } else if (s instanceof ColorSetting cs && button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                            cs.cyclePreset();
                        }
                        return true;
                    }
                    curY += 28;
                }
                if (isInside(mx, my, contentX, curY, contentW, 24)) {
                    bindingModule = (bindingModule == inspectingModule) ? null : inspectingModule;
                    return true;
                }
            } else {
                List<Module> list = getFilteredModules(mm);
                for (int i = 0; i < list.size(); i++) {
                    Module m = list.get(i);
                    int col = i % 2;
                    int row = i / 2;
                    int cx = contentX + col * (CARD_W + CARD_GAP);
                    int cy = (int) (bodyY + row * (CARD_H + CARD_GAP) - scrollOffset);
                    if (isInside(mx, my, cx, cy, CARD_W, CARD_H)) {
                        boolean clickedGear = isInside(mx, my, cx + CARD_W - 22, cy + 20, 22, 22);
                        if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT || (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && clickedGear)) {
                            inspectingModule = m;
                        } else if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                            m.toggle();
                        } else if (button == GLFW.GLFW_MOUSE_BUTTON_MIDDLE) {
                            bindingModule = m;
                        }
                        return true;
                    }
                }
            }
        }

        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (inspectingModule == null) {
            scrollOffset -= verticalAmount * 22.0;
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (draggingWindow) {
            winX = (int) click.x() - dragOffsetX;
            winY = (int) click.y() - dragOffsetY;
            return true;
        }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        draggingWindow = false;
        draggingSlider = null;
        return super.mouseReleased(click);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int keyCode = input.key();
        if (bindingModule != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_DELETE || keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                bindingModule.setKeyCode(GLFW.GLFW_KEY_UNKNOWN);
            } else {
                bindingModule.setKeyCode(keyCode);
            }
            bindingModule = null;
            return true;
        }

        if (searchFocused) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !searchQuery.isEmpty()) {
                searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                searchFocused = false;
                searchQuery = "";
                return true;
            }
        }

        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (searchFocused && input.isValidChar()) {
            searchQuery += input.asString();
            scrollOffset = 0;
            return true;
        }
        return super.charTyped(input);
    }

    @Override
    public void close() {
        AnvarClient.getInstance().getConfigManager().save(AnvarClient.getInstance().getModuleManager());
        super.close();
    }

    private boolean isInside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private String getKeyName(int keyCode) {
        if (keyCode == GLFW.GLFW_KEY_UNKNOWN) return "None";
        String name = GLFW.glfwGetKeyName(keyCode, 0);
        if (name != null) return name.toUpperCase(Locale.ROOT);
        return switch (keyCode) {
            case GLFW.GLFW_KEY_RIGHT_SHIFT -> "RSHIFT";
            case GLFW.GLFW_KEY_LEFT_SHIFT -> "LSHIFT";
            case GLFW.GLFW_KEY_SPACE -> "SPACE";
            default -> "KEY_" + keyCode;
        };
    }
}

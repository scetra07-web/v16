package de.carve;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private static int category;
    private static int scroll;
    private final long opened = System.currentTimeMillis();

    public MenuScreen() { super(Component.literal("Snow Visuals")); }

    private int w() { return Math.min(360, width - 16); }
    private int h() { return Math.min(235, height - 16); }
    private int left() { return (width - w()) / 2; }
    private int top() { return (height - h()) / 2; }
    private int cardWidth() { return (w() - 106) / 2; }
    private int cardX(int i) { return left() + 96 + (i % 2) * (cardWidth() + 4); }
    private int cardY(int i) { return top() + 30 + (i / 2 - scroll) * 25; }
    private int rows() { return Math.max(1, (h() - 48) / 25); }
    private int maxScroll() { return Math.max(0, (Settings.MODULES[category].length + 1) / 2 - rows()); }
    private boolean shown(int i) { return i / 2 >= scroll && i / 2 < scroll + rows(); }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        super.extractRenderState(g, mx, my, delta);
        long now = System.currentTimeMillis();
        g.fill(0, 0, width, height, 0x60000000);
        // falling snow behind the window
        for (int i = 0; i < 70; i++) {
            int x = (int) ((i * 97 % 101) / 101.0 * width + Math.sin(now / 900.0 + i) * 6);
            int y = (int) ((now / (25.0 + i % 5 * 8) + i * 53) % height);
            int s = 1 + i % 3 / 2;
            g.fill(x, y, x + s, y + s, 0xA0FFFFFF);
        }
        int slide = (int) (18 * Math.pow(1 - Math.min(1, (now - opened) / 220.0), 3));
        int x = left(), y = top() + slide;
        CarveVisuals.round(g, x, y, w(), h(), 0xF0121212);
        CarveVisuals.round(g, x + 4, y + 4, 86, h() - 8, 0xFF1A1A1A);
        g.text(font, "Snow Visuals", x + 14, y + 13, Settings.wave(0, 255), false);
        for (int c = 0; c < Settings.CATEGORIES.length; c++) {
            int by = y + 29 + c * 19;
            boolean hover = inside(mx, my, x + 8, by, 78, 17);
            if (c == category || hover) CarveVisuals.round(g, x + 8, by, 78, 17, c == category ? 0xFF2E2E2E : 0xFF242424);
            g.text(font, Lang.ui(Settings.CATEGORIES[c]), x + 17, by + 5, c == category ? 0xFFFFFFFF : 0xFF9A9A9A, false);
        }
        String[] looks = {"Look: Sunset", "Look: Night", "Look: Dragon"};
        for (int i = 0; i < 3; i++) {
            int by = y + 126 + i * 18;
            CarveVisuals.round(g, x + 8, by, 78, 17, inside(mx, my, x + 8, by, 78, 17) ? 0xFF303030 : 0xFF242424);
            g.text(font, font.plainSubstrByWidth(Lang.ui(looks[i]), 68), x + 15, by + 5, 0xFFFFFFFF, false);
        }
        CarveVisuals.round(g, x + 8, y + h() - 44, 78, 17, 0xFF242424);
        g.text(font, Lang.module("Sky Lyrics"), x + 15, y + h() - 39, Settings.wave(1, 255), false);
        CarveVisuals.round(g, x + 8, y + h() - 25, 78, 17, 0xFF242424);
        CarveVisuals.round(g, x + 15, y + h() - 20, 7, 7, Settings.wave(0, 255));
        g.text(font, Lang.ui("Colors"), x + 28, y + h() - 20, 0xFFFFFFFF, false);

        if (category == 4) {
            CarveVisuals.round(g, x + 140, y + 8, 68, 17, inside(mx, my, x + 140, y + 8, 68, 17) ? 0xFF303030 : 0xFF242424);
            g.text(font, Lang.ui("HUD Editor"), x + 147, y + 13, Settings.wave(0, 255), false);
        }
        g.text(font, Lang.ui(Settings.CATEGORIES[category]), x + 96, y + 13, 0xFFFFFFFF, false);
        if (category != 4) g.text(font, Lang.ui("Right-click: settings"), x + w() - 8 - font.width(Lang.ui("Right-click: settings")), y + 13, 0xFF6A6A6A, false);
        String[] modules = Settings.MODULES[category];
        scroll = Math.min(scroll, maxScroll());
        if (maxScroll() > 0) g.text(font, Lang.ui("Scroll: more visuals"), x + 96, y + h() - 13, 0xFF6A6A6A, false);
        for (int i = 0; i < modules.length; i++) {
            if (!shown(i)) continue;
            int cx = cardX(i), cy = cardY(i) + slide, cw = cardWidth();
            boolean on = Settings.on(modules[i]);
            CarveVisuals.round(g, cx, cy, cw, 22, inside(mx, my, cx, cy, cw, 22) ? 0xFF282828 : 0xFF1C1C1C);
            g.text(font, font.plainSubstrByWidth(Lang.module(modules[i]), cw - 46), cx + 7, cy + 7, on ? 0xFFFFFFFF : 0xFF8A8A8A, false);
            int sx = cx + cw - 24, sy = cy + 6;
            if (Settings.OPTIONS.containsKey(modules[i])) {
                for (int d = 0; d < 3; d++) g.fill(sx - 12 + d * 3, cy + 10, sx - 11 + d * 3, cy + 11, 0xFFB0B0B0);
            }
            CarveVisuals.round(g, sx, sy, 18, 10, on ? Settings.wave(i * 0.4, 255) : 0xFF3A3A3A);
            CarveVisuals.round(g, on ? sx + 9 : sx + 1, sy + 1, 8, 8, on ? 0xFF121212 : 0xFFB0B0B0);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        if (event.button() == 0) {
            int x = left(), y = top();
            if (category == 4 && inside(mx, my, x + 140, y + 8, 68, 17)) {
                minecraft.gui.setScreen(new HudEditorScreen());
                return true;
            }
            for (int i = 0; i < 3; i++) {
                if (inside(mx, my, x + 8, y + 126 + i * 18, 78, 17)) {
                    Settings.preset(i);
                    return true;
                }
            }
            if (inside(mx, my, x + 8, y + h() - 25, 78, 17)) {
                minecraft.gui.setScreen(new ColorScreen());
                return true;
            }
            if (inside(mx, my, x + 8, y + h() - 44, 78, 17)) {
                minecraft.gui.setScreen(new LyricsScreen());
                return true;
            }
            for (int c = 0; c < Settings.CATEGORIES.length; c++) {
                if (inside(mx, my, x + 8, y + 29 + c * 19, 78, 17)) {
                    category = c;
                    scroll = 0;
                    return true;
                }
            }
            for (int i = 0; i < Settings.MODULES[category].length; i++) {
                if (shown(i) && inside(mx, my, cardX(i), cardY(i), cardWidth(), 22)) {
                    Settings.toggle(Settings.MODULES[category][i]);
                    return true;
                }
            }
        }
        if (event.button() == 1) {
            for (int i = 0; i < Settings.MODULES[category].length; i++) {
                String module = Settings.MODULES[category][i];
                if (shown(i) && Settings.OPTIONS.containsKey(module) && inside(mx, my, cardX(i), cardY(i), cardWidth(), 22)) {
                    minecraft.gui.setScreen(new OptionsScreen(module));
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) Math.signum(scrollY)));
        return true;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}

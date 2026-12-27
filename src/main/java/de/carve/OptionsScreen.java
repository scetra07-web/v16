package de.carve;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Settings of one visual; changes are saved and visible at once. */
public class OptionsScreen extends Screen {
    private static final int W = 220;
    private final String module;

    OptionsScreen(String module) {
        super(Component.literal(module));
        this.module = module;
    }

    private int h() { return 52 + Settings.OPTIONS.get(module).size() * 20; }
    private int left() { return (width - W) / 2; }
    private int top() { return (height - h()) / 2; }

    private void button(GuiGraphicsExtractor g, int mx, int my, int x, int y, int w, String text) {
        boolean hover = mx >= x && mx < x + w && my >= y && my < y + 16;
        CarveVisuals.round(g, x, y, w, 16, hover ? 0xFF303030 : 0xFF222222);
        g.text(font, text, x + (w - font.width(text)) / 2, y + 4, 0xFFFFFFFF, false);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        super.extractRenderState(g, mx, my, delta);
        int x = left(), y = top();
        CarveVisuals.round(g, x, y, W, h(), 0xF0121212);
        g.text(font, Lang.module(module), x + 10, y + 9, Settings.wave(0, 255), false);
        int row = y + 24;
        for (Settings.Opt o : Settings.OPTIONS.get(module)) {
            String value = Settings.value(module, o) + o.unit();
            g.text(font, Lang.option(o.label()), x + 10, row + 4, 0xFFFFFFFF, false);
            button(g, mx, my, x + 128, row, 18, "-");
            g.text(font, value, x + 169 - font.width(value) / 2, row + 4, 0xFFFFFFFF, false);
            button(g, mx, my, x + 192, row, 18, "+");
            row += 20;
        }
        button(g, mx, my, x + 10, row + 4, 96, Lang.ui("Default"));
        button(g, mx, my, x + 114, row + 4, 96, Lang.ui("Back"));
    }

    private static boolean hit(double mx, double my, int x, int y, int w) {
        return mx >= x && mx < x + w && my >= y && my < y + 16;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        double mx = event.x(), my = event.y();
        int x = left(), row = top() + 24;
        for (Settings.Opt o : Settings.OPTIONS.get(module)) {
            int dir = hit(mx, my, x + 128, row, 18) ? -1 : hit(mx, my, x + 192, row, 18) ? 1 : 0;
            if (dir != 0) {
                int next = Math.max(o.min(), Math.min(o.max(), Settings.value(module, o) + dir * o.step()));
                Settings.set(module + "." + o.label(), next);
                return true;
            }
            row += 20;
        }
        if (hit(mx, my, x + 10, row + 4, 96)) {
            for (Settings.Opt o : Settings.OPTIONS.get(module)) Settings.set(module + "." + o.label(), o.def());
            return true;
        }
        if (hit(mx, my, x + 114, row + 4, 96)) {
            onClose();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void onClose() { minecraft.gui.setScreen(new MenuScreen()); }

    @Override
    public boolean isPauseScreen() { return false; }
}

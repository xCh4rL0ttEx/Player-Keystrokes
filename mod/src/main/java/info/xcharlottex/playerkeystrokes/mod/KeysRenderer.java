package info.xcharlottex.playerkeystrokes.mod;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.HashMap;
import java.util.Map;

/** Draws the keystrokes. Sizes are at 100%, then scaled. */
final class KeysRenderer {

    interface Input {
        boolean down(String key);
        int leftCps();
        int rightCps();
    }

    static final int KEY = 22;
    static final int GAP = 2;
    static final int WIDTH = KEY * 3 + GAP * 2;
    static final int MARGIN = 4;
    private static final long FADE_MS = 150;

    // when each key was let go, for the fade
    private final Map<String, Long> released = new HashMap<>();
    private final Map<String, Boolean> wasDown = new HashMap<>();

    static int height(KeystrokesConfig c) {
        int h = 0;
        if (c.showWasd) h += KEY * 2 + GAP * 2;
        if (c.showMouse) h += KEY + GAP;
        if (c.showShiftSprint) h += 14 + GAP;
        if (c.showSpace) h += 10 + GAP;
        return Math.max(0, h - GAP);
    }

    /** Top left corner on screen, in gui pixels. */
    static int[] position(KeystrokesConfig c, int screenW, int screenH) {
        int w = Math.round(WIDTH * c.scale);
        int h = Math.round(height(c) * c.scale);
        int x = MARGIN + Math.round(c.x * Math.max(0, screenW - w - MARGIN * 2));
        int y = MARGIN + Math.round(c.y * Math.max(0, screenH - h - MARGIN * 2));
        return new int[]{x, y, w, h};
    }

    void draw(GuiGraphicsExtractor g, Font font, KeystrokesConfig c, Input in, int x, int y, long now) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(c.scale, c.scale);
        int top = 0;
        if (c.showWasd) {
            box(g, font, c, in, now, KEY + GAP, top, KEY, KEY, "W", null);
            top += KEY + GAP;
            box(g, font, c, in, now, 0, top, KEY, KEY, "A", null);
            box(g, font, c, in, now, KEY + GAP, top, KEY, KEY, "S", null);
            box(g, font, c, in, now, (KEY + GAP) * 2, top, KEY, KEY, "D", null);
            top += KEY + GAP;
        }
        int half = (WIDTH - GAP) / 2;
        if (c.showMouse) {
            box(g, font, c, in, now, 0, top, half, KEY, "LMB", c.showCps ? in.leftCps() + " CPS" : null);
            box(g, font, c, in, now, half + GAP, top, WIDTH - half - GAP, KEY, "RMB", c.showCps ? in.rightCps() + " CPS" : null);
            top += KEY + GAP;
        }
        if (c.showShiftSprint) {
            box(g, font, c, in, now, 0, top, half, 14, "Shift", null);
            box(g, font, c, in, now, half + GAP, top, WIDTH - half - GAP, 14, "Sprint", null);
            top += 14 + GAP;
        }
        if (c.showSpace) {
            float a = amount(c, in, "Space", now);
            rect(g, c, 0, top, WIDTH, 10, background(c, a, now, 7));
            g.fill(WIDTH / 2 - 10, top + 4, WIDTH / 2 + 10, top + 5, textColor(c, a, now, 7));
        }
        g.pose().popMatrix();
    }

    private void box(GuiGraphicsExtractor g, Font font, KeystrokesConfig c, Input in, long now,
                     int x, int y, int w, int h, String label, String small) {
        float a = amount(c, in, label, now);
        int offset = x + y;
        rect(g, c, x, y, w, h, background(c, a, now, offset));
        int color = textColor(c, a, now, offset);
        int middle = x + w / 2;
        if (small == null) {
            g.text(font, label, middle - font.width(label) / 2, y + (h - 8) / 2, color, c.textShadow);
        } else {
            g.text(font, label, middle - font.width(label) / 2, y + 2, color, c.textShadow);
            g.text(font, small, middle - font.width(small) / 2, y + 12, color, c.textShadow);
        }
    }

    // 1 while held, then fades to 0
    private float amount(KeystrokesConfig c, Input in, String key, long now) {
        boolean down = in.down(key);
        boolean was = wasDown.getOrDefault(key, false);
        if (was && !down) released.put(key, now);
        wasDown.put(key, down);
        if (down) return 1;
        if (!c.fade) return 0;
        Long at = released.get(key);
        if (at == null) return 0;
        return Math.max(0, 1 - (now - at) / (float) FADE_MS);
    }

    private void rect(GuiGraphicsExtractor g, KeystrokesConfig c, int x, int y, int w, int h, int color) {
        if (c.rounded) {
            g.fill(x + 1, y, x + w - 1, y + 1, color);
            g.fill(x, y + 1, x + w, y + h - 1, color);
            g.fill(x + 1, y + h - 1, x + w - 1, y + h, color);
        } else {
            g.fill(x, y, x + w, y + h, color);
        }
        if (c.outline) {
            int line = 0xFF000000 | (c.rainbow ? rainbow(0, 0) : c.text);
            int r = c.rounded ? 1 : 0;
            g.fill(x + r, y, x + w - r, y + 1, line);
            g.fill(x + r, y + h - 1, x + w - r, y + h, line);
            g.fill(x, y + r, x + 1, y + h - r, line);
            g.fill(x + w - 1, y + r, x + w, y + h - r, line);
        }
    }

    private static int background(KeystrokesConfig c, float a, long now, int offset) {
        int up = withAlpha(c.background, c.opacity);
        int pressed = c.rainbow ? rainbow(now, offset) : c.pressed;
        return mix(up, withAlpha(pressed, c.pressedOpacity), a);
    }

    private static int textColor(KeystrokesConfig c, float a, long now, int offset) {
        int up = 0xFF000000 | (c.rainbow ? rainbow(now, offset) : c.text);
        return mix(up, 0xFF000000 | c.pressedText, a);
    }

    static int withAlpha(int rgb, int percent) {
        return (Math.round(percent * 2.55f) << 24) | (rgb & 0xFFFFFF);
    }

    static int mix(int from, int to, float t) {
        if (t <= 0) return from;
        if (t >= 1) return to;
        int out = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            int a = (from >>> shift) & 0xFF;
            int b = (to >>> shift) & 0xFF;
            out |= Math.round(a + (b - a) * t) << shift;
        }
        return out;
    }

    // hue moves over time, offset spreads it across the keys
    static int rainbow(long now, int offset) {
        float hue = ((now / 12 + offset * 3) % 360) / 360f;
        float h = hue * 6;
        int i = (int) h;
        float f = h - i;
        float q = 1 - f;
        float r, gr, b;
        switch (i % 6) {
            case 0 -> { r = 1; gr = f; b = 0; }
            case 1 -> { r = q; gr = 1; b = 0; }
            case 2 -> { r = 0; gr = 1; b = f; }
            case 3 -> { r = 0; gr = q; b = 1; }
            case 4 -> { r = f; gr = 0; b = 1; }
            default -> { r = 1; gr = 0; b = q; }
        }
        return (Math.round(r * 255) << 16) | (Math.round(gr * 255) << 8) | Math.round(b * 255);
    }
}

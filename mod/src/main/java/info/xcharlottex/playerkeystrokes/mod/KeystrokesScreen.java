package info.xcharlottex.playerkeystrokes.mod;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/** Settings, with a live copy of the keystrokes you can drag around. */
public final class KeystrokesScreen extends Screen {

    private static final int W = 150;
    private static final int ROW = 22;

    // the HUD copy hides while this is open
    static boolean open;

    private final Screen parent;
    private final KeystrokesConfig c = KeystrokesMod.config;
    private final KeysRenderer preview = new KeysRenderer();
    private boolean layoutTab;
    private boolean dragging;
    private double grabX;
    private double grabY;

    public KeystrokesScreen(Screen parent) {
        super(Component.literal("Player Keystrokes"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        open = true;
        int left = width / 2 - W - 2;
        int right = width / 2 + 2;
        addRenderableWidget(Button.builder(tab("Look", !layoutTab), b -> switchTab(false)).bounds(left, 20, W, 20).build());
        addRenderableWidget(Button.builder(tab("Layout", layoutTab), b -> switchTab(true)).bounds(right, 20, W, 20).build());
        int y = 46;
        if (!layoutTab) {
            addRenderableWidget(Button.builder(Component.literal("Preset: " + c.preset), b -> {
                c.apply(c.nextPreset());
                rebuildWidgets();
            }).bounds(left, y, W, 20).build());
            toggle(right, y, "Rainbow", () -> c.rainbow, v -> c.rainbow = v, true);
            y += ROW + 10;
            colour(left, y, () -> c.background, v -> c.background = v);
            colour(right, y, () -> c.pressed, v -> c.pressed = v);
            y += ROW + 10;
            colour(left, y, () -> c.text, v -> c.text = v);
            colour(right, y, () -> c.pressedText, v -> c.pressedText = v);
            y += ROW;
            addRenderableWidget(new Slider(left, y, "See-through", 100 - c.opacity, 0, 100, v -> c.opacity = 100 - v, v -> v + "%"));
            addRenderableWidget(new Slider(right, y, "Pressed see-through", 100 - c.pressedOpacity, 0, 100,
                    v -> c.pressedOpacity = 100 - v, v -> v + "%"));
            y += ROW;
            toggle(left, y, "Rounded corners", () -> c.rounded, v -> c.rounded = v, false);
            toggle(right, y, "Outline", () -> c.outline, v -> c.outline = v, false);
            y += ROW;
            toggle(left, y, "Text shadow", () -> c.textShadow, v -> c.textShadow = v, false);
            toggle(right, y, "Fade", () -> c.fade, v -> c.fade = v, false);
        } else {
            addRenderableWidget(new Slider(left, y, "Size", Math.round(c.scale * 100), 50, 200,
                    v -> c.scale = v / 100f, v -> v + "%"));
            addRenderableWidget(Button.builder(Component.literal("Move to a corner"), b -> nextCorner()).bounds(right, y, W, 20).build());
            y += ROW;
            toggle(left, y, "W A S D", () -> c.showWasd, v -> c.showWasd = v, false);
            toggle(right, y, "Mouse buttons", () -> c.showMouse, v -> c.showMouse = v, false);
            y += ROW;
            toggle(left, y, "Clicks per second", () -> c.showCps, v -> c.showCps = v, false);
            toggle(right, y, "Space bar", () -> c.showSpace, v -> c.showSpace = v, false);
            y += ROW;
            toggle(left, y, "Shift and Sprint", () -> c.showShiftSprint, v -> c.showShiftSprint = v, false);
            toggle(right, y, "Shown", () -> c.enabled, v -> c.enabled = v, false);
            y += ROW;
            addRenderableWidget(Button.builder(Component.literal("Reset everything"), b -> {
                c.reset();
                rebuildWidgets();
            }).bounds(left, y, W * 2 + 4, 20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose()).bounds(width / 2 - 100, height - 26, 200, 20).build());
    }

    private static Component tab(String name, boolean on) {
        return Component.literal(on ? "[ " + name + " ]" : name);
    }

    private void switchTab(boolean layout) {
        layoutTab = layout;
        rebuildWidgets();
    }

    private void nextCorner() {
        if (c.y < 0.5f) {
            if (c.x < 0.5f) c.x = 1;
            else c.y = 1;
        } else {
            if (c.x > 0.5f) c.x = 0;
            else c.y = 0;
        }
    }

    private void toggle(int x, int y, String name, Supplier<Boolean> get, Consumer<Boolean> set, boolean custom) {
        addRenderableWidget(Button.builder(onOff(name, get.get()), b -> {
            set.accept(!get.get());
            if (custom) c.preset = "Custom";
            b.setMessage(onOff(name, get.get()));
        }).bounds(x, y, W, 20).build());
    }

    private static Component onOff(String name, boolean on) {
        return Component.literal(name + ": " + (on ? "On" : "Off"));
    }

    private void colour(int x, int y, IntSupplier get, IntConsumer set) {
        EditBox box = new EditBox(font, x + 1, y + 1, W - 2, 18, Component.literal("Colour"));
        box.setMaxLength(7);
        box.setValue(KeystrokesConfig.hex(get.getAsInt()));
        box.setResponder(s -> {
            int rgb = KeystrokesConfig.parse(s);
            if (rgb < 0) {
                box.setTextColor(0xFFFF5555);
                return;
            }
            box.setTextColor(0xFFE0E0E0);
            if (rgb != get.getAsInt()) {
                set.accept(rgb);
                c.preset = "Custom";
            }
        });
        addRenderableWidget(box);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
        super.extractRenderState(g, mouseX, mouseY, partial);
        g.centeredText(font, title, width / 2, 7, 0xFFFFFFFF);
        if (!layoutTab) {
            int left = width / 2 - W - 2;
            int right = width / 2 + 2;
            int y = 46 + ROW;
            g.text(font, "Background", left, y, 0xFFA0A0A0, false);
            g.text(font, "Pressed background", right, y, 0xFFA0A0A0, false);
            g.text(font, "Text", left, y + ROW + 10, 0xFFA0A0A0, false);
            g.text(font, "Pressed text", right, y + ROW + 10, 0xFFA0A0A0, false);
        }
        g.centeredText(font, "Drag the keystrokes to move them", width / 2, height - 40, 0xFFA0A0A0);
        long now = System.currentTimeMillis();
        int[] at = KeysRenderer.position(c, width, height);
        preview.draw(g, font, c, demo(now), at[0], at[1], now);
        if (dragging || inside(mouseX, mouseY, at)) {
            g.fill(at[0] - 1, at[1] - 1, at[0] + at[2] + 1, at[1], 0xFFFFFFFF);
            g.fill(at[0] - 1, at[1] + at[3], at[0] + at[2] + 1, at[1] + at[3] + 1, 0xFFFFFFFF);
            g.fill(at[0] - 1, at[1], at[0], at[1] + at[3], 0xFFFFFFFF);
            g.fill(at[0] + at[2], at[1], at[0] + at[2] + 1, at[1] + at[3], 0xFFFFFFFF);
        }
    }

    // presses keys by itself so you can see both colours
    private static KeysRenderer.Input demo(long now) {
        String[] order = {"W", "A", "S", "D", "LMB", "RMB", "Shift", "Sprint", "Space"};
        String held = order[(int) (now / 500 % order.length)];
        return new KeysRenderer.Input() {
            public boolean down(String key) {
                return key.equals(held);
            }

            public int leftCps() {
                return 8;
            }

            public int rightCps() {
                return 2;
            }
        };
    }

    private static boolean inside(double mx, double my, int[] at) {
        return mx >= at[0] && mx < at[0] + at[2] && my >= at[1] && my < at[1] + at[3];
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int[] at = KeysRenderer.position(c, width, height);
        if (event.button() == 0 && inside(event.x(), event.y(), at)) {
            dragging = true;
            grabX = event.x() - at[0];
            grabY = event.y() - at[1];
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (!dragging) return super.mouseDragged(event, dx, dy);
        int[] at = KeysRenderer.position(c, width, height);
        float roomX = Math.max(1, width - at[2] - KeysRenderer.MARGIN * 2);
        float roomY = Math.max(1, height - at[3] - KeysRenderer.MARGIN * 2);
        c.x = KeystrokesConfig.clamp((float) (event.x() - grabX - KeysRenderer.MARGIN) / roomX, 0, 1);
        c.y = KeystrokesConfig.clamp((float) (event.y() - grabY - KeysRenderer.MARGIN) / roomY, 0, 1);
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragging) {
            dragging = false;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public void removed() {
        open = false;
        c.save();
    }

    @Override
    public void onClose() {
        c.save();
        minecraft.setScreenAndShow(parent);
    }

    private final class Slider extends AbstractSliderButton {
        private final String name;
        private final int min;
        private final int max;
        private final IntConsumer set;
        private final java.util.function.IntFunction<String> shown;

        Slider(int x, int y, String name, int start, int min, int max, IntConsumer set, java.util.function.IntFunction<String> shown) {
            super(x, y, W, 20, Component.empty(), (start - min) / (double) (max - min));
            this.name = name;
            this.min = min;
            this.max = max;
            this.set = set;
            this.shown = shown;
            updateMessage();
        }

        private int current() {
            return (int) Math.round(min + value * (max - min));
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal(name + ": " + shown.apply(current())));
        }

        @Override
        protected void applyValue() {
            set.accept(current());
        }
    }
}

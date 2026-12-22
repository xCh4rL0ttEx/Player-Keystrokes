package info.xcharlottex.playerkeystrokes.mod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Saved in config/player-keystrokes.json */
final class KeystrokesConfig {

    record Preset(String name, int background, int pressed, int text, int pressedText, boolean rainbow) {}

    static final List<Preset> PRESETS = List.of(
            new Preset("Classic", 0x000000, 0xFFFFFF, 0xFFFFFF, 0x000000, false),
            new Preset("Sentinel Blue", 0x0A1A33, 0x1E6FD9, 0xCFE0FF, 0xFFFFFF, false),
            new Preset("Purple", 0x1A0F2E, 0x8E5BFF, 0xE5D9FF, 0xFFFFFF, false),
            new Preset("Red", 0x2A0B0B, 0xE04848, 0xFFD6D6, 0xFFFFFF, false),
            new Preset("Green", 0x0B2414, 0x3BCB6B, 0xD6FFE2, 0x0B2414, false),
            new Preset("Rainbow", 0x000000, 0xFFFFFF, 0xFFFFFF, 0x000000, true));

    boolean enabled = true;

    // where it sits, 0 is the left or top edge and 1 is the right or bottom edge
    float x = 0;
    float y = 0;
    float scale = 1;

    String preset = "Classic";
    int background = 0x000000;
    int pressed = 0xFFFFFF;
    int text = 0xFFFFFF;
    int pressedText = 0x000000;
    boolean rainbow = false;
    int opacity = 50;
    int pressedOpacity = 82;

    boolean rounded = false;
    boolean outline = false;
    boolean textShadow = false;
    boolean fade = true;

    boolean showWasd = true;
    boolean showMouse = true;
    boolean showCps = true;
    boolean showSpace = true;
    boolean showShiftSprint = false;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("player-keystrokes.json");
    }

    static KeystrokesConfig load() {
        try {
            Path file = file();
            if (Files.exists(file)) {
                KeystrokesConfig config = GSON.fromJson(Files.readString(file), KeystrokesConfig.class);
                if (config != null) return config.tidy();
            }
        } catch (IOException | RuntimeException ignored) {
            // a broken file just goes back to the defaults
        }
        KeystrokesConfig fresh = new KeystrokesConfig();
        fresh.save();
        return fresh;
    }

    void save() {
        try {
            Files.writeString(file(), GSON.toJson(this));
        } catch (IOException ignored) {
        }
    }

    void apply(Preset p) {
        preset = p.name();
        background = p.background();
        pressed = p.pressed();
        text = p.text();
        pressedText = p.pressedText();
        rainbow = p.rainbow();
    }

    Preset nextPreset() {
        int at = 0;
        for (int i = 0; i < PRESETS.size(); i++) if (PRESETS.get(i).name().equals(preset)) at = i + 1;
        return PRESETS.get(at % PRESETS.size());
    }

    void reset() {
        KeystrokesConfig d = new KeystrokesConfig();
        x = d.x; y = d.y; scale = d.scale;
        apply(PRESETS.get(0));
        opacity = d.opacity; pressedOpacity = d.pressedOpacity;
        rounded = d.rounded; outline = d.outline; textShadow = d.textShadow; fade = d.fade;
        showWasd = d.showWasd; showMouse = d.showMouse; showCps = d.showCps;
        showSpace = d.showSpace; showShiftSprint = d.showShiftSprint;
    }

    // keeps hand-edited values sensible
    private KeystrokesConfig tidy() {
        x = clamp(x, 0, 1);
        y = clamp(y, 0, 1);
        scale = clamp(scale, 0.5f, 2f);
        opacity = (int) clamp(opacity, 0, 100);
        pressedOpacity = (int) clamp(pressedOpacity, 0, 100);
        if (preset == null) preset = "Custom";
        return this;
    }

    static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }

    static String hex(int rgb) {
        return String.format("#%06X", rgb & 0xFFFFFF);
    }

    /** #RRGGBB or RRGGBB, or -1 if it isn't a colour. */
    static int parse(String s) {
        String t = s.trim();
        if (t.startsWith("#")) t = t.substring(1);
        if (!t.matches("[0-9a-fA-F]{6}")) return -1;
        return Integer.parseInt(t, 16);
    }
}

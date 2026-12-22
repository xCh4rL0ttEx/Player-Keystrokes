package info.xcharlottex.playerkeystrokes;

import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Material;

import java.util.List;
import java.util.Locale;

/** What one player picked, after the server's locks. */
record Prefs(String pressed, String released, Display display, Layout.Style style, boolean cps) {

    enum Display {
        ACTION_BAR("Action bar"), BOSS_BAR("Boss bar"), SIDEBAR("Sidebar");

        final String label;

        Display(String label) {
            this.label = label;
        }
    }

    record Colour(String name, String hex, Material dye) {}

    // the colours players can pick from
    static final List<Colour> COLOURS = List.of(
            new Colour("White", "#FFFFFF", Material.WHITE_DYE),
            new Colour("Light grey", "#AAAAAA", Material.LIGHT_GRAY_DYE),
            new Colour("Grey", "#555555", Material.GRAY_DYE),
            new Colour("Black", "#000000", Material.BLACK_DYE),
            new Colour("Aqua", "#55FFFF", Material.LIGHT_BLUE_DYE),
            new Colour("Sentinel blue", "#1E6FD9", Material.BLUE_DYE),
            new Colour("Green", "#55FF55", Material.LIME_DYE),
            new Colour("Yellow", "#FFFF55", Material.YELLOW_DYE),
            new Colour("Gold", "#FFAA00", Material.ORANGE_DYE),
            new Colour("Red", "#FF5555", Material.RED_DYE),
            new Colour("Pink", "#FF55FF", Material.PINK_DYE),
            new Colour("Purple", "#AA00AA", Material.PURPLE_DYE));

    Layout layout() {
        return new Layout(colour(pressed, TextColor.color(0xFFFFFF)), colour(released, TextColor.color(0x555555)), cps, style);
    }

    static TextColor colour(String hex, TextColor fallback) {
        TextColor c = hex == null ? null : TextColor.fromHexString(hex.trim());
        return c == null ? fallback : c;
    }

    /** The palette entry for a hex, or a made-up one for server colours that aren't in it. */
    static Colour find(String hex) {
        for (Colour c : COLOURS) if (c.hex().equalsIgnoreCase(hex)) return c;
        return new Colour(hex.toUpperCase(Locale.ROOT), hex, Material.WHITE_DYE);
    }

    /** The next colour in the palette, or the one before when back is true. */
    static String step(String hex, boolean back) {
        int at = -1;
        for (int i = 0; i < COLOURS.size(); i++) if (COLOURS.get(i).hex().equalsIgnoreCase(hex)) at = i;
        int n = COLOURS.size();
        int next = at < 0 ? 0 : (at + (back ? n - 1 : 1)) % n;
        return COLOURS.get(next).hex();
    }

    static <E extends Enum<E>> E parse(Class<E> type, String value, E fallback) {
        if (value == null) return fallback;
        try {
            return Enum.valueOf(type, value.trim().toUpperCase(Locale.ROOT).replace('-', '_').replace(' ', '_'));
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }
}

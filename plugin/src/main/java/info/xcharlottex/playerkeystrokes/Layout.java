package info.xcharlottex.playerkeystrokes;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;

import java.util.List;

/** Turns keys into text, like: W A S D  Jump  Sneak  Sprint  LMB 7 | RMB 2 */
final class Layout {

    enum Style { COMPACT, ARROWS }

    private final TextColor pressed;
    private final TextColor released;
    private final boolean showCps;
    private final Style style;

    Layout(TextColor pressed, TextColor released, boolean showCps, Style style) {
        this.pressed = pressed;
        this.released = released;
        this.showCps = showCps;
        this.style = style;
    }

    Layout(TextColor pressed, TextColor released, boolean showCps) {
        this(pressed, released, showCps, Style.COMPACT);
    }

    private String[] moveKeys() {
        return style == Style.ARROWS ? new String[]{"▲", "◀", "▼", "▶"} : new String[]{"W", "A", "S", "D"};
    }

    /** One line, for the action bar or a boss bar. */
    Component line(Keys keys, String name) {
        String[] m = moveKeys();
        TextComponent.Builder out = Component.text();
        if (name != null) out.append(Component.text(name + "  ", NamedTextColor.GRAY));
        out.append(key(m[0], keys.forward())).append(space())
                .append(key(m[1], keys.left())).append(space())
                .append(key(m[2], keys.back())).append(space())
                .append(key(m[3], keys.right())).append(gap())
                .append(key("Jump", keys.jump())).append(gap())
                .append(key("Sneak", keys.sneak())).append(gap())
                .append(key("Sprint", keys.sprint())).append(gap())
                .append(mouse(keys));
        return out.build();
    }

    /** A few rows for the sidebar, shaped like a keyboard. */
    List<Component> rows(Keys keys) {
        String[] m = moveKeys();
        return List.of(
                Component.text("  ").append(key(m[0], keys.forward())),
                Component.textOfChildren(key(m[1], keys.left()), space(), key(m[2], keys.back()), space(), key(m[3], keys.right())),
                Component.textOfChildren(key("Jump", keys.jump()), space(), key("Sneak", keys.sneak()), space(), key("Sprint", keys.sprint())),
                mouse(keys));
    }

    private Component mouse(Keys keys) {
        return Component.textOfChildren(
                key(showCps ? "LMB " + keys.leftCps() : "LMB", keys.leftClick()),
                Component.text(" | ", NamedTextColor.DARK_GRAY),
                key(showCps ? "RMB " + keys.rightCps() : "RMB", keys.rightClick()));
    }

    private Component key(String label, boolean down) {
        Component text = Component.text(label, down ? pressed : released);
        return down ? text.decorate(TextDecoration.BOLD) : text;
    }

    private static Component space() {
        return Component.text(" ");
    }

    private static Component gap() {
        return Component.text("  ");
    }
}

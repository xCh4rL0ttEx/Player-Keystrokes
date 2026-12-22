package info.xcharlottex.playerkeystrokes;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;

/** Turns keys into one action bar line, like: W A S D  Jump  Sneak  LMB 7 | RMB 2 */
final class Layout {

    private final TextColor pressed;
    private final TextColor released;
    private final boolean showCps;

    Layout(TextColor pressed, TextColor released, boolean showCps) {
        this.pressed = pressed;
        this.released = released;
        this.showCps = showCps;
    }

    Component line(Keys keys, String name) {
        TextComponent.Builder out = Component.text();
        if (name != null) out.append(Component.text(name + "  ", NamedTextColor.GRAY));
        out.append(key("W", keys.forward())).append(space())
                .append(key("A", keys.left())).append(space())
                .append(key("S", keys.back())).append(space())
                .append(key("D", keys.right())).append(gap())
                .append(key("Jump", keys.jump())).append(gap())
                .append(key("Sneak", keys.sneak())).append(gap())
                .append(key("Sprint", keys.sprint())).append(gap())
                .append(key(showCps ? "LMB " + keys.leftCps() : "LMB", keys.leftClick()))
                .append(Component.text(" | ", NamedTextColor.DARK_GRAY))
                .append(key(showCps ? "RMB " + keys.rightCps() : "RMB", keys.rightClick()));
        return out.build();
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

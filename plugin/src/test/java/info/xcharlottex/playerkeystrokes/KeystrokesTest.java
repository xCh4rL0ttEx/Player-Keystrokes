package info.xcharlottex.playerkeystrokes;

import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class KeystrokesTest {

    private static String plain(net.kyori.adventure.text.Component c) {
        return PlainTextComponentSerializer.plainText().serialize(c);
    }

    @Test
    void lineShowsEveryKey() {
        Layout layout = new Layout(NamedTextColor.WHITE, NamedTextColor.DARK_GRAY, true);
        Keys keys = new Keys(true, false, false, true, false, false, false, true, false, 7, 2);
        assertEquals("W A S D  Jump  Sneak  Sprint  LMB 7 | RMB 2", plain(layout.line(keys, null)));
        assertEquals("Steve  W A S D  Jump  Sneak  Sprint  LMB | RMB",
                plain(new Layout(NamedTextColor.WHITE, NamedTextColor.DARK_GRAY, false).line(Keys.NONE, "Steve")));
    }

    @Test
    void clicksCountForOneSecond() {
        Clicks clicks = new Clicks();
        UUID id = UUID.randomUUID();
        for (int i = 0; i < 8; i++) clicks.left(id, 1000 + i * 100);
        assertEquals(8, clicks.leftCps(id, 1800));
        assertEquals(3, clicks.leftCps(id, 2550));
        assertTrue(clicks.leftDown(id, 1750));
        assertFalse(clicks.leftDown(id, 2000));
        assertEquals(0, clicks.rightCps(id, 2000));
    }
}

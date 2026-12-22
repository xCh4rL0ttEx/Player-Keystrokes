package info.xcharlottex.playerkeystrokes.mod;

import java.util.ArrayDeque;

/** Counts presses of one button over the last second. */
final class ClickCounter {

    private final ArrayDeque<Long> times = new ArrayDeque<>();
    private boolean wasDown;

    /** Call often with whether the button is held. */
    void update(boolean down, long now) {
        if (down && !wasDown) times.addLast(now);
        wasDown = down;
        while (!times.isEmpty() && now - times.peekFirst() >= 1000) times.removeFirst();
    }

    int cps() {
        return times.size();
    }
}

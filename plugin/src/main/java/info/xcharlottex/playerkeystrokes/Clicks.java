package info.xcharlottex.playerkeystrokes;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Remembers clicks for a second, for clicks per second. */
final class Clicks {

    // how long a key stays lit after a click
    static final long FLASH_MS = 120;

    private final Map<UUID, Deque<Long>> left = new HashMap<>();
    private final Map<UUID, Deque<Long>> right = new HashMap<>();

    void left(UUID id, long now) {
        add(left, id, now);
    }

    void right(UUID id, long now) {
        add(right, id, now);
    }

    int leftCps(UUID id, long now) {
        return count(left, id, now);
    }

    int rightCps(UUID id, long now) {
        return count(right, id, now);
    }

    boolean leftDown(UUID id, long now) {
        return recent(left, id, now);
    }

    boolean rightDown(UUID id, long now) {
        return recent(right, id, now);
    }

    void forget(UUID id) {
        left.remove(id);
        right.remove(id);
    }

    private static void add(Map<UUID, Deque<Long>> map, UUID id, long now) {
        Deque<Long> times = map.computeIfAbsent(id, k -> new ArrayDeque<>());
        times.addLast(now);
        trim(times, now);
    }

    private static int count(Map<UUID, Deque<Long>> map, UUID id, long now) {
        Deque<Long> times = map.get(id);
        if (times == null) return 0;
        trim(times, now);
        return times.size();
    }

    private static boolean recent(Map<UUID, Deque<Long>> map, UUID id, long now) {
        Deque<Long> times = map.get(id);
        return times != null && !times.isEmpty() && now - times.peekLast() < FLASH_MS;
    }

    private static void trim(Deque<Long> times, long now) {
        while (!times.isEmpty() && now - times.peekFirst() >= 1000) times.removeFirst();
    }
}

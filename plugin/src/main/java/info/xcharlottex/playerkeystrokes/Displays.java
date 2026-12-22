package info.xcharlottex.playerkeystrokes;

import io.papermc.paper.scoreboard.numbers.NumberFormat;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Shows keys on the action bar, a boss bar or the sidebar, and cleans up after. */
final class Displays {

    private final Map<UUID, Prefs.Display> shown = new HashMap<>();
    private final Map<UUID, BossBar> bars = new HashMap<>();
    private final Map<UUID, Scoreboard> boards = new HashMap<>();
    // the scoreboard they had before, given back when the sidebar goes
    private final Map<UUID, Scoreboard> before = new HashMap<>();

    void show(Player viewer, Prefs prefs, Keys keys, String name) {
        UUID id = viewer.getUniqueId();
        if (shown.get(id) != prefs.display()) {
            clear(viewer);
            shown.put(id, prefs.display());
        }
        Layout layout = prefs.layout();
        switch (prefs.display()) {
            case ACTION_BAR -> viewer.sendActionBar(layout.line(keys, name));
            case BOSS_BAR -> {
                BossBar bar = bars.get(id);
                Component text = layout.line(keys, name);
                if (bar == null) {
                    bar = BossBar.bossBar(text, 1f, BossBar.Color.WHITE, BossBar.Overlay.PROGRESS);
                    bars.put(id, bar);
                    viewer.showBossBar(bar);
                } else {
                    bar.name(text);
                }
            }
            case SIDEBAR -> sidebar(viewer, layout.rows(keys), name);
        }
    }

    private void sidebar(Player viewer, List<Component> rows, String name) {
        UUID id = viewer.getUniqueId();
        Scoreboard board = boards.get(id);
        if (board == null) {
            before.put(id, viewer.getScoreboard());
            board = Bukkit.getScoreboardManager().getNewScoreboard();
            Objective objective = board.registerNewObjective("keystrokes", Criteria.DUMMY, Component.text("Keystrokes"));
            objective.setDisplaySlot(DisplaySlot.SIDEBAR);
            objective.numberFormat(NumberFormat.blank());
            boards.put(id, board);
            viewer.setScoreboard(board);
        }
        Objective objective = board.getObjective("keystrokes");
        if (objective == null) return;
        objective.displayName(name == null ? Component.text("Keystrokes", NamedTextColor.WHITE)
                : Component.text(name, NamedTextColor.WHITE));
        for (int i = 0; i < rows.size(); i++) {
            var score = objective.getScore("row" + i);
            score.setScore(rows.size() - i);
            score.customName(rows.get(i));
        }
    }

    /** Takes away whatever is showing for this viewer. */
    void clear(Player viewer) {
        UUID id = viewer.getUniqueId();
        Prefs.Display was = shown.remove(id);
        if (was == Prefs.Display.ACTION_BAR) viewer.sendActionBar(Component.empty());
        BossBar bar = bars.remove(id);
        if (bar != null) viewer.hideBossBar(bar);
        if (boards.remove(id) != null) {
            Scoreboard old = before.remove(id);
            viewer.setScoreboard(old != null ? old : Bukkit.getScoreboardManager().getMainScoreboard());
        }
    }

    boolean showing(Player viewer) {
        return shown.containsKey(viewer.getUniqueId());
    }

    /** For players who left, nothing to send. */
    void forget(UUID id) {
        shown.remove(id);
        bars.remove(id);
        boards.remove(id);
        before.remove(id);
    }
}

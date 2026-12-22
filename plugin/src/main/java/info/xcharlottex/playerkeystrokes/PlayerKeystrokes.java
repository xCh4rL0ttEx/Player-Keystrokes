package info.xcharlottex.playerkeystrokes;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Input;
import org.bukkit.NamespacedKey;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerAnimationType;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class PlayerKeystrokes extends JavaPlugin implements Listener {

    private final Clicks clicks = new Clicks();
    // staff watching someone: viewer -> player they watch
    private final Map<UUID, UUID> watching = new HashMap<>();
    // who had keys on their action bar last time, so it can be cleared once
    private final Set<UUID> showing = new HashSet<>();
    private NamespacedKey ownKey;
    private Layout layout;
    private boolean ownByDefault;
    private boolean spectators;
    private BukkitTask task;

    @Override
    public void onEnable() {
        ownKey = new NamespacedKey(this, "show_own");
        saveDefaultConfig();
        load();
        getServer().getPluginManager().registerEvents(this, this);
        KeystrokesCommand command = new KeystrokesCommand(this);
        PluginCommand keystrokes = getCommand("keystrokes");
        if (keystrokes != null) {
            keystrokes.setExecutor(command);
            keystrokes.setTabCompleter(command);
        }
    }

    @Override
    public void onDisable() {
        for (UUID id : showing) {
            Player player = Bukkit.getPlayer(id);
            if (player != null) player.sendActionBar(Component.empty());
        }
        showing.clear();
    }

    void load() {
        reloadConfig();
        layout = new Layout(color("pressed-colour", NamedTextColor.WHITE),
                color("released-colour", NamedTextColor.DARK_GRAY),
                getConfig().getBoolean("show-cps", true));
        ownByDefault = getConfig().getBoolean("show-own-by-default", false);
        spectators = getConfig().getBoolean("spectators", true);
        int every = Math.max(1, getConfig().getInt("update-ticks", 2));
        if (task != null) task.cancel();
        task = Bukkit.getScheduler().runTaskTimer(this, this::update, every, every);
    }

    private TextColor color(String path, TextColor fallback) {
        TextColor color = TextColor.fromHexString(getConfig().getString(path, ""));
        return color == null ? fallback : color;
    }

    // ---- who sees what ----

    boolean showsOwn(Player player) {
        return player.getPersistentDataContainer().getOrDefault(ownKey, PersistentDataType.BOOLEAN, ownByDefault);
    }

    void setShowsOwn(Player player, boolean on) {
        player.getPersistentDataContainer().set(ownKey, PersistentDataType.BOOLEAN, on);
    }

    void watch(Player viewer, Player target) {
        watching.put(viewer.getUniqueId(), target.getUniqueId());
    }

    boolean stopWatching(Player viewer) {
        return watching.remove(viewer.getUniqueId()) != null;
    }

    /** The player whose keys this viewer should see, or null. */
    private Player targetOf(Player viewer) {
        UUID watched = watching.get(viewer.getUniqueId());
        if (watched != null) {
            Player target = Bukkit.getPlayer(watched);
            if (target != null) return target;
            watching.remove(viewer.getUniqueId());
        }
        if (spectators && viewer.getGameMode() == GameMode.SPECTATOR) {
            Entity target = viewer.getSpectatorTarget();
            if (target instanceof Player player) return player;
        }
        return showsOwn(viewer) ? viewer : null;
    }

    private void update() {
        long now = System.currentTimeMillis();
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            Player target = targetOf(viewer);
            if (target == null) {
                if (showing.remove(viewer.getUniqueId())) viewer.sendActionBar(Component.empty());
                continue;
            }
            showing.add(viewer.getUniqueId());
            String name = target == viewer ? null : target.getName();
            viewer.sendActionBar(layout.line(keysOf(target, now), name));
        }
    }

    private Keys keysOf(Player player, long now) {
        Input input = player.getCurrentInput();
        UUID id = player.getUniqueId();
        return new Keys(input.isForward(), input.isBackward(), input.isLeft(), input.isRight(),
                input.isJump(), input.isSneak(), input.isSprint(),
                clicks.leftDown(id, now), clicks.rightDown(id, now),
                clicks.leftCps(id, now), clicks.rightCps(id, now));
    }

    // ---- clicks ----

    // every left click swings the arm, even at nothing
    @EventHandler(priority = EventPriority.MONITOR)
    public void onSwing(PlayerAnimationEvent event) {
        if (event.getAnimationType() == PlayerAnimationType.ARM_SWING) {
            clicks.left(event.getPlayer().getUniqueId(), System.currentTimeMillis());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onUse(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            clicks.right(event.getPlayer().getUniqueId(), System.currentTimeMillis());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onUseEntity(PlayerInteractEntityEvent event) {
        if (event.getHand() == EquipmentSlot.HAND) {
            clicks.right(event.getPlayer().getUniqueId(), System.currentTimeMillis());
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        clicks.forget(id);
        watching.remove(id);
        showing.remove(id);
    }
}

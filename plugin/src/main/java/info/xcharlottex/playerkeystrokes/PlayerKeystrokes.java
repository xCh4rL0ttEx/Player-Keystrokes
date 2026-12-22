package info.xcharlottex.playerkeystrokes;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Input;
import org.bukkit.NamespacedKey;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.FileConfiguration;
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
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PlayerKeystrokes extends JavaPlugin implements Listener {

    private final Clicks clicks = new Clicks();
    private final Displays displays = new Displays();
    // staff watching someone: viewer -> player they watch
    private final Map<UUID, UUID> watching = new HashMap<>();
    private NamespacedKey ownKey, pressedKey, releasedKey, displayKey, styleKey, cpsKey;
    private Prefs defaults;
    private boolean ownByDefault;
    private boolean spectators;
    private boolean lockColours, lockDisplay, lockStyle, lockCps;
    private BukkitTask task;

    @Override
    public void onEnable() {
        ownKey = new NamespacedKey(this, "show_own");
        pressedKey = new NamespacedKey(this, "pressed");
        releasedKey = new NamespacedKey(this, "released");
        displayKey = new NamespacedKey(this, "display");
        styleKey = new NamespacedKey(this, "style");
        cpsKey = new NamespacedKey(this, "cps");
        saveDefaultConfig();
        load();
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getPluginManager().registerEvents(new SettingsMenu(this), this);
        KeystrokesCommand command = new KeystrokesCommand(this);
        PluginCommand keystrokes = getCommand("keystrokes");
        if (keystrokes != null) {
            keystrokes.setExecutor(command);
            keystrokes.setTabCompleter(command);
        }
    }

    @Override
    public void onDisable() {
        for (Player player : Bukkit.getOnlinePlayers()) displays.clear(player);
    }

    void load() {
        reloadConfig();
        FileConfiguration c = getConfig();
        // older configs had these at the top
        defaults = new Prefs(
                c.getString("defaults.pressed-colour", c.getString("pressed-colour", "#FFFFFF")),
                c.getString("defaults.released-colour", c.getString("released-colour", "#555555")),
                Prefs.parse(Prefs.Display.class, c.getString("defaults.display"), Prefs.Display.ACTION_BAR),
                Prefs.parse(Layout.Style.class, c.getString("defaults.style"), Layout.Style.COMPACT),
                c.getBoolean("defaults.show-cps", c.getBoolean("show-cps", true)));
        ownByDefault = c.getBoolean("show-own-by-default", false);
        spectators = c.getBoolean("spectators", true);
        lockColours = !c.getBoolean("players-can-change.colours", true);
        lockDisplay = !c.getBoolean("players-can-change.display", true);
        lockStyle = !c.getBoolean("players-can-change.style", true);
        lockCps = !c.getBoolean("players-can-change.cps", true);
        int every = Math.max(1, c.getInt("update-ticks", 2));
        if (task != null) task.cancel();
        // settings may have changed how things are shown
        for (Player player : Bukkit.getOnlinePlayers()) displays.clear(player);
        task = Bukkit.getScheduler().runTaskTimer(this, this::update, every, every);
    }

    // ---- settings ----

    boolean locked(String what) {
        return switch (what) {
            case "colours" -> lockColours;
            case "display" -> lockDisplay;
            case "style" -> lockStyle;
            case "cps" -> lockCps;
            default -> false;
        };
    }

    Prefs prefs(Player player) {
        PersistentDataContainer data = player.getPersistentDataContainer();
        return new Prefs(
                lockColours ? defaults.pressed() : data.getOrDefault(pressedKey, PersistentDataType.STRING, defaults.pressed()),
                lockColours ? defaults.released() : data.getOrDefault(releasedKey, PersistentDataType.STRING, defaults.released()),
                lockDisplay ? defaults.display() : Prefs.parse(Prefs.Display.class, data.get(displayKey, PersistentDataType.STRING), defaults.display()),
                lockStyle ? defaults.style() : Prefs.parse(Layout.Style.class, data.get(styleKey, PersistentDataType.STRING), defaults.style()),
                lockCps ? defaults.cps() : data.getOrDefault(cpsKey, PersistentDataType.BOOLEAN, defaults.cps()));
    }

    void setPressed(Player p, String hex) { p.getPersistentDataContainer().set(pressedKey, PersistentDataType.STRING, hex); }

    void setReleased(Player p, String hex) { p.getPersistentDataContainer().set(releasedKey, PersistentDataType.STRING, hex); }

    void setDisplay(Player p, Prefs.Display d) { p.getPersistentDataContainer().set(displayKey, PersistentDataType.STRING, d.name()); }

    void setStyle(Player p, Layout.Style s) { p.getPersistentDataContainer().set(styleKey, PersistentDataType.STRING, s.name()); }

    void setCps(Player p, boolean on) { p.getPersistentDataContainer().set(cpsKey, PersistentDataType.BOOLEAN, on); }

    /** Back to the server's defaults. */
    void resetPrefs(Player p) {
        PersistentDataContainer data = p.getPersistentDataContainer();
        for (NamespacedKey key : new NamespacedKey[]{pressedKey, releasedKey, displayKey, styleKey, cpsKey}) data.remove(key);
    }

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

    // ---- showing ----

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
                if (displays.showing(viewer)) displays.clear(viewer);
                continue;
            }
            String name = target == viewer ? null : target.getName();
            displays.show(viewer, prefs(viewer), keysOf(target, now), name);
        }
    }

    Keys keysOf(Player player, long now) {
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
        displays.forget(id);
    }
}

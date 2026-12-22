package info.xcharlottex.playerkeystrokes

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.Component.text
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryDragEvent
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.InventoryHolder
import org.bukkit.inventory.ItemStack

/** /keystrokes settings: each player picks their own look. */
internal class SettingsMenu(private val plugin: PlayerKeystrokes) : Listener {

    private class Holder(val player: Player) : InventoryHolder {
        lateinit var inv: Inventory
        override fun getInventory() = inv
    }

    fun open(player: Player) {
        val holder = Holder(player)
        holder.inv = Bukkit.createInventory(holder, 27, text("Keystrokes settings"))
        fill(holder)
        player.openInventory(holder.inv)
    }

    private fun plain(s: String, color: NamedTextColor = NamedTextColor.WHITE) =
        text(s, color).decoration(TextDecoration.ITALIC, false)

    private fun item(material: Material, name: String, vararg lore: Component): ItemStack {
        val item = ItemStack(material)
        item.editMeta {
            it.displayName(plain(name))
            it.lore(lore.toList())
        }
        return item
    }

    private fun lockedLine(what: String) =
        if (plugin.locked(what)) plain("Locked by the server", NamedTextColor.RED)
        else plain("Left-click: next, right-click: back", NamedTextColor.GRAY)

    private fun fill(holder: Holder) {
        val player = holder.player
        val prefs = plugin.prefs(player)
        val inv = holder.inv
        val glass = item(Material.GRAY_STAINED_GLASS_PANE, " ")
        for (i in 0 until inv.size) inv.setItem(i, glass)

        val sample = Keys(true, false, false, true, false, false, true, true, false, 7, 2)
        inv.setItem(4, item(Material.KNOWLEDGE_BOOK, "Preview",
            prefs.layout().line(sample, null).decoration(TextDecoration.ITALIC, false),
            plain("W, D, Sprint and left click held", NamedTextColor.DARK_GRAY)))

        val pressed = Prefs.find(prefs.pressed())
        inv.setItem(10, item(pressed.dye(), "Pressed colour: ${pressed.name()}",
            plain("Keys you're holding", NamedTextColor.GRAY), lockedLine("colours")))
        val released = Prefs.find(prefs.released())
        inv.setItem(11, item(released.dye(), "Released colour: ${released.name()}",
            plain("Keys you aren't holding", NamedTextColor.GRAY), lockedLine("colours")))

        val displayIcon = when (prefs.display()) {
            Prefs.Display.ACTION_BAR -> Material.NAME_TAG
            Prefs.Display.BOSS_BAR -> Material.DRAGON_HEAD
            Prefs.Display.SIDEBAR -> Material.OAK_SIGN
        }
        inv.setItem(13, item(displayIcon, "Shown on: ${prefs.display().label}",
            plain("Action bar, boss bar or sidebar", NamedTextColor.GRAY), lockedLine("display")))

        inv.setItem(14, item(if (prefs.style() == Layout.Style.ARROWS) Material.ARROW else Material.FEATHER,
            "Style: " + if (prefs.style() == Layout.Style.ARROWS) "Arrows (▲ ◀ ▼ ▶)" else "Compact (W A S D)",
            lockedLine("style")))

        inv.setItem(15, item(Material.CLOCK, "Clicks per second: " + if (prefs.cps()) "On" else "Off",
            if (plugin.locked("cps")) plain("Locked by the server", NamedTextColor.RED) else plain("Click to change", NamedTextColor.GRAY)))

        val own = plugin.showsOwn(player)
        inv.setItem(16, item(if (own) Material.LIME_DYE else Material.GRAY_DYE, "Show my keys: " + if (own) "On" else "Off",
            plain("Click to change", NamedTextColor.GRAY)))

        inv.setItem(22, item(Material.BARRIER, "Reset to the server's defaults"))
    }

    @EventHandler
    fun onClick(event: InventoryClickEvent) {
        val holder = event.view.topInventory.holder as? Holder ?: return
        event.isCancelled = true
        if (event.clickedInventory != event.view.topInventory) return
        val player = holder.player
        val back = event.isRightClick
        val prefs = plugin.prefs(player)
        when (event.slot) {
            10 -> if (!plugin.locked("colours")) plugin.setPressed(player, Prefs.step(prefs.pressed(), back))
            11 -> if (!plugin.locked("colours")) plugin.setReleased(player, Prefs.step(prefs.released(), back))
            13 -> if (!plugin.locked("display")) {
                val all = Prefs.Display.entries
                val n = all.size
                plugin.setDisplay(player, all[(prefs.display().ordinal + if (back) n - 1 else 1) % n])
            }
            14 -> if (!plugin.locked("style")) {
                plugin.setStyle(player, if (prefs.style() == Layout.Style.ARROWS) Layout.Style.COMPACT else Layout.Style.ARROWS)
            }
            15 -> if (!plugin.locked("cps")) plugin.setCps(player, !prefs.cps())
            16 -> plugin.setShowsOwn(player, !plugin.showsOwn(player))
            22 -> plugin.resetPrefs(player)
            else -> return
        }
        fill(holder)
    }

    @EventHandler
    fun onDrag(event: InventoryDragEvent) {
        if (event.view.topInventory.holder is Holder) event.isCancelled = true
    }
}

package info.xcharlottex.playerkeystrokes

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.Component.text
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Bukkit
import org.bukkit.command.Command
import org.bukkit.command.CommandSender
import org.bukkit.command.TabExecutor
import org.bukkit.entity.Player

/** /keystrokes [on|off|watch <player>|watch off|reload] */
internal class KeystrokesCommand(private val plugin: PlayerKeystrokes) : TabExecutor {

    private val menu = SettingsMenu(plugin)

    private val tag = Component.textOfChildren(
        text("[", NamedTextColor.WHITE), text("Keystrokes", NamedTextColor.AQUA), text("] ", NamedTextColor.WHITE))

    private fun tell(to: CommandSender, message: String) = to.sendMessage(tag.append(text(message, NamedTextColor.GRAY)))

    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        val action = args.getOrNull(0)?.lowercase()
        if (action == "reload") {
            if (!sender.hasPermission("playerkeystrokes.reload")) return tell(sender, "You can't do that.").let { true }
            plugin.load()
            tell(sender, "Reloaded the config.")
            return true
        }
        val player = sender as? Player ?: return tell(sender, "Only players can use this.").let { true }
        when (action) {
            null, "toggle" -> setOwn(player, !plugin.showsOwn(player))
            "on" -> setOwn(player, true)
            "off" -> setOwn(player, false)
            "watch" -> watch(player, args.getOrNull(1))
            "settings", "menu" -> menu.open(player)
            else -> tell(player, "Use /$label, /$label on, /$label off, /$label settings or /$label watch <player>.")
        }
        return true
    }

    private fun setOwn(player: Player, on: Boolean) {
        plugin.setShowsOwn(player, on)
        tell(player, if (on) "Your keystrokes are now shown on your action bar." else "Your keystrokes are now hidden.")
    }

    private fun watch(player: Player, name: String?) {
        if (!player.hasPermission("playerkeystrokes.watch")) return tell(player, "You can't watch other players' keys.")
        if (name == null || name.equals("off", true)) {
            tell(player, if (plugin.stopWatching(player)) "Stopped watching." else "You aren't watching anyone.")
            return
        }
        val target = Bukkit.getPlayerExact(name) ?: return tell(player, "$name isn't online.")
        plugin.watch(player, target)
        tell(player, "Now showing ${target.name}'s keys. Use /keystrokes watch off to stop.")
    }

    override fun onTabComplete(sender: CommandSender, command: Command, alias: String, args: Array<out String>): List<String> {
        val options = when (args.size) {
            1 -> buildList {
                addAll(listOf("on", "off", "settings"))
                if (sender.hasPermission("playerkeystrokes.watch")) add("watch")
                if (sender.hasPermission("playerkeystrokes.reload")) add("reload")
            }
            2 -> if (args[0].equals("watch", true) && sender.hasPermission("playerkeystrokes.watch"))
                listOf("off") + Bukkit.getOnlinePlayers().map { it.name } else emptyList()
            else -> emptyList()
        }
        return options.filter { it.startsWith(args.last(), true) }
    }
}

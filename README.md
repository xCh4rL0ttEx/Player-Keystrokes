<img src="images/banner.png" alt="Player Keystrokes: see every key and click, on servers and in your game">

# Player Keystrokes

Shows the keys and clicks a player presses: W, A, S, D, jump, sneak, sprint, left and right click, and clicks per second. Handy for PvP, recording videos, streams, teaching new players and keeping an eye on suspicious players.

## Contents

- [Which one do I need?](#which-one-do-i-need)
- [The plugin (for servers)](#the-plugin-for-servers)
- [The mod (for players)](#the-mod-for-players)
- [Questions](#questions)
- [Building it yourself](#building-it-yourself)
- [Changelog](#changelog)

## Which one do I need?

It comes in two parts. Use either one, or both:

| | Plugin | Mod |
| --- | --- | --- |
| For | Server owners | Normal players |
| Runs on | A Paper server | Your own game, with Fabric |
| Shows keys | On the action bar, a boss bar or the sidebar | As boxes on your screen |
| Players can change | Colours, where it shows, style, clicks per second | Colours, see-through, size, position, style and what's shown |
| Players need to install anything | No | Yes, the mod |
| See other players' keys | Yes | No, only your own |

Both are for Minecraft Java 26.3 and need Java 25.

## The plugin (for servers)

Players see their keys on the action bar, just above the hotbar. Keys that are held down light up in bold, and the rest stay grey. Each player can change how it looks and where it shows with `/keystrokes settings`.

<img src="images/plugin.png" alt="A staff member watching CaveGoose's keys on the action bar, with W, D, Sprint and LMB held">

This is a drawn preview with a made-up player, so it may look slightly different in the game.

### What it shows

| Shown as | What it means |
| --- | --- |
| `W` `A` `S` `D` | Walking forwards, left, backwards and right |
| `Jump` | Holding the jump key |
| `Sneak` | Holding the sneak key |
| `Sprint` | Holding the sprint key |
| `LMB 7` | Left clicks, with how many in the last second |
| `RMB 2` | Right clicks, with how many in the last second |

When you're watching someone else, their name is shown at the start of the line.

### Making it your own

`/keystrokes settings` opens a menu where each player picks their own look. It's saved, so it stays the same after they leave and rejoin.

| Setting | Choices |
| --- | --- |
| Pressed colour | White, light grey, grey, black, aqua, Sentinel blue, green, yellow, gold, red, pink or purple |
| Released colour | The same colours |
| Shown on | The action bar, a boss bar at the top of the screen, or the sidebar on the right |
| Style | Compact (`W A S D`) or arrows (`▲ ◀ ▼ ▶`) |
| Clicks per second | On or off |
| Show my keys | On or off |

Left-click a setting to go forwards through the choices, and right-click to go back. A preview at the top of the menu shows how it will look, and **Reset** puts everything back to the server's defaults.

<img src="images/displays.png" alt="The three places keys can show: a boss bar at the top, the sidebar on the right and the action bar above the hotbar">

The sidebar uses the scoreboard on the right of the screen, so while it's showing keys it takes the place of any other sidebar from another plugin. That comes back when you switch to the action bar or boss bar, or turn your keys off.

### Commands

- `/keystrokes` turns your own keys on or off. `/keystrokes on` and `/keystrokes off` work too
- **Spectators:** in spectator mode, click a player to spectate them and you see their keys
- **Staff:** `/keystrokes watch <player>` shows any player's keys on your action bar, and `/keystrokes watch off` stops it
- `/keystrokes reload` reloads the config
- Whether a player has it on is saved, so it stays the same after they leave and rejoin

| Command | What it does |
| --- | --- |
| `/keystrokes` | Turns your own keys on or off |
| `/keystrokes on` or `off` | Turns your own keys on or off |
| `/keystrokes settings` | Opens the menu to change how your keys look |
| `/keystrokes watch <player>` | Shows that player's keys on your action bar |
| `/keystrokes watch off` | Stops watching |
| `/keystrokes reload` | Reloads the config |

`/keys` and `/ks` work as short versions.

### Who sees what

If more than one applies, the first one wins:

1. Staff watching someone with `/keystrokes watch` see that player
2. Spectators spectating a player see that player
3. Everyone else sees their own keys, if they've turned them on

Nothing is ever shown to the player being watched, so they won't know.

### Installing

1. Download `Player-Keystrokes-Plugin-<version>.jar` from [Releases](https://github.com/xCh4rL0ttEx/Player-Keystrokes/releases)
2. Put it in your server's `plugins` folder
3. Restart the server

### Permissions

| Permission | What it lets you do | Default |
| --- | --- | --- |
| `playerkeystrokes.use` | Show your own keys | Everyone |
| `playerkeystrokes.watch` | Watch any player's keys | Operators |
| `playerkeystrokes.reload` | Reload the config | Operators |

### Config

| Setting | What it does | Default |
| --- | --- | --- |
| `show-own-by-default` | Show players their own keys when they first join | `false` |
| `spectators` | Spectators see the keys of who they spectate | `true` |
| `defaults.pressed-colour` | Colour of held keys, as hex | `#FFFFFF` |
| `defaults.released-colour` | Colour of keys that aren't held, as hex | `#555555` |
| `defaults.display` | `action-bar`, `boss-bar` or `sidebar` | `action-bar` |
| `defaults.style` | `compact` or `arrows` | `compact` |
| `defaults.show-cps` | Show clicks per second | `true` |
| `players-can-change.colours` | Let players pick their own colours | `true` |
| `players-can-change.display` | Let players pick where keys show | `true` |
| `players-can-change.style` | Let players pick the style | `true` |
| `players-can-change.cps` | Let players turn clicks per second on or off | `true` |
| `update-ticks` | How often it updates (20 is once a second) | `2` |

The `defaults` are what players get until they change something. Set any `players-can-change` setting to `false` to lock it to the default for everyone. Locked settings show as "Locked by the server" in the menu. Configs from version 0.1.0 still work, their colours and clicks per second become the new defaults.

### Good to know

- The server only hears about a right click when it does something, like using an item, placing a block or clicking a block or mob. A right click at nothing with an empty hand doesn't count.
- The action bar is shared, so another plugin that uses it at the same time can flicker with this one. If that happens, the boss bar or sidebar avoids it.
- The action bar, boss bar and sidebar can't be see-through or dragged around, because Minecraft doesn't let servers do that. The mod can.

## The mod (for players)

The classic keystrokes on your screen: W, A, S and D, LMB and RMB with clicks per second, and a space bar. Held keys turn white. It works on any server, and in singleplayer.

<img src="images/mod.png" alt="The keystrokes in the top left corner of the screen, with W, A, left click and space held">

This is a drawn preview, so it may look slightly different in the game.

| Key | What it does |
| --- | --- |
| **O** | Opens the settings |
| **K** | Shows or hides the keystrokes |
| **J** | Moves them to the next corner of the screen |

You can change all three in Options, Controls, Key Binds, under Player Keystrokes. If you have [Mod Menu](https://modrinth.com/mod/modmenu), the settings are also on the Config button next to Player Keystrokes in the mods list. Mod Menu isn't needed.

### Settings

<img src="images/styles.png" alt="Four looks: Classic, Sentinel Blue with rounded corners, Purple with an outline, and Red with Shift and Sprint boxes">

The settings screen has two tabs. A live copy of your keystrokes stays on screen while you change things, pressing keys by itself so you can see both colours.

**Look**

- **Preset:** Classic, Sentinel Blue, Purple, Red, Green or Rainbow
- **Rainbow:** colours that slowly cycle through the rainbow
- **Colours:** type any hex colour, like `#1E6FD9`, for the background, pressed background, text and pressed text. A colour turns red while it isn't a real colour yet
- **See-through:** how much you can see through the keys, from 0% (solid) to 100% (invisible), with its own slider for pressed keys
- **Rounded corners**, **Outline** and **Text shadow**
- **Fade:** keys fade back out when let go instead of changing straight away

**Layout**

- **Drag the keystrokes** anywhere on the screen. They stay in the same spot if you resize the window
- **Size:** 50% to 200%
- **Move to a corner:** jumps to the next corner
- **What's shown:** turn W A S D, the mouse buttons, clicks per second and the space bar on or off, or add **Shift** and **Sprint** boxes
- **Shown:** the same as pressing K
- **Reset everything** goes back to how it was when you first installed it

Everything is saved in `config/player-keystrokes.json` in your Minecraft folder as soon as you close the settings.

They're hidden when you press F1 to hide the HUD, like the rest of the screen.

### Installing

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 26.3
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) in your `mods` folder
3. Download `Player-Keystrokes-Mod-<version>.jar` from [Releases](https://github.com/xCh4rL0ttEx/Player-Keystrokes/releases) and put it in your `mods` folder too
4. Start Minecraft with the Fabric profile

The mod only shows what you press on your own screen. It doesn't press anything for you or give you an advantage.

## Questions

**Can I use the mod on servers?**
Yes. It only draws on your own screen and doesn't send anything to the server, so it works anywhere. It's the same kind of mod as a minimap or FPS counter, but always check a server's rules if you're unsure.

**Will it get me flagged by an anti-cheat?**
No. It doesn't change how you move, attack or click. [Sentinel-Anticheat](https://github.com/xCh4rL0ttEx/Sentinel-Anticheat) doesn't flag it.

**Do I need both?**
No. They work on their own. A server can run the plugin while players use the mod, and both will show the same keys.

**Why does the plugin show fewer right clicks than the mod?**
The server is only told about a right click when it does something. The mod reads your mouse directly, so it sees every click.

**Does it work with Forge, NeoForge, Spigot or Bukkit?**
Not at the moment. The mod is for Fabric and the plugin is for Paper (and servers built on Paper, like Purpur).

**Does it work on Bedrock?**
No, it's for Java Edition only.

## Building it yourself

You need Java 25. Then run:

```
./gradlew build
```

The plugin ends up in `plugin/build/libs` and the mod in `mod/build/libs`. The plugin is written in Java and Kotlin, and the mod in Java.

## Changelog

### 0.2.0

- Mod: a settings screen (**O**, or through Mod Menu) with presets, any hex colour, rainbow, see-through sliders, size, drag to move, rounded corners, outline, text shadow, fade, and turning each part on or off, plus Shift and Sprint boxes
- Plugin: `/keystrokes settings` for each player's own colours, where keys show (action bar, boss bar or sidebar), compact or arrows style and clicks per second
- Plugin: server defaults and the option to lock any setting

### 0.1.0

- First version, with the Paper plugin and the Fabric mod

## Feedback

Found a bug or have an idea? Open an issue on this repo.

## Licence

Free to use and change for yourself. You can't reupload, share or sell it without permission. See [LICENSE](LICENSE) for the full terms.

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
| Shows keys | On the action bar | As boxes on your screen |
| Players need to install anything | No | Yes, the mod |
| See other players' keys | Yes | No, only your own |

Both are for Minecraft Java 26.3 and need Java 25.

## The plugin (for servers)

Players see their keys on the action bar, just above the hotbar. Keys that are held down light up in bold white, and the rest stay grey.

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
| `show-cps` | Show clicks per second | `true` |
| `pressed-colour` | Colour of held keys | `#FFFFFF` |
| `released-colour` | Colour of keys that aren't held | `#555555` |
| `update-ticks` | How often it updates (20 is once a second) | `2` |

### Good to know

- The server only hears about a right click when it does something, like using an item, placing a block or clicking a block or mob. A right click at nothing with an empty hand doesn't count.
- The action bar is shared, so another plugin that uses it at the same time can flicker with this one.

## The mod (for players)

The classic keystrokes on your screen: W, A, S and D, LMB and RMB with clicks per second, and a space bar. Held keys turn white. It works on any server, and in singleplayer.

<img src="images/mod.png" alt="The keystrokes in the top left corner of the screen, with W, A, left click and space held">

This is a drawn preview, so it may look slightly different in the game.

- **K** shows or hides it
- **J** moves it to the next corner of the screen

You can change both keys in Options, Controls, Key Binds, under Player Keystrokes.

### Settings

Your choices are saved in `config/player-keystrokes.json` in your Minecraft folder. You can edit it with any text editor while the game is closed:

| Setting | What it does | Default |
| --- | --- | --- |
| `enabled` | Whether the keystrokes are showing | `true` |
| `corner` | `0` top left, `1` top right, `2` bottom left, `3` bottom right | `0` |
| `showCps` | Show clicks per second under LMB and RMB | `true` |
| `showSpace` | Show the space bar | `true` |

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

### 0.1.0

- First version, with the Paper plugin and the Fabric mod

## Feedback

Found a bug or have an idea? Open an issue on this repo.

## Licence

Free to use and change for yourself. You can't reupload, share or sell it without permission. See [LICENSE](LICENSE) for the full terms.

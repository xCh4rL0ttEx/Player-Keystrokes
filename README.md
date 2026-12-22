# Player Keystrokes

Shows the keys and clicks a player presses: W, A, S, D, jump, sneak, sprint, left and right click, and clicks per second. Handy for PvP, recording videos, streams and keeping an eye on players.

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

Players see their keys on the action bar above the hotbar:

```
W A S D  Jump  Sneak  Sprint  LMB 7 | RMB 2
```

Keys that are held down light up in white.

- `/keystrokes` turns your own keys on or off. `/keystrokes on` and `/keystrokes off` work too
- **Spectators:** in spectator mode, click a player to spectate them and you see their keys
- **Staff:** `/keystrokes watch <player>` shows any player's keys on your action bar, and `/keystrokes watch off` stops it
- `/keystrokes reload` reloads the config
- Whether a player has it on is saved, so it stays the same after they leave and rejoin

`/keys` and `/ks` work as short versions.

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

- **K** shows or hides it
- **J** moves it to the next corner of the screen

You can change both keys in Options, Controls, Key Binds, under Player Keystrokes. Your choices are saved in `config/player-keystrokes.json`, where you can also turn off the clicks per second (`showCps`) or the space bar (`showSpace`).

### Installing

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 26.3
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) in your `mods` folder
3. Download `Player-Keystrokes-Mod-<version>.jar` from [Releases](https://github.com/xCh4rL0ttEx/Player-Keystrokes/releases) and put it in your `mods` folder too
4. Start Minecraft with the Fabric profile

The mod only shows what you press on your own screen. It doesn't press anything for you or give you an advantage.

## Feedback

Found a bug or have an idea? Open an issue on this repo.

## Licence

Free to use and change for yourself. You can't reupload, share or sell it without permission. See [LICENSE](LICENSE) for the full terms.

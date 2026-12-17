# Mcpack Mana Bar

A standalone, client-side replacement for **Unified Mana**'s HUD bar.

It reads the shared Unified Mana pool (`com.unifiedmana.client.ClientManaData`) and draws a slim
bar — 92×4 px, 1px dark frame, dark track, sky-blue fill that turns red at ≤25 %, a 1px top gloss,
and a 0.75× `current / max` readout on the right. Hidden while the pool is full and unchanged for
3 seconds. It keeps no mana value of its own, so any mod or addon that feeds Unified Mana (Glyphcast
via `glyphcastmana`, other magic mods via their bridges) shows up in the same bar.

| | |
|---|---|
| Minecraft | 1.21.1 |
| Loader | NeoForge 21.1.265+ |
| Requires | Unified Mana (`unifiedmana`) 0.18.2+ |
| Environment | Client only |
| License | MIT |

## What it does

- Replaces Unified Mana's own bar: a client mixin cancels `ManaHudLayer.render` while
  `hud.replace_unified_bar = true`.
- Draws this mod's bar on a vanilla GUI layer (`registerAboveAll`), horizontally centred,
  `guiHeight - 58` (above the health / food / armour rows, clear of the hotbar).
- Set `hud.replace_unified_bar = false` to restore Unified Mana's own bar untouched — this mod then
  draws nothing.

## Configuration

`config/mcpackmanabar-client.toml` (generated on first launch; client only):

```toml
[hud]
  # Hide Unified Mana's built-in bar and show this mod's slim bar instead. False restores Unified Mana's bar.
  replace_unified_bar = true
  # Hide the bar while the pool is full and unchanged.
  hide_when_full = true
  # Seconds a full pool must stay unchanged before the bar hides.
  hide_when_full_delay_seconds = 3
  # Show 'current / max' to the right of the bar.
  show_numeric_value = true
  offset_x = 0
  offset_y = 0
```

## Build

```bash
./build.sh   # -> build/mcpackmanabar-1.0.0.jar
```

Needs the jars listed in `build.sh` under `libs/` (Minecraft 1.21.1 official-name jar, NeoForge
21.1.268 loader jars, Mixin, Unified Mana 0.18.2). `*.jar` is git-ignored.

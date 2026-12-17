# Glyphcast Mana

Unified Mana bridge for **Glyphcast** (published on CurseForge as *Drawn Magic*).
It puts Glyphcast's drawing and casting on a shared **Unified Mana** pool: one mana bar, one pool
shared with any other magic mod you run, with real costs for drawing strokes and for casting spells.

| | |
|---|---|
| Minecraft | 1.21.1 |
| Loader | NeoForge 21.1.265+ |
| Requires | Glyphcast (`glyphcast`) 1.1.0+, Unified Mana (`unifiedmana`) 0.18.2+, dungeon-manager (`dungeonmanager`, which grants the `ability_core` slot and the world-rule key map) |
| Environment | Client and server (both sides must install the same four jars) |
| License | MIT |

## What it does

- **Mana source** — registers a Unified Mana source provider (`glyphcastmana:glyphcast`) that adds
  capacity and regeneration to the shared Unified Mana pool (defaults: 100 UMP max, 2 UMP/s).
  Unified Mana draws its own HUD bar; this mod adds no HUD of its own.
- **Cast cost** — every successful cast is charged the configured cost for that spell. If the pool
  cannot cover it, the cast is cancelled and the action bar shows what was needed vs. what is left.
  A cast that Glyphcast itself would drop (its own cooldown, a fizzled glyph, a spell disabled in
  Glyphcast's config) is never charged.
- **Drawing cost** — every new stroke (one press of the draw key) is charged a fixed stroke cost.
  If the pool cannot cover a stroke, the drawing is aborted and the action bar says so. The client
  only asks; the server decides and deducts.
- **Optional keep-away** — Glyphcast gives every player a Spell Tome automatically on first login.
  Set `tome_gift.block_auto_gift = true` (the default) to suppress that gift.
- **World-rule key gate** — with `gate.require_world_rule_key = true` (the default) Glyphcast spells
  only work while the `ability_core` Curios slot holds `glyphcast:spell_tome`. The slot, the
  "is my ability active" lookup (`AbilityCore.isActive(player, "glyphcast")`) and the client sync
  (`ClientAbilityCore`) all live in **dungeon-manager**; this mod only asks that one boolean. Without
  the key the client-side input gate (`DrawingGateMixin`) swallows Glyphcast's keys and cancels any
  drawing (so V / left-click / K don't fire and don't fight other mods for the key), and the server
  cancels the cast as a fallback. Strokes are not charged either.
- **Recipe removal** — Glyphcast ships a Spell Tome recipe (book + lapis + glowstone dust). This mod
  drops `glyphcast:spell_tome` from the recipe map before recipes are built, so it is never
  craftable, never synced to clients (EMI/REI/JEI show no recipe) and `/reload` cannot bring it
  back; `data/c/tags/item/hidden_from_recipe_viewers.json` also hides the item from EMI's item index.
  Glyphcast's jar is untouched.

## Configuration

`config/glyphcastmana-common.toml` (generated on first launch; shared by server and client, server
values are authoritative for costs):

```toml
[mana]
  # Capacity this source adds to the shared Unified Mana pool, in UMP (0 = no pool).
  max_mana = 100.0
  # Mana regenerated per second by this source, in UMP.
  regen_per_second = 2.0

[drawing]
  # Mana charged each time a new stroke starts (one key press = one stroke). 0 disables.
  stroke_cost = 2.0

[casting]
  # Per-spell cast cost in UMP. 0 disables the cost for that spell. Spell ids are Glyphcast's own:
  fireball = 15.0
  lightning = 20.0
  shield = 12.0
  levitate = 8.0
  blink = 8.0
  freeze = 12.0
  heal = 15.0
  starfall = 25.0
  gust = 8.0
  wall = 10.0
  shockwave = 12.0
  tunnel = 8.0
  grow = 5.0
  light = 4.0
  recall = 20.0
  summon = 20.0

[tome_gift]
  # When true, the automatic Spell Tome given to each player on first login is suppressed.
  block_auto_gift = true

[gate]
  # When true, Glyphcast spells only work while glyphcast:spell_tome is worn in the ability_core slot.
  require_world_rule_key = true
```

## Client HUD

The replacement mana bar moved to its own mod, **mcpackmanabar** (`mcpack-dev/mana-bar/`), so any
addon that feeds Unified Mana shares one bar. See that mod's README for `config/mcpackmanabar-client.toml`.

## How it hooks in (for maintainers)

- Cast cost is charged at the head of `com.glyphcast.spell.SpellCaster.handleCast` (mixin, server
  side, `glyphcastmana.mixins.json`). It mirrors Glyphcast's own early exits (dead/spectator, cast
  cooldown via `LAST_CAST`, fizzle index `-1`, unknown or disabled spell) before charging, so a cast
  that would not happen costs nothing.
- Drawing cost is client-driven: the client watches Glyphcast's public
  `DrawingController.mode()` / `GlyphKeys.input.drawDown()` state and sends one `stroke_charge`
  packet per new stroke; the server checks and deducts from Unified Mana and replies with
  `mana_denied` when it cannot pay. On denial the client calls Glyphcast's package-private
  `DrawingController.cancel()` by reflection (Glyphcast is not modified or repackaged).
- The Spell Tome gift is suppressed by cancelling `com.glyphcast.item.TomeGift.onLogin`.
- The world-rule key gate is checked at the head of `SpellCaster.handleCast` (before mana is
  charged): `AbilityCore.isActive(player, "glyphcast")` (dungeon-manager reads the `ability_core`
  slot and maps the item to an ability id via `data/dungeonmanager/world_rule_keys.json`).
- Client input gate: `DrawingGateMixin` (client mixin, `glyphcastmana.mixins.json` → `client`)
  blocks `DrawingController.onClientTickEnd` while `ClientAbilityCore.isActive("glyphcast")` is
  false: queued clicks are drained and an ongoing drawing is cancelled.
- The recipe is removed by `RecipeManagerMixin` — `RecipeManager.apply(Map, ResourceManager,
  ProfilerFiller)` HEAD removes the `glyphcast:spell_tome` entry from the parsed JSON map.
- No assets/items/blocks of its own; only the config, three lang strings and one item tag.

## Known limits

- Tested against Glyphcast 1.1.0 and Unified Mana 0.18.2. Mixins target both mods' internals; a
  Glyphcast update that renames `SpellCaster.handleCast`, `TomeGift.onLogin`, `DrawingController.cancel`
  or the `LAST_CAST` field will break the hook (the mixin config is `required`, so the game will
  report it instead of silently dropping the costs).
- Cast costs are server-authoritative. Stroke costs are best-effort on the client side (the client
  asks; the server always decides whether to deduct). A modified client can skip the stroke
  requests, but it cannot cast without paying the cast cost.
- The Spell Tome suppression is applied after the fact (the gift method is cancelled). It assumes
  Glyphcast's `TomeGift.onLogin` is only called from its login handler.
- Glyphcast's own cast cooldown (`castCooldownTicks` in `config/glyphcast-common.toml`) still
  applies on top of mana costs.
- Server and client need the same Unified Mana version (its own requirement).

## Build

No Gradle needed (the upstream Maven is blocked on the build machine, so this repo uses `javac`
directly, same as the other mcpack mods):

```bash
./build.sh          # needs a JDK 21 and the jar list documented inside build.sh
```

Dependencies are not committed. Put these jars in `libs/` (or adjust the paths in `build.sh`):
`mc-1.21.1-official-client.jar`, `fancymodloader-loader-4.0.45.jar`, `mixin-0.8.5.jar`,
`slf4j-api-2.0.9.jar`, `brigadier-1.3.10.jar`, `glyphcast-1.1.0.jar`, `unifiedmana-0.18.2.jar`,
`dungeonmanager-1.0.0.jar` (copy the built dungeon-manager jar into `libs/`).
Output: `build/glyphcastmana-1.0.0.jar`.

## License

MIT — see `LICENSE`.

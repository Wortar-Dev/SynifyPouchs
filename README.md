# SynifyPouchs

**SynifyPouchs** is a feature-complete pouch / crate plugin for Paper 1.21+ servers. It comes with **34 fully configurable opening animations**, a complete in-game GUI editor, support for custom items from the most popular item plugins, rewards from any economy (Vault, PlayerPoints, vanilla exp, or any custom economy command), virtual pouch storage, PlaceholderAPI support, and full MiniMessage gradient text everywhere — no config editing required to get started, but everything can be tuned through YAML too.

![Java](https://img.shields.io/badge/Java-21-orange) ![Paper](https://img.shields.io/badge/Paper-1.21%2B-blue) ![License](https://img.shields.io/badge/license-MIT-green)

---

## ✨ Features

- **34 built-in opening animations** across 8 different engines (roulette, vertical, reveal, ring, pulse, cascade, shuffle, instant) — every one of them fully customizable, and you can clone/create your own by editing `animations.yml`.
- **Full in-game GUI editor** — create pouches, set display names, pick animations, manage rewards, set permissions, all without touching a single config file (`/pouchs edit`).
- **Custom item support** — works out of the box with:
  - ItemsAdder
  - Oraxen
  - Nexo
  - MMOItems
  - Any vanilla item, or any item saved straight from your hand/cursor (keeps all NBT data, custom model data, enchants, etc.)
- **Any reward type**:
  - Custom items (vanilla or from any supported plugin)
  - Vault money
  - PlayerPoints
  - Vanilla experience
  - Any custom economy (Gold, CoinsEngine, CustomEconomy, etc.) via a simple command template in `config.yml`
  - Console commands (crate keys, custom rewards, anything you can run from console)
- **Animated reward title** — Money, Points and Currency rewards show a smooth, gradient, count-up title on the player's screen instead of just a chat message.
- **Virtual pouch storage** — players can store pouches virtually (`Shift + Right-click`) and open them later from `/pouchs`, one at a time with the full animation or all at once instantly.
- **Weighted loot tables** — every reward has its own weight, so you fully control the odds of every pouch.
- **MiniMessage gradients everywhere** — display names, lore, titles, broadcasts. Legacy `&` color codes also work.
- **PlaceholderAPI expansion** included.
- **Permission per pouch** — every pouch can require its own custom permission node.
- **Lightweight & async-friendly** — no main-thread blocking, animations run fully on the Bukkit scheduler.

---

## 📦 Installation

1. Drop `SynifyPouchs-x.x.x.jar` into your `plugins/` folder.
2. (Optional but recommended) Install [Vault](https://www.spigotmc.org/resources/vault.34315/) + an economy plugin, and/or [PlayerPoints](https://www.spigotmc.org/resources/playerpoints.80745/), and/or [PlaceholderAPI](https://www.spigotmc.org/resources/placeholderapi.6245/).
3. Start your server once to generate the default config files.
4. Run `/pouchs edit` to open the in-game pouch editor, or edit `pouches.yml` directly.
5. Give yourself a pouch with `/pouchs give <player> <pouch>` and test it out.

**Requirements:** Paper (or a Paper fork) **1.21+**, Java **21+**.

---

## 🕹️ Commands

| Command | Description |
|---|---|
| `/pouchs` | Opens your virtual pouch storage |
| `/pouchs give <player> <pouch> [amount] [virtual]` | Give a pouch to a player |
| `/pouchs giveall <pouch> [amount] [virtual]` | Give a pouch to every online player |
| `/pouchs create <id>` | Create a new pouch and open the editor |
| `/pouchs delete <id>` | Delete a pouch |
| `/pouchs edit [id]` | Open the pouch editor (lists all pouches if no id given) |
| `/pouchs list` | List all pouch ids |
| `/pouchs saveitem <name>` | Save the item in your hand so it can be used as `saved:<name>` |
| `/pouchs test <animation> [pouch]` | Preview an animation without giving the reward |
| `/pouchs reload` | Reload config, animations and pouches from disk |

Aliases: `/pouches`, `/pounchs`, `/sp`, `/synifypouchs`

---

## 🔐 Permissions

| Permission | Default | Description |
|---|---|---|
| `synifypouchs.use` | `true` | Base permission for the plugin |
| `synifypouchs.open` | `true` | Allows opening pouches (right-click) |
| `synifypouchs.virtual` | `true` | Allows storing/opening virtual pouches |
| `synifypouchs.admin` | `op` | Access to all admin commands (`give`, `create`, `delete`, `edit`, `reload`, etc.) |
| `synifypouchs.*` | `op` | Grants every permission above |

On top of these, **each pouch can have its own permission node**, set from the editor (`Permission` button) or directly in `pouches.yml` under `permission:`. Leave it empty for no restriction.

---

## 🎞️ Animation List

All animations are defined in `animations.yml` and can be freely edited, disabled, or duplicated under a new id. Each one supports:

- `engine` — the underlying animation type (`ROULETTE`, `VERTICAL`, `REVEAL`, `RING`, `PULSE`, `CASCADE`, `SHUFFLE`, `INSTANT`)
- `title` — MiniMessage gradient title shown on the pouch inventory
- `steps` — number of animation frames
- `min-delay` / `max-delay` — tick delay between frames (the animation eases in automatically)
- `reverse` — reverses direction where applicable
- `order` — reveal pattern for `REVEAL` engines (`RANDOM`, `SPIRAL`, `ROWS`, `ROWS_REVERSE`, `COLUMNS`, `CONVERGE`, `CORNERS`, `DIAGONAL`, `EXPAND`)
- `tick-sound` / `win-sound` — sounds played per frame and on reveal
- `panes` — list of stained glass panes used as filler/background items

| Animation id | Engine |
|---|---|
| `roulette_classic` | Roulette |
| `roulette_fast` | Roulette |
| `roulette_slow` | Roulette |
| `roulette_reverse` | Roulette |
| `roulette_gold` | Roulette |
| `roulette_ice` | Roulette |
| `roulette_fire` | Roulette |
| `vertical_drop` | Vertical |
| `vertical_rise` | Vertical |
| `vertical_fast` | Vertical |
| `reveal_random` | Reveal |
| `reveal_spiral` | Reveal |
| `reveal_rows` | Reveal |
| `reveal_rows_reverse` | Reveal |
| `reveal_columns` | Reveal |
| `reveal_converge` | Reveal |
| `reveal_corners` | Reveal |
| `reveal_diagonal` | Reveal |
| `reveal_expand` | Reveal |
| `ring_classic` | Ring |
| `ring_fast` | Ring |
| `ring_reverse` | Ring |
| `ring_neon` | Ring |
| `pulse_calm` | Pulse |
| `pulse_rapid` | Pulse |
| `pulse_fire` | Pulse |
| `pulse_ocean` | Pulse |
| `cascade_down` | Cascade |
| `cascade_up` | Cascade |
| `shuffle_slots` | Shuffle |
| `shuffle_fast` | Shuffle |
| `rainbow_burst` | Pulse |
| `rainbow_slow` | Pulse |
| `instant_open` | Instant (no animation, immediate reveal) |

> Want a 35th animation? Just copy one of the blocks in `animations.yml`, give it a new id and tweak `engine`, `order`, `steps`, `panes` and the delays — no code changes needed.

Preview any animation in-game without affecting a real pouch:
```
/pouchs test ring_neon
```

---

## ⚙️ Configuration

### `config.yml`
```yaml
animation:
  hold-ticks: 30   # how long the final reward stays on screen before closing

currencies:
  gold: "eco give {player} {amount}"
  coins: "coins give {player} {amount}"
  gems: "gems give {player} {amount}"

messages:
  prefix: "<gradient:#a18cd1:#fbc2eb><bold>SynifyPouchs</bold></gradient> <dark_gray>»</dark_gray> "
  # ... every plugin message is editable here, full MiniMessage support
```

Add as many custom currencies as you want under `currencies:` — each entry is a console command template using `{player}` and `{amount}` placeholders. This lets SynifyPouchs pay out **any** economy plugin (Gold, CoinsEngine, CustomEconomy, token plugins, etc.) without needing a dedicated API hook.

### `pouches.yml`
Each pouch supports:
```yaml
pouches:
  example:
    display-name: "<gradient:#4facfe:#00f2fe><bold>Example Pouch</bold></gradient>"
    item: CHEST                # vanilla material, or saved:<id>, itemsadder:<id>, oraxen:<id>, nexo:<id>, mmoitems:<type>:<id>
    glow: true
    animation: ring_classic
    rolls: 2                   # rewards rolled per opening
    permission: ""              # optional, empty = no restriction
    lore:
      - "<gray>Right-click to open"
    rewards:
      diamonds:
        type: ITEM              # ITEM, MONEY, POINTS, EXP, CURRENCY, COMMAND
        value: DIAMOND
        weight: 15               # higher weight = more common
        min: 1
        max: 3
      jackpot:
        type: MONEY
        weight: 5
        min: 10000
        max: 50000
        broadcast: true
        message: "<gradient:#f6d365:#fda085>JACKPOT! You won big!"
```

Everything above is also editable live, in-game, through `/pouchs edit` — the YAML files are simply the storage format.

### `animations.yml`
Generated automatically on first start with all 34 default animations (see list above), fully editable.

---

## 🧩 Soft Dependencies

| Plugin | Purpose |
|---|---|
| Vault | Money rewards |
| PlayerPoints | Points rewards |
| PlaceholderAPI | Placeholders |
| ItemsAdder | Custom items |
| Oraxen | Custom items |
| Nexo | Custom items |
| MMOItems | Custom items |
| Any economy plugin | Custom currency rewards via console command |

None of these are required — SynifyPouchs works out of the box with vanilla items, Vault, vanilla exp and console-command rewards.

---

## 🏷️ Placeholders (PlaceholderAPI)

| Placeholder | Description |
|---|---|
| `%synifypouchs_pouches_total%` | Total number of configured pouches |
| `%synifypouchs_virtual_total%` | Player's total virtual pouch count (all pouches combined) |
| `%synifypouchs_virtual_<id>%` | Player's virtual stock of a specific pouch |
| `%synifypouchs_opened_total%` | Total pouches opened by the player |
| `%synifypouchs_opened_<id>%` | Pouches opened by the player for a specific pouch id |

---

## 🛠️ Building from source

```
mvn clean package
```

The final shaded + obfuscated jar is produced at `target/SynifyPouchs-<version>.jar`.

---

## 📄 License

MIT — do whatever you want with it, just don't claim you wrote it from scratch. Contributions and pull requests are welcome.

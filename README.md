# HideArmor+

Hide your armor **without taking it off**. You keep the protection, enchantments and durability — only the look is gone.
Works for **Java** players and for **Bedrock** players on a Geyser server.

> **Credits**
> - **Idea and original plugin:** [HideArmor](https://modrinth.com/user/andresgm303) by **[andresgm303](https://modrinth.com/user/andresgm303)**
> - **Full rebuild, Bedrock / Geyser support and mappings:** **GalaxyModz**
>
> HideArmor+ is written from scratch; no code from the original was copied.

---

## Contents

| Path | What it is |
|---|---|
| `src/main/java/…/HideArmorPlus.java` | Plugin start-up, the `/hidearmor` command, and the loop that keeps worn armor in sync |
| `src/main/java/…/ArmorHider.java` | Hides and restores one armor item (Java look + Bedrock tag) |
| `src/main/java/…/PlayerState.java` | Remembers which slots each player has hidden |
| `src/main/resources/plugin.yml` | Command, aliases and permissions |
| `src/main/resources/config.yml` | Settings and all messages |
| `geyser/hidearmorplus_vanilla.json` | Geyser mapping: hidden versions of all vanilla armor (leather → netherite, turtle shell, elytra) |
| `geyser/HideArmorPlus_Bedrock.mcpack` | Small Bedrock pack with the inventory icons for those hidden vanilla items |
| `geyser/bedrock-pack/` | Source of that pack |
| `geyser/tools/make_hidden_mappings.py` | Makes hidden versions of **your own** custom armor from your existing Geyser mappings |
| `.github/workflows/build.yml` | GitHub Actions: builds the jar on every push (download it under *Actions → Artifacts*) |

---

## Requirements

- Paper **1.21.4** (or a fork of Paper), Java **21**
- Optional, for Bedrock players: **Geyser** (custom item mappings v2) + **Floodgate**

## Installing

1. Put `HideArmorPlus-1.0.0.jar` in `plugins/` and restart.
2. Bedrock (only if you use Geyser):
   - `geyser/hidearmorplus_vanilla.json` → `plugins/Geyser-Spigot/custom_mappings/`
   - `geyser/HideArmorPlus_Bedrock.mcpack` → `plugins/Geyser-Spigot/packs/`
   - Custom armor of your own? See [Your own custom armor on Bedrock](#your-own-custom-armor-on-bedrock).
   - Restart the server (Geyser only reads mappings at start-up).

## Commands

| Command | What it does | Permission* |
|---|---|---|
| `/hidearmor` (or `/ha`) | Hide all armor; run again to show it all | `hidearmor.use` |
| `/hidearmor hide <head\|chest\|legs\|feet\|all>` | Hide one slot (or all) | `hidearmor.slot` (`all`: `hidearmor.use`) |
| `/hidearmor unhide <head\|chest\|legs\|feet\|all>` | Show one slot (or all) again | `hidearmor.slot` (`all`: `hidearmor.use`) |
| `/hidearmor reload` | Reload `config.yml` | `hidearmor.reload` |

\* Permissions are only checked when `require-permissions: true`. `hidearmor.*` gives everything.
Also accepted as slot names: `helmet`, `hat`, `chestplate`, `elytra`, `leggings`, `pants`, `boots`.

## Config

```yaml
require-permissions: false        # true = players need the permissions above
check-interval-ticks: 10          # how often worn armor is checked (20 ticks = 1 second)
hidden-model: minecraft:hidearmor_none   # Java: armor model used while hidden (must not exist)
bedrock-tag: hidearmor            # Bedrock: tag on hidden items, must match "value" in the mappings
messages: …                       # every message, with & colour codes
```

---

## How it works

### What the player chooses
`/hidearmor` stores the chosen slots **on the player** (persistent data), so it survives relogs and restarts.
Every `check-interval-ticks` the plugin looks at the 4 worn armor slots of each online player and makes them match:
a slot that should be hidden gets its item hidden, every other slot gets its item restored.
Because of that loop it also works when you put on new armor, after dying, or when you get armor that someone else had hidden.

### Java
Since 1.21.2 the look of armor comes from the item's `equippable` component (its `asset_id` / model).
HideArmor+ points that model to `minecraft:hidearmor_none`, a model that doesn't exist, so Java draws nothing on the body.
Hats and 3D helmets that are drawn as an item on your head should disappear too: once an item has an armor model, Java no longer draws it as a head item. Test this with your own hats.

### Bedrock (Geyser)
Geyser ignores the `equippable` model, so the Java trick alone does nothing on Bedrock. HideArmor+ therefore also puts
the string `hidearmor` first in the item's `custom_model_data` strings. The Geyser mapping has a second, **"hidden" version**
of every armor item with this predicate:

```json
"predicate": {"type": "match", "property": "custom_model_data", "value": "hidearmor", "index": 0},
"priority": 100
```

That hidden version has the same name and inventory icon, but **no attachable (3D model)**, so Bedrock draws nothing when it is worn.
Without the tag, Geyser uses your normal mapping and the armor looks as usual.

### Restoring
Before hiding, the original state is saved on the item itself: its own armor model (or that it had none) and whether it had
custom model data. Restoring puts exactly that back, so the item is the same as before.

---

## Your own custom armor on Bedrock

If your server has custom armor in Geyser mappings (format_version 2), make hidden versions of it with the tool:

```bash
python3 geyser/tools/make_hidden_mappings.py my_hidden.json path/to/your_mapping.json [more.json …] [--models wearables.txt]
```

- Every definition on an armor item (`…_helmet`, `…_chestplate`, `…_leggings`, `…_boots`, `elytra`, `turtle_helmet`) gets a hidden twin automatically.
- Hats or other wearables on non-armor items (for example on `paper`): list their item model ids, one per line, in a text file and pass it with `--models`.
- Put the output file next to your other mappings in `custom_mappings/`. The twins reuse your existing icons, so no extra pack is needed.

## Known limits

- An armor stand wearing an item that you had hidden shows it hidden. Wear it once and take it off to restore it.
- Leather armor colour is not shown on the hidden icon on Bedrock (only on the icon; on the body it is hidden anyway).

## Building

```bash
gradle jar        # -> build/libs/HideArmorPlus-1.0.0.jar
```
Or push to GitHub: the workflow builds the jar and attaches it, together with the Bedrock files, as an artifact.

## License

MIT — see [LICENSE](LICENSE). Keep the credits to andresgm303 for the original HideArmor.

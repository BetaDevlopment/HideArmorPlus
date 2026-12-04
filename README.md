<p align="center">
  <img src="images/icon.png" alt="HideArmor+" width="160">
</p>

<h1 align="center">HideArmor+</h1>

<p align="center">
  <b>Paper 1.21.4 → 26.x &nbsp;•&nbsp; Java &amp; Bedrock via Geyser &nbsp;•&nbsp; Rebuild by GalaxyModz</b>
</p>

<p align="center">
  <a href="../../releases/latest"><img src="https://img.shields.io/badge/Download-Latest%20release-2ea44f?style=for-the-badge&logo=github" alt="Download"></a>
  <a href="https://modrinth.com/plugin/hide_armor"><img src="https://img.shields.io/badge/Original%20plugin-Modrinth-1bd96a?style=for-the-badge&logo=modrinth&logoColor=white" alt="Original HideArmor on Modrinth"></a>
  <a href="https://github.com/RADD95/HideArmor"><img src="https://img.shields.io/badge/Original%20source-GitHub-181717?style=for-the-badge&logo=github" alt="Original HideArmor on GitHub"></a>
  <img src="https://img.shields.io/badge/Bedrock-Geyser-blue?style=for-the-badge" alt="Bedrock via Geyser">
  <img src="https://img.shields.io/badge/Paper-1.21.4%20%E2%86%92%2026.x-orange?style=for-the-badge" alt="Paper 1.21.4 to 26.x">
</p>

---

## 🛡️ What is it?

<img src="images/icon.png" alt="HideArmor+ icon" width="96" align="right">

**HideArmor+** lets players **hide their armor without taking it off**. You keep the protection, enchantments and durability. Only the look is gone, so your own skin shows.

It's a full rebuild of **[HideArmor](https://modrinth.com/plugin/hide_armor)** by **[andresgm303](https://modrinth.com/user/andresgm303)** ([RADD95](https://github.com/RADD95) on GitHub), who came up with the idea and the original plugin. This version by **GalaxyModz** adds:

- 🌉 **Bedrock players on Geyser servers**: hidden armor is hidden for them too
- 🎩 **Custom armor and hats** (resource pack items, ItemsAdder, 3D helmets) on Java and Bedrock
- 🧰 A **tool** that makes the Bedrock mappings for any server's custom armor

## 📸 Showcase

<p align="center">
  <img src="images/showcase_visible.png" alt="Armor visible" width="49%">
  <img src="images/showcase_hidden.png" alt="Armor hidden" width="49%">
</p>
<p align="center"><sub>Left: armor visible &nbsp;•&nbsp; Right: the same armor, hidden with <code>/hidearmor</code></sub></p>

<table>
<tr>
<td align="center"><img src="images/inventory_visible.png" width="400"><br><b>Armor on</b><br><sub>normal</sub></td>
<td align="center"><img src="images/inventory_hidden.png" width="400"><br><b>Armor on, but hidden</b><br><sub>still in your slots, still protecting you</sub></td>
</tr>
<tr>
<td align="center"><img src="images/showcase_inventory.png" width="300"><br><b>Custom armor</b><br><sub>all 4 slots worn, player shows their own skin</sub></td>
<td align="center"><img src="images/chat.png" width="400"><br><b>Messages</b><br><sub>every message can be changed in <code>config.yml</code></sub></td>
</tr>
</table>

## ✨ What does it do?

| | |
|---|---|
| 🙈 **Hide all armor** | `/hidearmor` hides everything; run it again to show it all |
| 🎯 **Per slot** | Hide only your helmet, chestplate, leggings or boots |
| 🛡️ **Keeps protection** | Armor stays in your slots: armor points, enchantments and durability all still work |
| 💾 **Remembered** | Your choice is saved on you and survives relogs and restarts |
| 🔁 **New armor too** | Put on other armor and it's hidden right away. After dying or trading it fixes itself |
| 🎩 **Hats & 3D helmets** | Custom helmets that are drawn as an item on your head are hidden too |
| 🪽 **Elytra** | Hide the wings while still gliding |
| 🌉 **Bedrock** | Through Geyser, Bedrock players see hidden armor as hidden |

## ⌨️ Commands & permissions

| Command | What it does | Permission\* |
|---|---|---|
| `/hidearmor` or `/ha` | Hide all armor / show it again | `hidearmor.use` |
| `/hidearmor hide <head\|chest\|legs\|feet\|all>` | Hide one slot (or all) | `hidearmor.slot` |
| `/hidearmor unhide <head\|chest\|legs\|feet\|all>` | Show one slot (or all) again | `hidearmor.slot` |
| `/hidearmor reload` | Reload `config.yml` | `hidearmor.reload` |

\* Permissions are only checked when `require-permissions: true` (default `false`, so everyone can use it). `hidearmor.*` gives everything.
Slot names also accepted: `helmet`, `hat`, `chestplate`, `elytra`, `leggings`, `pants`, `boots`.

## ⚙️ How does it work?

**In game**
1. Wear your armor as usual.
2. Type `/hidearmor`. Your armor disappears from your body, but stays in your slots.
3. Type `/hidearmor` again (or `/hidearmor unhide all`) and it's back.

**Under the hood**
- **Java:** since 1.21.2 the look of armor comes from the item's `equippable` component. HideArmor+ points it to a model that doesn't exist (`minecraft:hidearmor_none`), so Java draws nothing.
- **Bedrock:** Geyser ignores that component, so HideArmor+ also puts the tag `hidearmor` first in the item's `custom_model_data` strings. The Geyser mappings contain a **hidden twin** of every armor item that is only used when that tag is there:
  ```json
  "predicate": {"type": "match", "property": "custom_model_data", "value": "hidearmor", "index": 0},
  "priority": 100
  ```
  The twin has the same name and inventory icon, but **no 3D model**, so Bedrock draws nothing on the body.
- **Restoring:** before hiding, the item's original state is saved on the item itself. Showing it again puts exactly that back.
- **Staying in sync:** a light loop (every 10 ticks) checks each player's 4 armor slots and hides or restores them to match their choice.

## 📋 Requirements

| | |
|---|---|
| **Server** | Paper **1.21.4 or newer** (or a Paper fork) |
| **Tested on** | **1.21.4** and **26.1.2**. Versions in between and **26.3** should work too |
| **Not supported** | **1.21.3 and older**: the armor look (`equippable`) and custom model data strings that this plugin uses don't exist there yet |
| **Java** | 21 or newer |
| **Bedrock (optional)** | Geyser with custom item mappings v2 + Floodgate |

## 📥 Download

Get the files from the **[latest release](../../releases/latest)**:

| File | What it is | Where it goes |
|---|---|---|
| `HideArmorPlus-1.0.0.jar` | The plugin | `plugins/` |
| `hidearmorplus_vanilla.json` | Geyser mappings for vanilla armor (leather → netherite, turtle shell, elytra) | Geyser's `custom_mappings` folder |
| `HideArmorPlus_Bedrock.mcpack` | Bedrock pack with the icons for those hidden vanilla items | Geyser's `packs` folder |

## 🌉 Server setup

1. Put `HideArmorPlus-1.0.0.jar` in `plugins/`. Remove the original HideArmor if you have it (same `/hidearmor` command).
2. **Bedrock only (Geyser):**
   - `hidearmorplus_vanilla.json` → `plugins/Geyser-Spigot/custom_mappings/`
   - `HideArmorPlus_Bedrock.mcpack` → `plugins/Geyser-Spigot/packs/`
   - In Geyser's `config.yml`: `enable-custom-content: true` (on newer Geyser versions under `gameplay:`)
3. **Fully restart** the server. Geyser only reads mappings at start-up.

### 🧰 Your own custom armor on Bedrock

Custom armor in Geyser mappings (format_version 2) needs its own hidden twins. Make them with the tool:

```bash
python3 geyser/tools/make_hidden_mappings.py my_hidden.json path/to/your_mapping.json [more.json …] [--models wearables.txt]
```

- Every definition on an armor item (`…_helmet`, `…_chestplate`, `…_leggings`, `…_boots`, `elytra`, `turtle_helmet`) gets a twin automatically.
- **Hats and other wearables on non-armor items** (for example on `paper`): put their item model ids in a text file, one per line, and pass it with `--models`.
- Put `my_hidden.json` in `custom_mappings/`. The twins reuse your existing icons, so you don't need an extra pack.
- Added new armor later? Run the tool again.

## 🔧 Config

```yaml
require-permissions: false              # true = players need the permissions above
check-interval-ticks: 10                # how often worn armor is checked (20 ticks = 1 second)
hidden-model: minecraft:hidearmor_none  # Java: armor model used while hidden (must not exist)
bedrock-tag: hidearmor                  # Bedrock: tag on hidden items, must match "value" in the mappings
messages: …                             # every message, with & colour codes
```

## 🔍 Java vs. Bedrock (Geyser)

| | Java | Bedrock via Geyser |
|---|---|---|
| Hide all / per slot | ✅ | ✅ |
| Protection & enchantments keep working | ✅ | ✅ |
| Custom armor & hats | ✅ | ✅ with the generated mappings |
| Inventory icon stays the same | ✅ | ✅ (leather shows without its dye colour) |
| Elytra wings hidden | ✅ | ✅ |

## ❓ Troubleshooting

| Problem | Fix |
|---|---|
| Bedrock players still see the armor | Check `enable-custom-content: true`, check the `.json` files are in `custom_mappings`, and fully restart |
| Bedrock: only custom armor still shows | Make hidden twins for your own mappings with the tool (see above) |
| Bedrock: hidden vanilla armor has a missing icon | The `.mcpack` is missing from `packs`, or the player declined the resource pack |
| An armor stand shows armor hidden | It got an item that someone had hidden. Wear it once and take it off to restore it |
| Two plugins answer `/hidearmor` | Remove the original HideArmor |

## 📁 What's in this repo

| Path | What it is |
|---|---|
| `src/main/java/…/HideArmorPlus.java` | Start-up, the `/hidearmor` command and the sync loop |
| `src/main/java/…/ArmorHider.java` | Hides and restores one armor item (Java look + Bedrock tag) |
| `src/main/java/…/PlayerState.java` | Remembers which slots each player has hidden |
| `src/main/resources/plugin.yml` · `config.yml` | Command, permissions, settings and messages |
| `geyser/hidearmorplus_vanilla.json` | Geyser mappings: hidden vanilla armor |
| `geyser/HideArmorPlus_Bedrock.mcpack` · `geyser/bedrock-pack/` | Bedrock icon pack (built file + source) |
| `geyser/tools/make_hidden_mappings.py` | Makes hidden twins for your own custom armor |
| `images/` | Pictures for this page |
| `.github/workflows/build.yml` | Builds the jar on every push (*Actions → Artifacts*) |

**Building:** `gradle jar` → `build/libs/HideArmorPlus-1.0.0.jar`. Requires Java 21. Built against the 1.21.4 API, so one jar runs on 1.21.4 and newer.

## 🙏 Credits

- **Original idea & plugin (HideArmor):** [andresgm303](https://modrinth.com/user/andresgm303) / [RADD95](https://github.com/RADD95)
  - [HideArmor on Modrinth](https://modrinth.com/plugin/hide_armor) · [HideArmor on GitHub](https://github.com/RADD95/HideArmor)
- **Full rebuild, Bedrock / Geyser support, mappings & tool:** **GalaxyModz**
  - 📧 support@galaxymodz.com
  - 💬 Discord: GalaxyModz
  - 🐙 GitHub: [BetaDevlopment](https://github.com/BetaDevlopment)

Please support the original creator on [Modrinth](https://modrinth.com/plugin/hide_armor)!

## 📄 License

HideArmor+ is written from scratch; no code from the original HideArmor was copied. MIT, see [LICENSE](LICENSE).
Please keep the credits to andresgm303 (RADD95) for the original idea.

*Not affiliated with Mojang, Microsoft, GeyserMC, or the original creator.*

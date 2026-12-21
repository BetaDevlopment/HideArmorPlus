## 🛡️ HideArmor+ 1.0.0 first release

Hide your armor **without taking it off** on **Java** and on **Bedrock** (Geyser).
Full rebuild of [HideArmor](https://modrinth.com/plugin/hide_armor) by **andresgm303** ([RADD95](https://github.com/RADD95/HideArmor)), with Bedrock support by **GalaxyModz**.

### ✨ Features
- `/hidearmor` (or `/ha`) to hide or show all armor
- `/hidearmor hide|unhide <head|chest|legs|feet|all>` per slot
- Armor stays in your slots: protection, enchantments and durability keep working
- Your choice is saved and survives relogs and restarts
- New armor you put on is hidden right away
- Works with custom armor, hats and 3D helmets
- Bedrock players see hidden armor as hidden (Geyser custom item mappings)

### 📥 Files
| File | Where it goes |
|---|---|
| `HideArmorPlus-1.0.0.jar` | `plugins/` |
| `hidearmorplus_vanilla.json` | `plugins/Geyser-Spigot/custom_mappings/` |
| `HideArmorPlus_Bedrock.mcpack` | `plugins/Geyser-Spigot/packs/` |

Fully restart the server after installing (Geyser only reads mappings at startup).
Custom armor on Bedrock? Use `geyser/tools/make_hidden_mappings.py` (see the README).

**Requires:** Paper 1.21.4 → 26.x, Java 21 · Optional: Geyser + Floodgate

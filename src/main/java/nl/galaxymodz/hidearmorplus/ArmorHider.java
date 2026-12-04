package nl.galaxymodz.hidearmorplus;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;
import org.bukkit.inventory.meta.components.EquippableComponent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

/**
 * Hides one armor item without removing it.
 *  Java:    the "equippable" component gets a model that does not exist -> nothing is drawn on the body.
 *  Bedrock: a custom_model_data string (default "hidearmor") is put first; the Geyser mapping in this repo
 *           sends that item to Bedrock as an invisible twin with the same inventory icon.
 * The original state is kept on the item itself (PDC), so restoring gives back exactly what was there.
 */
final class ArmorHider {

    private static final String NO_EQUIPPABLE = "-";   // the item had no equippable component of its own
    private final NamespacedKey key;
    private final String tag;
    private final NamespacedKey hiddenModel;

    ArmorHider(NamespacedKey key, String tag, String hiddenModel) {
        this.key = key; this.tag = tag;
        NamespacedKey k = NamespacedKey.fromString(hiddenModel);
        this.hiddenModel = k != null ? k : NamespacedKey.minecraft("hidearmor_none");
    }

    static boolean empty(ItemStack i) { return i == null || i.getType().isAir(); }

    boolean isHidden(ItemStack item) {
        if (empty(item) || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(key, PersistentDataType.STRING);
    }

    /** @return the changed item, or null when nothing had to change */
    ItemStack hide(ItemStack item, EquipmentSlot slot) {
        if (empty(item) || isHidden(item)) return null;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return null;

        boolean hadEquippable = meta.hasEquippable();
        EquippableComponent eq = meta.getEquippable();
        String original = hadEquippable ? (eq.getModel() == null ? "" : eq.getModel().toString()) : NO_EQUIPPABLE;
        if (!hadEquippable) eq.setSlot(slot);
        eq.setModel(hiddenModel);
        meta.setEquippable(eq);

        boolean hadCmd = meta.hasCustomModelData();
        CustomModelDataComponent cmd = meta.getCustomModelDataComponent();
        List<String> strings = new ArrayList<>(cmd.getStrings());
        strings.add(0, tag);
        cmd.setStrings(strings);
        meta.setCustomModelDataComponent(cmd);

        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        pdc.set(key, PersistentDataType.STRING, (hadCmd ? "1" : "0") + "|" + original);
        item.setItemMeta(meta);
        return item;
    }

    /** @return the changed item, or null when nothing had to change */
    ItemStack restore(ItemStack item) {
        if (!isHidden(item)) return null;
        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        String stored = pdc.get(key, PersistentDataType.STRING);
        boolean hadCmd = stored.startsWith("1|");
        String original = stored.length() > 2 ? stored.substring(2) : "";

        if (original.equals(NO_EQUIPPABLE)) meta.setEquippable(null);
        else {
            EquippableComponent eq = meta.getEquippable();
            eq.setModel(original.isEmpty() ? null : NamespacedKey.fromString(original));
            meta.setEquippable(eq);
        }

        if (!hadCmd) meta.setCustomModelData(null);
        else {
            CustomModelDataComponent cmd = meta.getCustomModelDataComponent();
            List<String> strings = new ArrayList<>(cmd.getStrings());
            if (!strings.isEmpty() && strings.get(0).equals(tag)) strings.remove(0);
            cmd.setStrings(strings);
            meta.setCustomModelDataComponent(cmd);
        }
        pdc.remove(key);
        item.setItemMeta(meta);
        return item;
    }
}

package nl.galaxymodz.hidearmorplus;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.persistence.PersistentDataType;

import java.util.EnumSet;
import java.util.Set;

/** Which slots a player wants hidden. Stored on the player (survives relogs and restarts). */
final class PlayerState {
    private final NamespacedKey key;
    PlayerState(NamespacedKey key) { this.key = key; }

    Set<EquipmentSlot> get(Player p) {
        Set<EquipmentSlot> out = EnumSet.noneOf(EquipmentSlot.class);
        String raw = p.getPersistentDataContainer().get(key, PersistentDataType.STRING);
        if (raw == null || raw.isEmpty()) return out;
        for (String s : raw.split(",")) if (HideArmorPlus.SLOTS.contains(s)) out.add(HideArmorPlus.toSlot(s));
        return out;
    }

    void set(Player p, Set<EquipmentSlot> slots) {
        StringBuilder sb = new StringBuilder();
        for (EquipmentSlot s : slots) {
            String n = switch (s) { case HEAD -> "head"; case CHEST -> "chest"; case LEGS -> "legs"; case FEET -> "feet"; default -> null; };
            if (n != null) sb.append(sb.length() > 0 ? "," : "").append(n);
        }
        if (sb.length() == 0) p.getPersistentDataContainer().remove(key);
        else p.getPersistentDataContainer().set(key, PersistentDataType.STRING, sb.toString());
    }
}

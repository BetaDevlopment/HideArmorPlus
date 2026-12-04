package nl.galaxymodz.hidearmorplus;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * HideArmor+ : hide your armor (looks only) without taking it off. Java and Bedrock (Geyser).
 * Original idea and plugin: HideArmor by andresgm303 / RADD95 (https://modrinth.com/plugin/hide_armor, https://github.com/RADD95/HideArmor).
 * Full rebuild + Bedrock/Geyser support: GalaxyModz.
 */
public final class HideArmorPlus extends JavaPlugin implements Listener, CommandExecutor, TabCompleter {

    static final List<String> SLOTS = List.of("head", "chest", "legs", "feet");
    private ArmorHider hider;
    private PlayerState state;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        hider = new ArmorHider(new NamespacedKey(this, "original"), getConfig().getString("bedrock-tag", "hidearmor"),
                getConfig().getString("hidden-model", "minecraft:hidearmor_none"));
        state = new PlayerState(new NamespacedKey(this, "hidden_slots"));
        getServer().getPluginManager().registerEvents(this, this);
        PluginCommand cmd = getCommand("hidearmor");
        if (cmd != null) { cmd.setExecutor(this); cmd.setTabCompleter(this); }
        long every = Math.max(1, getConfig().getInt("check-interval-ticks", 10));
        // one cheap loop: keeps each player's worn armor in line with what they chose (also after equipping/dying/trading)
        Bukkit.getScheduler().runTaskTimer(this, () -> { for (Player p : Bukkit.getOnlinePlayers()) sync(p); }, every, every);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) { sync(e.getPlayer()); }

    void sync(Player p) {
        Set<EquipmentSlot> hidden = state.get(p);
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            var item = p.getInventory().getItem(slot);
            var changed = hidden.contains(slot) ? hider.hide(item, slot) : hider.restore(item);
            if (changed != null) p.getInventory().setItem(slot, changed);
        }
    }

    // ---------------- commands ----------------
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length >= 1 && args[0].equalsIgnoreCase("reload")) {
            if (!perm(sender, "hidearmor.reload")) return true;
            reloadConfig(); sender.sendMessage(msg("reload-success")); return true;
        }
        if (!(sender instanceof Player p)) { sender.sendMessage(msg("player-only")); return true; }

        if (args.length == 0) {                                  // toggle everything
            if (!perm(p, "hidearmor.use")) return true;
            boolean hideAll = state.get(p).size() < 4;
            state.set(p, hideAll ? EnumSet.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET) : EnumSet.noneOf(EquipmentSlot.class));
            sync(p); p.sendMessage(msg(hideAll ? "armor-hidden" : "armor-visible")); return true;
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("hide") || args[0].equalsIgnoreCase("unhide"))) {
            boolean hide = args[0].equalsIgnoreCase("hide");
            String target = normalize(args[1]);
            if (target == null) { p.sendMessage(msg("unknown-slot").replace("%slot%", args[1])); return true; }
            if (!perm(p, target.equals("all") ? "hidearmor.use" : "hidearmor.slot")) return true;
            Set<EquipmentSlot> set = state.get(p);
            for (String s : target.equals("all") ? SLOTS : List.of(target)) { if (hide) set.add(toSlot(s)); else set.remove(toSlot(s)); }
            state.set(p, set); sync(p);
            p.sendMessage(msg((hide ? "slot-hidden." : "slot-visible.") + target)); return true;
        }
        p.sendMessage(msg("usage")); return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender s, Command c, String l, String[] a) {
        List<String> opts = a.length == 1 ? List.of("hide", "unhide", "reload") : a.length == 2 ? List.of("head", "chest", "legs", "feet", "all") : List.of();
        List<String> out = new ArrayList<>();
        for (String o : opts) if (o.startsWith(a[a.length - 1].toLowerCase(Locale.ROOT))) out.add(o);
        return out;
    }

    private boolean perm(CommandSender s, String node) {
        if (!getConfig().getBoolean("require-permissions", false) || s.hasPermission(node)) return true;
        s.sendMessage(msg("no-permission")); return false;
    }
    private String msg(String path) { return ChatColor.translateAlternateColorCodes('&', getConfig().getString("messages." + path, path)); }
    static String normalize(String in) {
        return switch (in.toLowerCase(Locale.ROOT)) {
            case "head", "helmet", "hat" -> "head"; case "chest", "chestplate", "elytra" -> "chest";
            case "legs", "leggings", "pants" -> "legs"; case "feet", "boots" -> "feet"; case "all" -> "all"; default -> null; };
    }
    static EquipmentSlot toSlot(String s) {
        return switch (s) { case "head" -> EquipmentSlot.HEAD; case "chest" -> EquipmentSlot.CHEST; case "legs" -> EquipmentSlot.LEGS; default -> EquipmentSlot.FEET; };
    }
}

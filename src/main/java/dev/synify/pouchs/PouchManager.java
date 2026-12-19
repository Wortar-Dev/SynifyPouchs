package dev.synify.pouchs;

import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PouchManager {
    private final SynifyPouchs plugin;
    private final Map<String, Pouch> pouches = new LinkedHashMap<>();
    public final NamespacedKey key;

    public PouchManager(SynifyPouchs plugin) {
        this.plugin = plugin;
        this.key = new NamespacedKey(plugin, "pouch");
    }

    public void load() {
        pouches.clear();
        File f = new File(plugin.getDataFolder(), "pouches.yml");
        if (!f.exists()) plugin.saveResource("pouches.yml", false);
        YamlConfiguration y = YamlConfiguration.loadConfiguration(f);
        ConfigurationSection s = y.getConfigurationSection("pouches");
        if (s == null) return;
        for (String id : s.getKeys(false)) {
            ConfigurationSection ps = s.getConfigurationSection(id);
            if (ps != null) pouches.put(id.toLowerCase(), Pouch.load(id.toLowerCase(), ps));
        }
    }

    public void save() {
        YamlConfiguration y = new YamlConfiguration();
        for (Pouch p : pouches.values()) p.save(y.createSection("pouches." + p.id));
        try {
            y.save(new File(plugin.getDataFolder(), "pouches.yml"));
        } catch (IOException e) {
            plugin.getLogger().warning("Could not save pouches.yml: " + e.getMessage());
        }
    }

    public Pouch get(String id) {
        return id == null ? null : pouches.get(id.toLowerCase());
    }

    public List<Pouch> all() {
        return new ArrayList<>(pouches.values());
    }

    public List<String> ids() {
        return new ArrayList<>(pouches.keySet());
    }

    public Pouch create(String id) {
        Pouch p = new Pouch(id);
        pouches.put(id, p);
        save();
        return p;
    }

    public void delete(String id) {
        pouches.remove(id);
        save();
    }

    public String idOf(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.STRING);
    }

    public void giveItem(Player p, Pouch pouch, int amount) {
        int left = amount;
        while (left > 0) {
            int n = Math.min(64, left);
            left -= n;
            for (ItemStack rest : p.getInventory().addItem(pouch.buildItem(n)).values()) p.getWorld().dropItemNaturally(p.getLocation(), rest);
        }
    }

    public boolean ready(Player p, Pouch pouch) {
        if (!p.hasPermission("synifypouchs.open")) {
            plugin.send(p, "no-permission");
            return false;
        }
        if (!pouch.permission.isBlank() && !p.hasPermission(pouch.permission)) {
            plugin.send(p, "no-pouch-permission");
            return false;
        }
        if (plugin.sessions().containsKey(p.getUniqueId())) {
            plugin.send(p, "busy");
            return false;
        }
        if (pouch.totalWeight() <= 0) {
            plugin.send(p, "empty-pouch");
            return false;
        }
        return true;
    }

    public void openAnimated(Player p, Pouch pouch) {
        List<Reward.Result> res = pouch.roll();
        if (res.isEmpty()) return;
        Animations.Def def = plugin.animation(pouch.animation);
        plugin.data().addOpened(p.getUniqueId(), pouch.id, 1);
        new Session(plugin, p, pouch, def, res, false).start();
    }

    public void openBulk(Player p, Pouch pouch, int count) {
        for (int i = 0; i < count; i++) {
            for (Reward.Result r : pouch.roll()) r.reward().give(p, r, true);
        }
        plugin.data().addOpened(p.getUniqueId(), pouch.id, count);
        plugin.send(p, "opened-bulk", "amount", count);
    }
}

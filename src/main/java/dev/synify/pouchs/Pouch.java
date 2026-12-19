package dev.synify.pouchs;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public final class Pouch {
    public final String id;
    public String displayName;
    public String item = "CHEST";
    public boolean glow;
    public String animation = "roulette_classic";
    public int rolls = 1;
    public String permission = "";
    public List<String> lore = new ArrayList<>();
    public final Map<String, Reward> rewards = new LinkedHashMap<>();

    public Pouch(String id) {
        this.id = id;
        this.displayName = "<gradient:#a18cd1:#fbc2eb><bold>" + id + " Pouch</bold></gradient>";
        this.lore.add("<gray>Right-click to open");
        this.lore.add("<gray>Shift + Right-click to store");
    }

    public static Pouch load(String id, ConfigurationSection s) {
        Pouch p = new Pouch(id);
        p.displayName = s.getString("display-name", p.displayName);
        p.item = s.getString("item", "CHEST");
        p.glow = s.getBoolean("glow", false);
        p.animation = s.getString("animation", "roulette_classic");
        p.rolls = Math.max(1, s.getInt("rolls", 1));
        p.permission = s.getString("permission", "");
        p.lore = new ArrayList<>(s.getStringList("lore"));
        ConfigurationSection rs = s.getConfigurationSection("rewards");
        if (rs != null) for (String k : rs.getKeys(false)) {
            ConfigurationSection r = rs.getConfigurationSection(k);
            if (r != null) p.rewards.put(k, Reward.load(k, r));
        }
        return p;
    }

    public void save(ConfigurationSection s) {
        s.set("display-name", displayName);
        s.set("item", item);
        s.set("glow", glow);
        s.set("animation", animation);
        s.set("rolls", rolls);
        s.set("permission", permission);
        s.set("lore", lore);
        for (Reward r : rewards.values()) r.save(s.createSection("rewards." + r.id));
    }

    public double totalWeight() {
        double t = 0;
        for (Reward r : rewards.values()) if (r.weight > 0) t += r.weight;
        return t;
    }

    public List<Reward.Result> roll() {
        List<Reward.Result> out = new ArrayList<>();
        double total = totalWeight();
        if (total <= 0) return out;
        for (int i = 0; i < rolls; i++) {
            double pick = ThreadLocalRandom.current().nextDouble() * total;
            for (Reward r : rewards.values()) {
                if (r.weight <= 0) continue;
                pick -= r.weight;
                if (pick <= 0) {
                    out.add(new Reward.Result(r, r.roll()));
                    break;
                }
            }
        }
        return out;
    }

    public ItemStack buildItem(int amount) {
        ItemStack it = Items.resolve(item, Math.max(1, Math.min(64, amount)));
        if (it == null || it.getType().isAir()) it = new ItemStack(Material.CHEST, Math.max(1, Math.min(64, amount)));
        ItemMeta m = it.getItemMeta();
        m.displayName(Text.item(displayName));
        List<Component> l = new ArrayList<>();
        for (String line : lore) l.add(Text.item(Text.r(line, "rolls", rolls)));
        m.lore(l);
        if (glow) {
            m.addEnchant(Enchantment.UNBREAKING, 1, true);
            m.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        }
        m.getPersistentDataContainer().set(SynifyPouchs.get().pouches().key, PersistentDataType.STRING, id);
        it.setItemMeta(m);
        return it;
    }
}

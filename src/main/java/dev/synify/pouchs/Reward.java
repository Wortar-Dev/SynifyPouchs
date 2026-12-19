package dev.synify.pouchs;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public final class Reward {
    public enum Type {ITEM, MONEY, POINTS, EXP, CURRENCY, COMMAND}

    public record Result(Reward reward, double amount) {
    }

    public final String id;
    public Type type = Type.ITEM;
    public double weight = 10;
    public double min = 1;
    public double max = 1;
    public String value = "";
    public String displayName = "";
    public String displayItem = "";
    public boolean broadcast;
    public String message = "";
    public List<String> commands = new ArrayList<>();

    public Reward(String id) {
        this.id = id;
    }

    public static Reward load(String id, ConfigurationSection s) {
        Reward r = new Reward(id);
        try {
            r.type = Type.valueOf(s.getString("type", "ITEM").toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            r.type = Type.ITEM;
        }
        r.weight = s.getDouble("weight", 10);
        r.min = s.getDouble("min", 1);
        r.max = Math.max(r.min, s.getDouble("max", r.min));
        r.value = s.getString("value", "");
        r.displayName = s.getString("display-name", "");
        r.displayItem = s.getString("display-item", "");
        r.broadcast = s.getBoolean("broadcast", false);
        r.message = s.getString("message", "");
        r.commands = new ArrayList<>(s.getStringList("commands"));
        return r;
    }

    public void save(ConfigurationSection s) {
        s.set("type", type.name());
        s.set("weight", weight);
        s.set("min", min);
        s.set("max", max);
        s.set("value", value);
        if (!displayName.isBlank()) s.set("display-name", displayName);
        if (!displayItem.isBlank()) s.set("display-item", displayItem);
        if (broadcast) s.set("broadcast", true);
        if (!message.isBlank()) s.set("message", message);
        if (!commands.isEmpty()) s.set("commands", commands);
    }

    public double roll() {
        double v = min + (max > min ? ThreadLocalRandom.current().nextDouble() * (max - min) : 0);
        if (type == Type.MONEY) return Math.round(v * 100.0) / 100.0;
        return Math.max(1, Math.round(v));
    }

    public Component label(double amount) {
        String a = Text.fmt(amount);
        if (!displayName.isBlank()) return Text.parse(Text.r(displayName, "amount", a));
        switch (type) {
            case ITEM: {
                ItemStack it = Items.resolve(value, 1);
                Component n;
                if (it == null) n = Component.text(value);
                else if (it.hasItemMeta() && it.getItemMeta().hasDisplayName()) n = it.getItemMeta().displayName();
                else n = Component.translatable(it.getType().translationKey());
                return Text.parse("<white>" + a + "x </white>").append(n);
            }
            case MONEY:
                return Text.parse("<gradient:#f6d365:#fda085><bold>$" + a + "</bold> Money</gradient>");
            case POINTS:
                return Text.parse("<gradient:#84fab0:#8fd3f4><bold>" + a + "</bold> Points</gradient>");
            case EXP:
                return Text.parse("<gradient:#a8ff78:#78ffd6><bold>" + a + "</bold> Experience</gradient>");
            case CURRENCY:
                return Text.parse("<gradient:#fbc2eb:#a6c1ee><bold>" + a + "</bold> " + value + "</gradient>");
            default:
                return Text.parse("<gradient:#a18cd1:#fbc2eb>Special Reward</gradient>");
        }
    }

    public ItemStack icon(Result res) {
        ItemStack it = null;
        if (type == Type.ITEM) it = Items.resolve(value, (int) Math.min(64, Math.max(1, res.amount())));
        if (it == null && !displayItem.isBlank()) it = Items.resolve(displayItem, 1);
        if (it == null) {
            Material m = switch (type) {
                case ITEM -> Material.BARRIER;
                case MONEY -> Material.GOLD_INGOT;
                case POINTS -> Material.NETHER_STAR;
                case EXP -> Material.EXPERIENCE_BOTTLE;
                case CURRENCY -> Material.SUNFLOWER;
                case COMMAND -> Material.COMMAND_BLOCK;
            };
            it = new ItemStack(m);
        }
        ItemMeta meta = it.getItemMeta();
        if (type != Type.ITEM || !displayName.isBlank() || !meta.hasDisplayName()) {
            meta.displayName(label(res.amount()).decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));
        }
        it.setItemMeta(meta);
        return it;
    }

    public void give(Player p, Result res, boolean quiet) {
        SynifyPouchs plugin = SynifyPouchs.get();
        int whole = (int) Math.round(res.amount());
        switch (type) {
            case ITEM -> {
                ItemStack it = Items.resolve(value, whole);
                if (it != null) {
                    for (ItemStack left : p.getInventory().addItem(it).values()) p.getWorld().dropItemNaturally(p.getLocation(), left);
                }
            }
            case MONEY -> plugin.hooks().money(p, res.amount());
            case POINTS -> plugin.hooks().points(p, whole);
            case EXP -> p.giveExp(whole);
            case CURRENCY -> {
                String cmd = plugin.getConfig().getString("currencies." + value);
                if (cmd != null) Bukkit.dispatchCommand(Bukkit.getConsoleSender(), Text.r(cmd, "player", p.getName(), "amount", Text.fmt(res.amount())));
            }
            case COMMAND -> {
                for (String c : commands) Bukkit.dispatchCommand(Bukkit.getConsoleSender(), Text.r(c, "player", p.getName(), "amount", Text.fmt(res.amount())));
            }
        }
        if (!quiet && (type == Type.MONEY || type == Type.POINTS || type == Type.CURRENCY)) {
            String[] colors = TitleFx.colors(type);
            TitleFx.countUp(plugin, p, res.amount(), colors[0], colors[1], !displayName.isBlank() ? "" : TitleFx.label(this));
        }
        if (quiet) return;
        if (!message.isBlank()) p.sendMessage(Text.parse(p, Text.r(message, "player", p.getName(), "amount", Text.fmt(res.amount()))));
        if (broadcast) {
            Bukkit.broadcast(Text.parse(plugin.getConfig().getString("messages.prefix", "")).append(Text.parse("<white>" + p.getName() + " <gray>won ")).append(label(res.amount())));
        }
    }
}

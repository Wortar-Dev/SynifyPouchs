package dev.synify.pouchs;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class PouchCommand implements CommandExecutor, TabCompleter {
    private final SynifyPouchs plugin;

    public PouchCommand(SynifyPouchs plugin) {
        this.plugin = plugin;
    }

    private boolean admin(CommandSender s) {
        if (s.hasPermission("synifypouchs.admin")) return true;
        plugin.send(s, "no-permission");
        return false;
    }

    private void help(CommandSender s) {
        for (String line : plugin.getConfig().getStringList("messages.help")) s.sendMessage(Text.parse(line));
    }

    private int num(String s, int def) {
        try {
            return Math.max(1, Integer.parseInt(s));
        } catch (Exception e) {
            return def;
        }
    }

    private void give(CommandSender s, Player target, Pouch pouch, int amount, boolean virtual) {
        if (virtual) {
            plugin.data().addVirtual(target.getUniqueId(), pouch.id, amount);
            plugin.send(target, "received-virtual", "amount", amount, "pouch", pouch.displayName);
        } else {
            plugin.pouches().giveItem(target, pouch, amount);
            plugin.send(target, "received", "amount", amount, "pouch", pouch.displayName);
        }
        plugin.send(s, "given", "amount", amount, "pouch", pouch.displayName, "player", target.getName());
    }

    @Override
    public boolean onCommand(CommandSender s, Command c, String label, String[] a) {
        if (a.length == 0) {
            if (!(s instanceof Player p)) {
                help(s);
                return true;
            }
            if (!p.hasPermission("synifypouchs.virtual")) {
                plugin.send(p, "no-permission");
                return true;
            }
            new VirtualMenu(plugin, p).open();
            return true;
        }
        String sub = a[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "help" -> help(s);
            case "reload" -> {
                if (!admin(s)) return true;
                plugin.reload();
                plugin.send(s, "reloaded");
            }
            case "list" -> {
                if (!admin(s)) return true;
                plugin.sendRaw(s, "<gray>Pouches: <white>" + String.join("<gray>, <white>", plugin.pouches().ids()));
            }
            case "give" -> {
                if (!admin(s)) return true;
                if (a.length < 3) {
                    help(s);
                    return true;
                }
                Player t = Bukkit.getPlayerExact(a[1]);
                Pouch pouch = plugin.pouches().get(a[2]);
                if (t == null) {
                    plugin.send(s, "unknown-player");
                    return true;
                }
                if (pouch == null) {
                    plugin.send(s, "unknown-pouch", "id", a[2]);
                    return true;
                }
                int amount = a.length > 3 ? num(a[3], 1) : 1;
                give(s, t, pouch, amount, a.length > 4 && a[4].equalsIgnoreCase("virtual"));
            }
            case "giveall" -> {
                if (!admin(s)) return true;
                if (a.length < 2) {
                    help(s);
                    return true;
                }
                Pouch pouch = plugin.pouches().get(a[1]);
                if (pouch == null) {
                    plugin.send(s, "unknown-pouch", "id", a[1]);
                    return true;
                }
                int amount = a.length > 2 ? num(a[2], 1) : 1;
                boolean virtual = a.length > 3 && a[3].equalsIgnoreCase("virtual");
                for (Player t : Bukkit.getOnlinePlayers()) give(s, t, pouch, amount, virtual);
            }
            case "create" -> {
                if (!admin(s)) return true;
                if (a.length < 2) {
                    help(s);
                    return true;
                }
                String id = a[1].toLowerCase(Locale.ROOT);
                if (!id.matches("[a-z0-9_]{1,32}")) {
                    plugin.send(s, "invalid-id");
                    return true;
                }
                if (plugin.pouches().get(id) != null) {
                    plugin.send(s, "exists");
                    return true;
                }
                Pouch p = plugin.pouches().create(id);
                plugin.send(s, "created", "id", id);
                if (s instanceof Player pl) new PouchEditor(plugin, pl, p).open();
            }
            case "delete" -> {
                if (!admin(s)) return true;
                if (a.length < 2 || plugin.pouches().get(a[1]) == null) {
                    plugin.send(s, "unknown-pouch", "id", a.length < 2 ? "?" : a[1]);
                    return true;
                }
                plugin.pouches().delete(a[1].toLowerCase(Locale.ROOT));
                plugin.send(s, "deleted", "id", a[1]);
            }
            case "edit" -> {
                if (!admin(s)) return true;
                if (!(s instanceof Player p)) {
                    plugin.send(s, "player-only");
                    return true;
                }
                if (a.length < 2) {
                    new AdminMenu(plugin, p, 0).open();
                    return true;
                }
                Pouch pouch = plugin.pouches().get(a[1]);
                if (pouch == null) {
                    plugin.send(s, "unknown-pouch", "id", a[1]);
                    return true;
                }
                new PouchEditor(plugin, p, pouch).open();
            }
            case "saveitem" -> {
                if (!admin(s)) return true;
                if (!(s instanceof Player p)) {
                    plugin.send(s, "player-only");
                    return true;
                }
                ItemStack hand = p.getInventory().getItemInMainHand();
                if (hand.getType().isAir() || a.length < 2) {
                    plugin.send(s, "hold-item");
                    return true;
                }
                String id = a[1].toLowerCase(Locale.ROOT);
                ItemStack copy = hand.clone();
                copy.setAmount(1);
                plugin.saveItem(id, copy);
                plugin.send(s, "item-saved", "id", id);
            }
            case "test" -> {
                if (!admin(s)) return true;
                if (!(s instanceof Player p)) {
                    plugin.send(s, "player-only");
                    return true;
                }
                if (a.length < 2 || plugin.animations().get(a[1]) == null) {
                    plugin.send(s, "unknown-animation", "id", a.length < 2 ? "?" : a[1]);
                    return true;
                }
                Pouch pouch = a.length > 2 ? plugin.pouches().get(a[2]) : plugin.pouches().all().stream().filter(x -> x.totalWeight() > 0).findFirst().orElse(null);
                if (pouch == null || pouch.totalWeight() <= 0) {
                    plugin.send(s, "empty-pouch");
                    return true;
                }
                if (plugin.sessions().containsKey(p.getUniqueId())) {
                    plugin.send(s, "busy");
                    return true;
                }
                plugin.send(s, "test-started", "id", a[1]);
                new Session(plugin, p, pouch, plugin.animations().get(a[1]), pouch.roll(), true).start();
            }
            default -> help(s);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender s, Command c, String label, String[] a) {
        List<String> out = new ArrayList<>();
        if (!s.hasPermission("synifypouchs.admin")) return out;
        if (a.length == 1) {
            out.addAll(List.of("help", "give", "giveall", "create", "delete", "edit", "list", "saveitem", "test", "reload"));
        } else {
            String sub = a[0].toLowerCase(Locale.ROOT);
            if (a.length == 2 && sub.equals("give")) Bukkit.getOnlinePlayers().forEach(p -> out.add(p.getName()));
            if (a.length == 2 && List.of("giveall", "delete", "edit").contains(sub)) out.addAll(plugin.pouches().ids());
            if (a.length == 3 && sub.equals("give")) out.addAll(plugin.pouches().ids());
            if (a.length == 2 && sub.equals("test")) out.addAll(plugin.animations().keySet());
            if (a.length == 3 && sub.equals("test")) out.addAll(plugin.pouches().ids());
            if ((a.length == 5 && sub.equals("give")) || (a.length == 4 && sub.equals("giveall"))) out.add("virtual");
        }
        String last = a[a.length - 1].toLowerCase(Locale.ROOT);
        out.removeIf(x -> !x.toLowerCase(Locale.ROOT).startsWith(last));
        return out;
    }
}

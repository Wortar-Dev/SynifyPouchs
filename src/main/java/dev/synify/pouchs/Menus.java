package dev.synify.pouchs;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

final class Menus {
    private Menus() {
    }

    static void later(SynifyPouchs plugin, Runnable r) {
        Bukkit.getScheduler().runTask(plugin, r);
    }

    static double[] range(String s) {
        try {
            String t = s.trim().replace(",", ".");
            if (t.contains("-")) {
                String[] p = t.split("-");
                double a = Double.parseDouble(p[0].trim());
                double b = Double.parseDouble(p[1].trim());
                return new double[]{Math.min(a, b), Math.max(a, b)};
            }
            double v = Double.parseDouble(t);
            return new double[]{v, v};
        } catch (Exception e) {
            return null;
        }
    }
}

final class VirtualMenu extends Menu {
    private final Map<Integer, String> slots = new HashMap<>();

    VirtualMenu(SynifyPouchs plugin, Player player) {
        super(plugin, player, 6, "<gradient:#a18cd1:#fbc2eb><bold>Your Pouches</bold></gradient>");
    }

    @Override
    protected void render() {
        inv.clear();
        slots.clear();
        fill();
        UUID u = player.getUniqueId();
        int slot = 0;
        for (Pouch p : plugin.pouches().all()) {
            int count = plugin.data().virtual(u, p.id);
            if (count <= 0 || slot >= 45) continue;
            ItemStack it = p.buildItem(Math.min(64, count));
            ItemMeta m = it.getItemMeta();
            List<Component> lore = new ArrayList<>(m.lore() == null ? List.of() : m.lore());
            lore.add(Component.empty());
            lore.add(Text.item("<gray>Stored: <white>" + count));
            lore.add(Text.item("<yellow>Left-click <gray>open with animation"));
            lore.add(Text.item("<yellow>Right-click <gray>open all instantly"));
            lore.add(Text.item("<yellow>Shift + Left <gray>withdraw one"));
            lore.add(Text.item("<yellow>Shift + Right <gray>withdraw stack"));
            m.lore(lore);
            it.setItemMeta(m);
            inv.setItem(slot, it);
            slots.put(slot, p.id);
            slot++;
        }
        if (slots.isEmpty()) inv.setItem(22, icon(Material.BARRIER, "<red>No virtual pouches", "<gray>Shift + Right-click a pouch item", "<gray>to store it here."));
        inv.setItem(49, icon(Material.NETHER_STAR, "<gradient:#a18cd1:#fbc2eb><bold>Virtual Storage</bold></gradient>", "<gray>Opened so far: <white>" + plugin.data().openedTotal(u)));
        inv.setItem(53, icon(Material.BARRIER, "<red>Close"));
    }

    @Override
    public void click(InventoryClickEvent e) {
        int s = e.getSlot();
        if (s == 53) {
            player.closeInventory();
            return;
        }
        String id = slots.get(s);
        if (id == null) return;
        Pouch pouch = plugin.pouches().get(id);
        UUID u = player.getUniqueId();
        int count = plugin.data().virtual(u, id);
        if (pouch == null || count <= 0) {
            render();
            return;
        }
        if (e.isShiftClick()) {
            int n = e.isLeftClick() ? 1 : Math.min(64, count);
            plugin.data().addVirtual(u, id, -n);
            plugin.pouches().giveItem(player, pouch, n);
            plugin.send(player, "withdrawn", "amount", n, "pouch", pouch.displayName);
            render();
            return;
        }
        if (!plugin.pouches().ready(player, pouch)) return;
        if (e.isLeftClick()) {
            plugin.data().addVirtual(u, id, -1);
            Menus.later(plugin, () -> plugin.pouches().openAnimated(player, pouch));
        } else if (e.isRightClick()) {
            int n = Math.min(count, 500);
            plugin.data().addVirtual(u, id, -n);
            player.closeInventory();
            Menus.later(plugin, () -> plugin.pouches().openBulk(player, pouch, n));
        }
    }
}

final class AdminMenu extends Menu {
    private int page;
    private final Map<Integer, String> slots = new HashMap<>();

    AdminMenu(SynifyPouchs plugin, Player player, int page) {
        super(plugin, player, 6, "<gradient:#4facfe:#00f2fe><bold>Pouch Editor</bold></gradient>");
        this.page = page;
    }

    @Override
    protected void render() {
        inv.clear();
        slots.clear();
        fill();
        List<Pouch> all = plugin.pouches().all();
        int start = page * 45;
        for (int i = 0; i < 45 && start + i < all.size(); i++) {
            Pouch p = all.get(start + i);
            ItemStack it = p.buildItem(1);
            ItemMeta m = it.getItemMeta();
            List<Component> lore = new ArrayList<>();
            lore.add(Text.item("<gray>Id: <white>" + p.id));
            lore.add(Text.item("<gray>Rewards: <white>" + p.rewards.size()));
            lore.add(Text.item("<gray>Animation: <white>" + p.animation));
            lore.add(Component.empty());
            lore.add(Text.item("<yellow>Click <gray>to edit"));
            m.lore(lore);
            it.setItemMeta(m);
            inv.setItem(i, it);
            slots.put(i, p.id);
        }
        inv.setItem(45, icon(Material.ARROW, "<yellow>Previous page"));
        inv.setItem(49, icon(Material.EMERALD, "<green><bold>Create new pouch"));
        inv.setItem(53, icon(Material.ARROW, "<yellow>Next page"));
    }

    @Override
    public void click(InventoryClickEvent e) {
        int s = e.getSlot();
        if (s == 45 && page > 0) {
            page--;
            render();
        } else if (s == 53 && (page + 1) * 45 < plugin.pouches().all().size()) {
            page++;
            render();
        } else if (s == 49) {
            plugin.prompts().ask(player, "<gray>Enter an id for the new pouch <dark_gray>(a-z, 0-9, _)", text -> {
                String id = text.toLowerCase().trim();
                if (!id.matches("[a-z0-9_]{1,32}")) {
                    plugin.send(player, "invalid-id");
                    new AdminMenu(plugin, player, 0).open();
                    return;
                }
                if (plugin.pouches().get(id) != null) {
                    plugin.send(player, "exists");
                    new AdminMenu(plugin, player, 0).open();
                    return;
                }
                Pouch p = plugin.pouches().create(id);
                plugin.send(player, "created", "id", id);
                new PouchEditor(plugin, player, p).open();
            }, () -> new AdminMenu(plugin, player, 0).open());
        } else if (slots.containsKey(s)) {
            Pouch p = plugin.pouches().get(slots.get(s));
            if (p != null) new PouchEditor(plugin, player, p).open();
        }
    }
}

final class PouchEditor extends Menu {
    private final Pouch pouch;
    private boolean confirmDelete;

    PouchEditor(SynifyPouchs plugin, Player player, Pouch pouch) {
        super(plugin, player, 3, "<gradient:#a18cd1:#fbc2eb><bold>Editing: " + pouch.id + "</bold></gradient>");
        this.pouch = pouch;
    }

    @Override
    protected void render() {
        inv.clear();
        fill();
        inv.setItem(10, withLore(pouch.buildItem(1), "", "<yellow>Click with an item on your cursor", "<gray>to use it as the pouch item", "<gray>(custom items supported)"));
        inv.setItem(11, icon(Material.NAME_TAG, "<gradient:#f6d365:#fda085><bold>Display name</bold></gradient>", "<gray>Current: <reset>" + pouch.displayName, "", "<yellow>Click <gray>to change (MiniMessage gradients)"));
        inv.setItem(12, icon(Material.JUKEBOX, "<gradient:#84fab0:#8fd3f4><bold>Opening animation</bold></gradient>", "<gray>Current: <white>" + pouch.animation, "", "<yellow>Click <gray>to choose"));
        inv.setItem(13, icon(Material.CHEST, "<gradient:#f6d365:#fda085><bold>Rewards</bold></gradient>", "<gray>Total: <white>" + pouch.rewards.size(), "", "<yellow>Click <gray>to manage"));
        inv.setItem(14, icon(Material.REPEATER, "<gradient:#a8ff78:#78ffd6><bold>Rolls</bold></gradient>", "<gray>Rewards per opening: <white>" + pouch.rolls, "", "<yellow>Left <gray>+1  <yellow>Right <gray>-1"));
        inv.setItem(15, icon(pouch.glow ? Material.GLOWSTONE_DUST : Material.GUNPOWDER, "<gradient:#fbc2eb:#a6c1ee><bold>Glow</bold></gradient>", "<gray>Enabled: " + (pouch.glow ? "<green>yes" : "<red>no"), "", "<yellow>Click <gray>to toggle"));
        inv.setItem(16, icon(Material.PAPER, "<gradient:#ff9a9e:#fad0c4><bold>Permission</bold></gradient>", "<gray>Current: <white>" + (pouch.permission.isBlank() ? "none" : pouch.permission), "", "<yellow>Click <gray>to change"));
        inv.setItem(18, icon(Material.ARROW, "<yellow>Back"));
        inv.setItem(22, icon(Material.LIME_DYE, "<green><bold>Give yourself one</bold>"));
        inv.setItem(23, icon(Material.ENDER_EYE, "<aqua><bold>Preview animation</bold>"));
        inv.setItem(26, icon(Material.TNT, confirmDelete ? "<dark_red><bold>Click again to confirm" : "<red><bold>Delete pouch</bold>"));
    }

    private void applyItemSlot(ItemStack cursor) {
        if (cursor == null || cursor.getType().isAir()) {
            plugin.send(player, "no-cursor");
            return;
        }
        String id = "pouch_" + pouch.id;
        ItemStack copy = cursor.clone();
        copy.setAmount(1);
        plugin.saveItem(id, copy);
        pouch.item = "saved:" + id;
        plugin.pouches().save();
        render();
    }

    @Override
    public boolean isDropSlot(int slot) {
        return slot == 10;
    }

    @Override
    public void onDrop(int slot, ItemStack cursor) {
        applyItemSlot(cursor);
    }

    private static ItemStack withLore(ItemStack it, String... extra) {
        ItemMeta m = it.getItemMeta();
        List<Component> l = new ArrayList<>(m.lore() == null ? List.of() : m.lore());
        for (String s : extra) l.add(Text.item(s));
        m.lore(l);
        it.setItemMeta(m);
        return it;
    }

    @Override
    public void click(InventoryClickEvent e) {
        int s = e.getSlot();
        if (s != 26) confirmDelete = false;
        switch (s) {
            case 10 -> applyItemSlot(e.getCursor());
            case 11 -> plugin.prompts().ask(player, "<gray>Enter the new display name <dark_gray>(e.g. <gradient:#f6d365:#fda085>Gold Pouch</gradient>)", t -> {
                pouch.displayName = t;
                plugin.pouches().save();
                open();
            }, this::open);
            case 12 -> new AnimationPicker(plugin, player, pouch, 0).open();
            case 13 -> new RewardsMenu(plugin, player, pouch, 0).open();
            case 14 -> {
                pouch.rolls = Math.max(1, Math.min(20, pouch.rolls + (e.isLeftClick() ? 1 : -1)));
                plugin.pouches().save();
                render();
            }
            case 15 -> {
                pouch.glow = !pouch.glow;
                plugin.pouches().save();
                render();
            }
            case 16 -> plugin.prompts().ask(player, "<gray>Enter the permission required to open this pouch <dark_gray>(type <white>none</white> to remove)", t -> {
                pouch.permission = t.equalsIgnoreCase("none") ? "" : t.trim();
                plugin.pouches().save();
                open();
            }, this::open);
            case 18 -> new AdminMenu(plugin, player, 0).open();
            case 22 -> plugin.pouches().giveItem(player, pouch, 1);
            case 23 -> {
                if (pouch.totalWeight() <= 0) {
                    plugin.send(player, "empty-pouch");
                    return;
                }
                if (plugin.sessions().containsKey(player.getUniqueId())) return;
                Animations.Def def = plugin.animation(pouch.animation);
                Menus.later(plugin, () -> new Session(plugin, player, pouch, def, pouch.roll(), true).start());
            }
            case 26 -> {
                if (!confirmDelete) {
                    confirmDelete = true;
                    render();
                    return;
                }
                plugin.pouches().delete(pouch.id);
                plugin.send(player, "deleted", "id", pouch.id);
                new AdminMenu(plugin, player, 0).open();
            }
            default -> {
            }
        }
    }
}

final class AnimationPicker extends Menu {
    private final Pouch pouch;
    private int page;
    private final Map<Integer, String> slots = new HashMap<>();

    AnimationPicker(SynifyPouchs plugin, Player player, Pouch pouch, int page) {
        super(plugin, player, 6, "<gradient:#84fab0:#8fd3f4><bold>Choose Animation</bold></gradient>");
        this.pouch = pouch;
        this.page = page;
    }

    @Override
    protected void render() {
        inv.clear();
        slots.clear();
        fill();
        List<Animations.Def> defs = new ArrayList<>(plugin.animations().values());
        int start = page * 45;
        for (int i = 0; i < 45 && start + i < defs.size(); i++) {
            Animations.Def d = defs.get(start + i);
            boolean sel = d.id.equals(pouch.animation);
            ItemStack it = icon(d.icon(), (sel ? "<green><bold>" : "<white><bold>") + d.id, "<gray>Engine: <white>" + d.engine.name().toLowerCase(), "<gray>Steps: <white>" + d.steps, "", sel ? "<green>Selected" : "<yellow>Left-click <gray>to select", "<yellow>Right-click <gray>to preview");
            if (sel) {
                ItemMeta m = it.getItemMeta();
                m.addEnchant(Enchantment.UNBREAKING, 1, true);
                m.addItemFlags(ItemFlag.HIDE_ENCHANTS);
                it.setItemMeta(m);
            }
            inv.setItem(i, it);
            slots.put(i, d.id);
        }
        inv.setItem(45, icon(Material.ARROW, "<yellow>Previous page"));
        inv.setItem(49, icon(Material.BARRIER, "<red>Back"));
        inv.setItem(53, icon(Material.ARROW, "<yellow>Next page"));
    }

    @Override
    public void click(InventoryClickEvent e) {
        int s = e.getSlot();
        if (s == 45 && page > 0) {
            page--;
            render();
        } else if (s == 53 && (page + 1) * 45 < plugin.animations().size()) {
            page++;
            render();
        } else if (s == 49) {
            new PouchEditor(plugin, player, pouch).open();
        } else if (slots.containsKey(s)) {
            String id = slots.get(s);
            if (e.isRightClick()) {
                if (pouch.totalWeight() <= 0 || plugin.sessions().containsKey(player.getUniqueId())) return;
                Animations.Def def = plugin.animations().get(id);
                Menus.later(plugin, () -> new Session(plugin, player, pouch, def, pouch.roll(), true).start());
            } else {
                pouch.animation = id;
                plugin.pouches().save();
                render();
            }
        }
    }
}

final class RewardsMenu extends Menu {
    private final Pouch pouch;
    private int page;
    private final Map<Integer, String> slots = new HashMap<>();

    RewardsMenu(SynifyPouchs plugin, Player player, Pouch pouch, int page) {
        super(plugin, player, 6, "<gradient:#f6d365:#fda085><bold>Rewards: " + pouch.id + "</bold></gradient>");
        this.pouch = pouch;
        this.page = page;
    }

    @Override
    protected void render() {
        inv.clear();
        slots.clear();
        fill();
        List<Reward> list = new ArrayList<>(pouch.rewards.values());
        double total = pouch.totalWeight();
        int start = page * 45;
        for (int i = 0; i < 45 && start + i < list.size(); i++) {
            Reward r = list.get(start + i);
            ItemStack it = r.icon(new Reward.Result(r, r.min));
            ItemMeta m = it.getItemMeta();
            double chance = total <= 0 ? 0 : r.weight / total * 100.0;
            List<Component> lore = new ArrayList<>();
            lore.add(Text.item("<gray>Type: <white>" + r.type.name().toLowerCase()));
            lore.add(Text.item("<gray>Amount: <white>" + Text.fmt(r.min) + (r.max > r.min ? " - " + Text.fmt(r.max) : "")));
            lore.add(Text.item("<gray>Weight: <white>" + Text.fmt(r.weight) + " <dark_gray>(" + String.format(java.util.Locale.US, "%.2f", chance) + "%)"));
            lore.add(Component.empty());
            lore.add(Text.item("<yellow>Left <gray>weight +1  <yellow>Right <gray>weight -1"));
            lore.add(Text.item("<yellow>Shift <gray>for 10"));
            lore.add(Text.item("<red>Drop (Q) <gray>to remove"));
            m.lore(lore);
            it.setItemMeta(m);
            inv.setItem(i, it);
            slots.put(i, r.id);
        }
        inv.setItem(45, icon(Material.ARROW, "<yellow>Previous page"));
        inv.setItem(46, icon(Material.BARRIER, "<red>Back"));
        inv.setItem(47, icon(Material.HOPPER, "<green><bold>Add item from cursor</bold>", "<gray>Click with an item on your cursor.", "<gray>Custom items keep all their data."));
        inv.setItem(48, icon(Material.EMERALD, "<green><bold>Add other reward</bold>", "<gray>Money, points, exp, currency, command"));
        inv.setItem(53, icon(Material.ARROW, "<yellow>Next page"));
    }

    private String newId() {
        String id;
        do {
            id = "r" + Integer.toString((int) (Math.random() * 1_000_000), 36);
        } while (pouch.rewards.containsKey(id));
        return id;
    }

    @Override
    public void click(InventoryClickEvent e) {
        int s = e.getSlot();
        if (s == 45 && page > 0) {
            page--;
            render();
        } else if (s == 53 && (page + 1) * 45 < pouch.rewards.size()) {
            page++;
            render();
        } else if (s == 46) {
            new PouchEditor(plugin, player, pouch).open();
        } else if (s == 47) {
            addItemReward(e.getCursor());
        } else if (s == 48) {
            new TypeMenu(plugin, player, pouch).open();
        } else if (slots.containsKey(s)) {
            Reward r = pouch.rewards.get(slots.get(s));
            if (r == null) return;
            if (e.getClick() == ClickType.DROP || e.getClick() == ClickType.CONTROL_DROP) {
                pouch.rewards.remove(r.id);
            } else {
                double step = e.isShiftClick() ? 10 : 1;
                r.weight = Math.max(0.1, r.weight + (e.isLeftClick() ? step : -step));
            }
            plugin.pouches().save();
            render();
        }
    }

    private void addItemReward(ItemStack cursor) {
        if (cursor == null || cursor.getType().isAir()) {
            plugin.send(player, "no-cursor");
            return;
        }
        String id = newId();
        ItemStack copy = cursor.clone();
        copy.setAmount(1);
        plugin.saveItem("reward_" + pouch.id + "_" + id, copy);
        Reward r = new Reward(id);
        r.type = Reward.Type.ITEM;
        r.value = "saved:reward_" + pouch.id + "_" + id;
        r.min = cursor.getAmount();
        r.max = cursor.getAmount();
        pouch.rewards.put(id, r);
        plugin.pouches().save();
        render();
    }

    @Override
    public boolean isDropSlot(int slot) {
        return slot == 47;
    }

    @Override
    public void onDrop(int slot, ItemStack cursor) {
        addItemReward(cursor);
    }
}

final class TypeMenu extends Menu {
    private final Pouch pouch;

    TypeMenu(SynifyPouchs plugin, Player player, Pouch pouch) {
        super(plugin, player, 3, "<gradient:#f6d365:#fda085><bold>Reward Type</bold></gradient>");
        this.pouch = pouch;
    }

    @Override
    protected void render() {
        inv.clear();
        fill();
        inv.setItem(10, icon(Material.GOLD_INGOT, "<gold><bold>Money</bold>", "<gray>Vault economy"));
        inv.setItem(11, icon(Material.NETHER_STAR, "<aqua><bold>Points</bold>", "<gray>PlayerPoints"));
        inv.setItem(12, icon(Material.EXPERIENCE_BOTTLE, "<green><bold>Experience</bold>", "<gray>Vanilla exp points"));
        inv.setItem(13, icon(Material.SUNFLOWER, "<light_purple><bold>Currency</bold>", "<gray>Any economy defined in", "<gray>config.yml under currencies"));
        inv.setItem(14, icon(Material.COMMAND_BLOCK, "<red><bold>Command</bold>", "<gray>Run console commands"));
        inv.setItem(22, icon(Material.BARRIER, "<red>Back"));
    }

    private void finish(Reward r) {
        pouch.rewards.put(r.id, r);
        plugin.pouches().save();
        new RewardsMenu(plugin, player, pouch, 0).open();
    }

    private String newId() {
        String id;
        do {
            id = "r" + Integer.toString((int) (Math.random() * 1_000_000), 36);
        } while (pouch.rewards.containsKey(id));
        return id;
    }

    private void askWeight(Reward r) {
        plugin.prompts().ask(player, "<gray>Enter the weight <dark_gray>(higher = more common, e.g. 10)", t -> {
            try {
                r.weight = Math.max(0.1, Double.parseDouble(t.trim().replace(",", ".")));
            } catch (NumberFormatException ex) {
                plugin.send(player, "invalid-number");
                new RewardsMenu(plugin, player, pouch, 0).open();
                return;
            }
            finish(r);
        }, () -> new RewardsMenu(plugin, player, pouch, 0).open());
    }

    private void askAmount(Reward r) {
        plugin.prompts().ask(player, "<gray>Enter the amount or a range <dark_gray>(e.g. 100 or 50-200)", t -> {
            double[] range = Menus.range(t);
            if (range == null || range[0] <= 0) {
                plugin.send(player, "invalid-number");
                new RewardsMenu(plugin, player, pouch, 0).open();
                return;
            }
            r.min = range[0];
            r.max = range[1];
            askWeight(r);
        }, () -> new RewardsMenu(plugin, player, pouch, 0).open());
    }

    @Override
    public void click(InventoryClickEvent e) {
        Reward r = new Reward(newId());
        switch (e.getSlot()) {
            case 10 -> {
                r.type = Reward.Type.MONEY;
                askAmount(r);
            }
            case 11 -> {
                r.type = Reward.Type.POINTS;
                askAmount(r);
            }
            case 12 -> {
                r.type = Reward.Type.EXP;
                askAmount(r);
            }
            case 13 -> {
                r.type = Reward.Type.CURRENCY;
                plugin.prompts().ask(player, "<gray>Enter the currency name <dark_gray>(defined in config.yml)", t -> {
                    String name = t.trim();
                    if (!plugin.getConfig().isString("currencies." + name)) {
                        plugin.send(player, "invalid-currency");
                        new RewardsMenu(plugin, player, pouch, 0).open();
                        return;
                    }
                    r.value = name;
                    askAmount(r);
                }, () -> new RewardsMenu(plugin, player, pouch, 0).open());
            }
            case 14 -> {
                r.type = Reward.Type.COMMAND;
                r.min = 1;
                r.max = 1;
                plugin.prompts().ask(player, "<gray>Enter the console command <dark_gray>(no slash, use {player})", t -> {
                    r.commands.add(t.startsWith("/") ? t.substring(1) : t);
                    plugin.prompts().ask(player, "<gray>Enter the display name <dark_gray>(MiniMessage gradients supported)", n -> {
                        r.displayName = n;
                        askWeight(r);
                    }, () -> new RewardsMenu(plugin, player, pouch, 0).open());
                }, () -> new RewardsMenu(plugin, player, pouch, 0).open());
            }
            case 22 -> new RewardsMenu(plugin, player, pouch, 0).open();
            default -> {
            }
        }
    }
}

package dev.synify.pouchs;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import java.util.Arrays;

public abstract class Menu implements InventoryHolder {
    protected final SynifyPouchs plugin;
    protected final Player player;
    protected final Inventory inv;

    protected Menu(SynifyPouchs plugin, Player player, int rows, String title) {
        this.plugin = plugin;
        this.player = player;
        this.inv = Bukkit.createInventory(this, rows * 9, Text.parse(title));
    }

    protected abstract void render();

    public abstract void click(InventoryClickEvent e);

    public boolean isDropSlot(int slot) {
        return false;
    }

    public void onDrop(int slot, ItemStack cursor) {
    }

    public void open() {
        render();
        player.openInventory(inv);
    }

    protected void fill() {
        ItemStack p = Animations.pane(Material.BLACK_STAINED_GLASS_PANE);
        for (int i = 0; i < inv.getSize(); i++) inv.setItem(i, p.clone());
    }

    public static ItemStack icon(Material m, String name, String... lore) {
        ItemStack it = new ItemStack(m);
        ItemMeta mt = it.getItemMeta();
        mt.displayName(Text.item(name));
        if (lore.length > 0) mt.lore(Arrays.stream(lore).map(Text::item).toList());
        it.setItemMeta(mt);
        return it;
    }

    public Player getPlayer() {
        return player;
    }

    @Override
    public Inventory getInventory() {
        return inv;
    }
}

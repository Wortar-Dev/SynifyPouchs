package dev.synify.pouchs;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

public final class PouchListener implements Listener {
    private final SynifyPouchs plugin;

    public PouchListener(SynifyPouchs plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        ItemStack item = e.getItem();
        String id = plugin.pouches().idOf(item);
        if (id == null) return;
        e.setCancelled(true);
        if (e.getHand() != EquipmentSlot.HAND) return;
        Pouch pouch = plugin.pouches().get(id);
        Player p = e.getPlayer();
        if (pouch == null) {
            plugin.send(p, "unknown-pouch", "id", id);
            return;
        }
        if (p.isSneaking()) {
            if (!p.hasPermission("synifypouchs.virtual")) {
                plugin.send(p, "no-permission");
                return;
            }
            int n = item.getAmount();
            p.getInventory().setItemInMainHand(null);
            plugin.data().addVirtual(p.getUniqueId(), id, n);
            plugin.send(p, "stored", "amount", n, "pouch", pouch.displayName);
            return;
        }
        if (!plugin.pouches().ready(p, pouch)) return;
        item.setAmount(item.getAmount() - 1);
        plugin.pouches().openAnimated(p, pouch);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent e) {
        if (plugin.pouches().idOf(e.getItemInHand()) != null) e.setCancelled(true);
    }

    private boolean locked(Inventory top) {
        InventoryHolder h = top.getHolder(false);
        return h instanceof Session || h instanceof Menu;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        Inventory top = e.getView().getTopInventory();
        InventoryHolder h = top.getHolder(false);
        if (h instanceof Session) {
            e.setCancelled(true);
            return;
        }
        if (h instanceof Menu m) {
            boolean clickedTop = e.getClickedInventory() == top;
            if (clickedTop || e.isShiftClick() || e.getAction() == InventoryAction.COLLECT_TO_CURSOR) {
                e.setCancelled(true);
            }
            if (clickedTop && e.getWhoClicked() == m.getPlayer()) m.click(e);
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        Inventory top = e.getView().getTopInventory();
        InventoryHolder h = top.getHolder(false);
        if (h instanceof Session) {
            e.setCancelled(true);
            return;
        }
        if (h instanceof Menu m) {
            e.setCancelled(true);
            if (e.getWhoClicked() != m.getPlayer()) return;
            boolean onlyDropSlots = !e.getRawSlots().isEmpty();
            for (int raw : e.getRawSlots()) {
                if (raw >= top.getSize() || !m.isDropSlot(raw)) {
                    onlyDropSlots = false;
                    break;
                }
            }
            if (onlyDropSlots) {
                ItemStack cursor = e.getOldCursor();
                for (int raw : e.getRawSlots()) m.onDrop(raw, cursor);
            }
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        if (e.getInventory().getHolder(false) instanceof Session s) s.finish(false);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Session s = plugin.sessions().get(e.getPlayer().getUniqueId());
        if (s != null) s.finish(false);
    }
}

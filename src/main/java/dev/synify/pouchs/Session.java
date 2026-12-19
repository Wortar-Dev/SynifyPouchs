package dev.synify.pouchs;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;
import java.util.ArrayList;
import java.util.List;

public final class Session implements InventoryHolder {
    private final SynifyPouchs plugin;
    private final Player player;
    private final Pouch pouch;
    private final Animations.Def def;
    private final List<Reward.Result> results;
    private final boolean preview;
    private Inventory inv;
    private List<Animations.Frame> frames;
    private int index;
    private BukkitTask task;
    private boolean finished;

    public Session(SynifyPouchs plugin, Player player, Pouch pouch, Animations.Def def, List<Reward.Result> results, boolean preview) {
        this.plugin = plugin;
        this.player = player;
        this.pouch = pouch;
        this.def = def;
        this.results = results;
        this.preview = preview;
    }

    public void start() {
        plugin.sessions().put(player.getUniqueId(), this);
        List<ItemStack> pool = new ArrayList<>();
        for (Reward r : pouch.rewards.values()) pool.add(r.icon(new Reward.Result(r, r.min)));
        Reward.Result first = results.get(0);
        ItemStack prize = first.reward().icon(first);
        if (pool.isEmpty()) pool.add(prize.clone());
        frames = Animations.frames(def, pool, prize);
        inv = Bukkit.createInventory(this, Animations.size(def), Text.parse(player, Text.r(def.title, "pouch", pouch.displayName)));
        player.openInventory(inv);
        next();
    }

    private void next() {
        if (finished) return;
        if (!player.isOnline()) {
            finish(false);
            return;
        }
        Animations.Frame f = frames.get(index++);
        f.apply().accept(inv);
        player.playSound(player.getLocation(), def.tickSound, 0.7f, f.pitch());
        if (index >= frames.size()) {
            task = Bukkit.getScheduler().runTaskLater(plugin, () -> finish(true), plugin.getConfig().getInt("animation.hold-ticks", 30));
        } else {
            task = Bukkit.getScheduler().runTaskLater(plugin, this::next, f.delay());
        }
    }

    public void finish(boolean close) {
        if (finished) return;
        finished = true;
        if (task != null) task.cancel();
        plugin.sessions().remove(player.getUniqueId());
        if (!preview) {
            String prefix = plugin.getConfig().getString("messages.reward-line", "» ");
            for (Reward.Result r : results) {
                r.reward().give(player, r, false);
                player.sendMessage(Text.parse(prefix).append(r.reward().label(r.amount())));
            }
        }
        if (player.isOnline()) player.playSound(player.getLocation(), def.winSound, 1f, 1f);
        if (close && player.isOnline() && player.getOpenInventory().getTopInventory().getHolder(false) == this) player.closeInventory();
    }

    @Override
    public Inventory getInventory() {
        return inv;
    }
}

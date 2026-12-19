package dev.synify.pouchs;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.scheduler.BukkitTask;
import java.io.File;
import java.io.IOException;
import java.util.UUID;

public final class PlayerData {
    private final SynifyPouchs plugin;
    private final File file;
    private final YamlConfiguration y;
    private BukkitTask task;

    public PlayerData(SynifyPouchs plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "data/players.yml");
        this.y = YamlConfiguration.loadConfiguration(file);
    }

    public int virtual(UUID u, String id) {
        return y.getInt("virtual." + u + "." + id, 0);
    }

    public int virtualTotal(UUID u) {
        int t = 0;
        var s = y.getConfigurationSection("virtual." + u);
        if (s != null) for (String k : s.getKeys(false)) t += s.getInt(k);
        return t;
    }

    public void addVirtual(UUID u, String id, int delta) {
        int v = Math.max(0, virtual(u, id) + delta);
        y.set("virtual." + u + "." + id, v == 0 ? null : v);
        schedule();
    }

    public int opened(UUID u, String id) {
        return y.getInt("opened." + u + "." + id, 0);
    }

    public int openedTotal(UUID u) {
        int t = 0;
        var s = y.getConfigurationSection("opened." + u);
        if (s != null) for (String k : s.getKeys(false)) t += s.getInt(k);
        return t;
    }

    public void addOpened(UUID u, String id, int n) {
        y.set("opened." + u + "." + id, opened(u, id) + n);
        schedule();
    }

    private void schedule() {
        if (task != null || !plugin.isEnabled()) return;
        task = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            task = null;
            saveNow();
        }, 100L);
    }

    public void saveNow() {
        try {
            file.getParentFile().mkdirs();
            y.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("Could not save player data: " + e.getMessage());
        }
    }
}

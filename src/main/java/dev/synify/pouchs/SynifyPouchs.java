package dev.synify.pouchs;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class SynifyPouchs extends JavaPlugin {
    private static SynifyPouchs instance;
    private PouchManager pouches;
    private PlayerData data;
    private Hooks hooks;
    private Prompts prompts;
    private Map<String, Animations.Def> animations = new LinkedHashMap<>();
    private final Map<UUID, Session> sessions = new HashMap<>();
    private YamlConfiguration savedItems;
    private boolean papi;

    public static SynifyPouchs get() {
        return instance;
    }

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        getDataFolder().mkdirs();
        loadSavedItems();
        hooks = new Hooks();
        animations = Animations.load(this);
        pouches = new PouchManager(this);
        pouches.load();
        data = new PlayerData(this);
        prompts = new Prompts(this);
        Bukkit.getPluginManager().registerEvents(prompts, this);
        Bukkit.getPluginManager().registerEvents(new PouchListener(this), this);
        PouchCommand cmd = new PouchCommand(this);
        getCommand("pouchs").setExecutor(cmd);
        getCommand("pouchs").setTabCompleter(cmd);
        papi = Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null;
        if (papi) new PapiHook(this).register();
        getLogger().info("Loaded " + pouches.all().size() + " pouches and " + animations.size() + " animations.");
    }

    @Override
    public void onDisable() {
        for (Session s : new ArrayList<>(sessions.values())) s.finish(false);
        if (data != null) data.saveNow();
    }

    public void reload() {
        reloadConfig();
        loadSavedItems();
        animations = Animations.load(this);
        pouches.load();
    }

    private void loadSavedItems() {
        savedItems = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "data/items.yml"));
    }

    public YamlConfiguration savedItems() {
        return savedItems;
    }

    public void saveItem(String id, ItemStack item) {
        savedItems.set(id, item);
        try {
            File f = new File(getDataFolder(), "data/items.yml");
            f.getParentFile().mkdirs();
            savedItems.save(f);
        } catch (IOException e) {
            getLogger().warning("Could not save items.yml: " + e.getMessage());
        }
    }

    public PouchManager pouches() {
        return pouches;
    }

    public PlayerData data() {
        return data;
    }

    public Hooks hooks() {
        return hooks;
    }

    public Prompts prompts() {
        return prompts;
    }

    public boolean papi() {
        return papi;
    }

    public Map<UUID, Session> sessions() {
        return sessions;
    }

    public Map<String, Animations.Def> animations() {
        return animations;
    }

    public Animations.Def animation(String id) {
        Animations.Def d = animations.get(id);
        if (d != null) return d;
        d = animations.get("roulette_classic");
        if (d != null) return d;
        return animations.values().iterator().next();
    }

    public void send(CommandSender s, String key, Object... kv) {
        String prefix = getConfig().getString("messages.prefix", "");
        s.sendMessage(Text.parse(Text.r(prefix + getConfig().getString("messages." + key, key), kv)));
    }

    public void sendRaw(CommandSender s, String text) {
        s.sendMessage(Text.parse(getConfig().getString("messages.prefix", "") + text));
    }
}

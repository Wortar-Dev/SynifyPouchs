package dev.synify.pouchs;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import java.util.UUID;

public final class Hooks {
    private Class<Object> economyClass;
    private Object economy;

    @SuppressWarnings("unchecked")
    private void resolveVault() {
        if (economy != null) return;
        try {
            economyClass = (Class<Object>) Class.forName("net.milkbowl.vault.economy.Economy");
            RegisteredServiceProvider<Object> rsp = Bukkit.getServicesManager().getRegistration(economyClass);
            if (rsp != null) economy = rsp.getProvider();
        } catch (Throwable ignored) {
        }
    }

    public boolean vault() {
        resolveVault();
        return economy != null;
    }

    public boolean points() {
        return Bukkit.getPluginManager().getPlugin("PlayerPoints") != null;
    }

    public boolean money(Player p, double amount) {
        resolveVault();
        if (economy == null) return false;
        try {
            economyClass.getMethod("depositPlayer", OfflinePlayer.class, double.class).invoke(economy, p, amount);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    public boolean points(Player p, int amount) {
        try {
            Object plugin = Bukkit.getPluginManager().getPlugin("PlayerPoints");
            if (plugin == null) return false;
            Object api = plugin.getClass().getMethod("getAPI").invoke(plugin);
            api.getClass().getMethod("give", UUID.class, int.class).invoke(api, p.getUniqueId(), amount);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }
}

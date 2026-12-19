package dev.synify.pouchs;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

public final class PapiHook extends PlaceholderExpansion {
    private final SynifyPouchs plugin;

    public PapiHook(SynifyPouchs plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "synifypouchs";
    }

    @Override
    public @NotNull String getAuthor() {
        return "Synify";
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getPluginMeta().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        if (params.equalsIgnoreCase("pouches_total")) return String.valueOf(plugin.pouches().all().size());
        if (player == null) return "";
        var u = player.getUniqueId();
        if (params.equalsIgnoreCase("virtual_total")) return String.valueOf(plugin.data().virtualTotal(u));
        if (params.equalsIgnoreCase("opened_total")) return String.valueOf(plugin.data().openedTotal(u));
        if (params.toLowerCase().startsWith("virtual_")) return String.valueOf(plugin.data().virtual(u, params.substring(8).toLowerCase()));
        if (params.toLowerCase().startsWith("opened_")) return String.valueOf(plugin.data().opened(u, params.substring(7).toLowerCase()));
        return null;
    }
}

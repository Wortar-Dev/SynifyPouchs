package dev.synify.pouchs;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public final class Prompts implements Listener {
    private record Entry(Consumer<String> ok, Runnable cancel) {
    }

    private final SynifyPouchs plugin;
    private final Map<UUID, Entry> map = new ConcurrentHashMap<>();

    public Prompts(SynifyPouchs plugin) {
        this.plugin = plugin;
    }

    public void ask(Player p, String text, Consumer<String> ok, Runnable cancel) {
        p.closeInventory();
        map.put(p.getUniqueId(), new Entry(ok, cancel));
        plugin.sendRaw(p, text);
        plugin.send(p, "prompt-hint");
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncChatEvent e) {
        Entry en = map.remove(e.getPlayer().getUniqueId());
        if (en == null) return;
        e.setCancelled(true);
        String text = PlainTextComponentSerializer.plainText().serialize(e.message());
        Player p = e.getPlayer();
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (text.equalsIgnoreCase("cancel")) {
                plugin.send(p, "prompt-cancelled");
                if (en.cancel() != null) en.cancel().run();
            } else {
                en.ok().accept(text);
            }
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        map.remove(e.getPlayer().getUniqueId());
    }
}

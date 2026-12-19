package dev.synify.pouchs;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.time.Duration;
import java.util.Locale;

public final class TitleFx {
    private TitleFx() {
    }

    public static void countUp(SynifyPouchs plugin, Player player, double amount, String colorA, String colorB, String label) {
        int steps = 14;
        double target = amount;
        Title.Times times = Title.Times.times(Duration.ofMillis(50), Duration.ofMillis(400), Duration.ofMillis(300));
        new BukkitRunnable() {
            int i = 0;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    cancel();
                    return;
                }
                double eased = i >= steps ? 1.0 : 1 - Math.pow(1 - (double) i / steps, 3);
                double cur = target * eased;
                String amountText = Text.fmt(cur);
                boolean done = i >= steps;
                String deco = done ? "<bold>" : "";
                String decoEnd = done ? "</bold>" : "";
                Component main = Text.parse("<gradient:" + colorA + ":" + colorB + ">" + deco + "+" + amountText + decoEnd + "</gradient>");
                Component sub = Text.parse("<gray>" + label + "</gray>");
                player.showTitle(Title.title(main, sub, times));
                float pitch = (float) Math.min(2f, 0.9f + (i / (double) steps) * 0.8f);
                player.playSound(player.getLocation(), done ? "entity.player.levelup" : "ui.button.click", done ? 0.8f : 0.35f, pitch);
                i++;
                if (i > steps) cancel();
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    public static String[] colors(Reward.Type type) {
        return switch (type) {
            case MONEY -> new String[]{"#f6d365", "#fda085"};
            case POINTS -> new String[]{"#84fab0", "#8fd3f4"};
            case CURRENCY -> new String[]{"#fbc2eb", "#a6c1ee"};
            default -> new String[]{"#a18cd1", "#fbc2eb"};
        };
    }

    public static String label(Reward r) {
        return switch (r.type) {
            case MONEY -> "Money";
            case POINTS -> "Points";
            case CURRENCY -> cap(r.value);
            default -> "Reward";
        };
    }

    private static String cap(String s) {
        if (s == null || s.isBlank()) return "Currency";
        return s.substring(0, 1).toUpperCase(Locale.ROOT) + s.substring(1);
    }
}

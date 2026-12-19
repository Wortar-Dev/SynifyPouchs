package dev.synify.pouchs;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;

public final class Animations {
    public enum Engine {ROULETTE, VERTICAL, REVEAL, RING, PULSE, CASCADE, SHUFFLE, INSTANT}

    public enum Order {RANDOM, SPIRAL, ROWS, ROWS_REVERSE, COLUMNS, CONVERGE, CORNERS, DIAGONAL, EXPAND}

    public record Frame(Consumer<Inventory> apply, int delay, float pitch) {
    }

    public static final class Def {
        public final String id;
        public final Engine engine;
        public Order order = Order.RANDOM;
        public boolean reverse;
        public boolean enabled = true;
        public int steps = 30;
        public int minDelay = 2;
        public int maxDelay = 9;
        public String title = "<gradient:#a18cd1:#fbc2eb><bold>{pouch}</bold></gradient>";
        public String tickSound = "block.note_block.hat";
        public String winSound = "entity.player.levelup";
        public List<String> panes;

        Def(String id, Engine engine, String... panes) {
            this.id = id;
            this.engine = engine;
            this.panes = new ArrayList<>(List.of(panes));
        }

        Def steps(int s) {
            steps = s;
            return this;
        }

        Def delay(int a, int b) {
            minDelay = a;
            maxDelay = b;
            return this;
        }

        Def order(Order o) {
            order = o;
            return this;
        }

        Def rev() {
            reverse = true;
            return this;
        }

        Def title(String c1, String c2) {
            title = "<gradient:" + c1 + ":" + c2 + "><bold>{pouch}</bold></gradient>";
            return this;
        }

        public Material icon() {
            Material m = panes.isEmpty() ? null : Material.matchMaterial(panes.get(0));
            return m == null ? Material.GLASS_PANE : m;
        }
    }

    private static String[] pal(String... colors) {
        String[] out = new String[colors.length];
        for (int i = 0; i < colors.length; i++) out[i] = colors[i] + "_STAINED_GLASS_PANE";
        return out;
    }

    private static List<Def> defaults() {
        String[] purple = pal("PURPLE", "MAGENTA");
        String[] gold = pal("YELLOW", "ORANGE");
        String[] ice = pal("LIGHT_BLUE", "CYAN", "WHITE");
        String[] neon = pal("LIME", "CYAN", "MAGENTA");
        String[] fire = pal("RED", "ORANGE", "YELLOW");
        String[] ocean = pal("BLUE", "CYAN", "LIGHT_BLUE");
        String[] rain = pal("RED", "ORANGE", "YELLOW", "LIME", "GREEN", "CYAN", "LIGHT_BLUE", "BLUE", "PURPLE", "MAGENTA", "PINK");
        List<Def> l = new ArrayList<>();
        l.add(new Def("roulette_classic", Engine.ROULETTE, purple).steps(30).delay(2, 9));
        l.add(new Def("roulette_fast", Engine.ROULETTE, ice).steps(22).delay(1, 6).title("#4facfe", "#00f2fe"));
        l.add(new Def("roulette_slow", Engine.ROULETTE, gold).steps(40).delay(3, 12).title("#f6d365", "#fda085"));
        l.add(new Def("roulette_reverse", Engine.ROULETTE, neon).steps(30).delay(2, 9).rev().title("#84fab0", "#8fd3f4"));
        l.add(new Def("roulette_gold", Engine.ROULETTE, gold).steps(34).delay(2, 10).title("#f7971e", "#ffd200"));
        l.add(new Def("roulette_ice", Engine.ROULETTE, ice).steps(32).delay(2, 9).rev().title("#e0eafc", "#cfdef3"));
        l.add(new Def("roulette_fire", Engine.ROULETTE, fire).steps(36).delay(2, 11).title("#f12711", "#f5af19"));
        l.add(new Def("vertical_drop", Engine.VERTICAL, purple).steps(30).delay(2, 9));
        l.add(new Def("vertical_rise", Engine.VERTICAL, ocean).steps(30).delay(2, 9).rev().title("#2193b0", "#6dd5ed"));
        l.add(new Def("vertical_fast", Engine.VERTICAL, neon).steps(22).delay(1, 6).title("#11998e", "#38ef7d"));
        l.add(new Def("reveal_random", Engine.REVEAL, purple).delay(2, 7));
        l.add(new Def("reveal_spiral", Engine.REVEAL, gold).order(Order.SPIRAL).delay(2, 8).title("#f6d365", "#fda085"));
        l.add(new Def("reveal_rows", Engine.REVEAL, ice).order(Order.ROWS).delay(2, 7));
        l.add(new Def("reveal_rows_reverse", Engine.REVEAL, ice).order(Order.ROWS_REVERSE).delay(2, 7));
        l.add(new Def("reveal_columns", Engine.REVEAL, neon).order(Order.COLUMNS).delay(2, 7));
        l.add(new Def("reveal_converge", Engine.REVEAL, fire).order(Order.CONVERGE).delay(2, 8));
        l.add(new Def("reveal_corners", Engine.REVEAL, ocean).order(Order.CORNERS).delay(2, 8));
        l.add(new Def("reveal_diagonal", Engine.REVEAL, purple).order(Order.DIAGONAL).delay(2, 7));
        l.add(new Def("reveal_expand", Engine.REVEAL, rain).order(Order.EXPAND).delay(2, 8));
        l.add(new Def("ring_classic", Engine.RING, purple).steps(28).delay(2, 9));
        l.add(new Def("ring_fast", Engine.RING, ice).steps(22).delay(1, 6));
        l.add(new Def("ring_reverse", Engine.RING, gold).steps(28).delay(2, 9).rev());
        l.add(new Def("ring_neon", Engine.RING, neon).steps(32).delay(2, 10).title("#84fab0", "#8fd3f4"));
        l.add(new Def("pulse_calm", Engine.PULSE, ocean).steps(26).delay(3, 10));
        l.add(new Def("pulse_rapid", Engine.PULSE, neon).steps(30).delay(1, 6));
        l.add(new Def("pulse_fire", Engine.PULSE, fire).steps(28).delay(2, 9).title("#f12711", "#f5af19"));
        l.add(new Def("pulse_ocean", Engine.PULSE, ice).steps(28).delay(2, 9));
        l.add(new Def("cascade_down", Engine.CASCADE, purple).steps(26).delay(2, 9));
        l.add(new Def("cascade_up", Engine.CASCADE, ocean).steps(26).delay(2, 9).rev());
        l.add(new Def("shuffle_slots", Engine.SHUFFLE, gold).steps(34).delay(2, 9));
        l.add(new Def("shuffle_fast", Engine.SHUFFLE, neon).steps(24).delay(1, 6));
        l.add(new Def("rainbow_burst", Engine.PULSE, rain).steps(34).delay(1, 7).title("#ff0844", "#ffb199"));
        l.add(new Def("rainbow_slow", Engine.PULSE, rain).steps(28).delay(3, 11).title("#a18cd1", "#fbc2eb"));
        l.add(new Def("instant_open", Engine.INSTANT, purple).delay(10, 10));
        return l;
    }

    public static Map<String, Def> load(SynifyPouchs plugin) {
        File f = new File(plugin.getDataFolder(), "animations.yml");
        YamlConfiguration y = YamlConfiguration.loadConfiguration(f);
        Map<String, Def> out = new LinkedHashMap<>();
        List<Def> all = defaults();
        for (Def d : all) {
            String p = d.id + ".";
            def(y, p + "enabled", d.enabled);
            def(y, p + "engine", d.engine.name());
            def(y, p + "title", d.title);
            def(y, p + "steps", d.steps);
            def(y, p + "min-delay", d.minDelay);
            def(y, p + "max-delay", d.maxDelay);
            def(y, p + "reverse", d.reverse);
            def(y, p + "order", d.order.name());
            def(y, p + "tick-sound", d.tickSound);
            def(y, p + "win-sound", d.winSound);
            def(y, p + "panes", d.panes);
        }
        for (String key : y.getKeys(false)) {
            ConfigurationSection s = y.getConfigurationSection(key);
            if (s == null) continue;
            Def d = all.stream().filter(x -> x.id.equals(key)).findFirst().orElse(null);
            if (d == null) {
                try {
                    d = new Def(key, Engine.valueOf(s.getString("engine", "ROULETTE").toUpperCase(Locale.ROOT)), "PURPLE_STAINED_GLASS_PANE");
                } catch (IllegalArgumentException e) {
                    continue;
                }
            }
            d.enabled = s.getBoolean("enabled", true);
            d.title = s.getString("title", d.title);
            d.steps = Math.max(5, s.getInt("steps", d.steps));
            d.minDelay = Math.max(1, s.getInt("min-delay", d.minDelay));
            d.maxDelay = Math.max(d.minDelay, s.getInt("max-delay", d.maxDelay));
            d.reverse = s.getBoolean("reverse", d.reverse);
            try {
                d.order = Order.valueOf(s.getString("order", d.order.name()).toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
            }
            d.tickSound = s.getString("tick-sound", d.tickSound);
            d.winSound = s.getString("win-sound", d.winSound);
            List<String> panes = s.getStringList("panes");
            if (!panes.isEmpty()) d.panes = panes;
            if (d.enabled) out.put(d.id, d);
        }
        try {
            plugin.getDataFolder().mkdirs();
            y.save(f);
        } catch (IOException e) {
            plugin.getLogger().warning("Could not save animations.yml");
        }
        return out;
    }

    private static void def(YamlConfiguration y, String k, Object v) {
        if (!y.contains(k)) y.set(k, v);
    }

    public static int size(Def d) {
        return d.engine == Engine.VERTICAL ? 54 : 27;
    }

    private static final class Ctx {
        final Def d;
        final List<ItemStack> pool;
        final ItemStack prize;
        final List<ItemStack> panes = new ArrayList<>();
        final Random rnd = ThreadLocalRandom.current();

        Ctx(Def d, List<ItemStack> pool, ItemStack prize) {
            this.d = d;
            this.pool = pool;
            this.prize = prize;
            for (String s : d.panes) {
                Material m = Material.matchMaterial(s);
                panes.add(pane(m == null ? Material.GRAY_STAINED_GLASS_PANE : m));
            }
            if (panes.isEmpty()) panes.add(pane(Material.GRAY_STAINED_GLASS_PANE));
        }

        ItemStack rand() {
            return pool.get(rnd.nextInt(pool.size())).clone();
        }

        ItemStack paneAt(int i) {
            return panes.get(Math.floorMod(i, panes.size())).clone();
        }

        void fill(Inventory inv) {
            for (int i = 0; i < inv.getSize(); i++) inv.setItem(i, paneAt(i));
        }
    }

    public static ItemStack pane(Material m) {
        ItemStack s = new ItemStack(m);
        ItemMeta mm = s.getItemMeta();
        mm.displayName(Component.text(" "));
        mm.setHideTooltip(true);
        s.setItemMeta(mm);
        return s;
    }

    private static int delay(Def d, int i, int n) {
        double t = n <= 0 ? 1 : (double) i / n;
        return Math.max(1, d.minDelay + (int) Math.round((d.maxDelay - d.minDelay) * t * t * t));
    }

    private static float pitch(int i, int n) {
        return 0.8f + 0.9f * (n <= 0 ? 1f : (float) i / n);
    }

    public static List<Frame> frames(Def d, List<ItemStack> pool, ItemStack prize) {
        Ctx c = new Ctx(d, pool, prize);
        return switch (d.engine) {
            case ROULETTE -> roulette(c);
            case VERTICAL -> vertical(c);
            case REVEAL -> reveal(c);
            case RING -> ring(c);
            case PULSE -> pulse(c);
            case CASCADE -> cascade(c);
            case SHUFFLE -> shuffle(c);
            case INSTANT -> instant(c);
        };
    }

    private static List<Frame> roulette(Ctx c) {
        List<Frame> out = new ArrayList<>();
        int n = c.d.steps;
        List<ItemStack> strip = new ArrayList<>();
        for (int i = 0; i < n + 9; i++) strip.add(c.rand());
        strip.set(n + 4, c.prize.clone());
        for (int i = 0; i <= n; i++) {
            final int f = i;
            out.add(new Frame(inv -> {
                if (f == 0) {
                    for (int s = 0; s < 27; s++) if (s < 9 || s > 17) inv.setItem(s, c.paneAt(s));
                    inv.setItem(4, pane(Material.HOPPER));
                    inv.setItem(22, pane(Material.HOPPER));
                }
                for (int k = 0; k < 9; k++) inv.setItem(c.d.reverse ? 17 - k : 9 + k, strip.get(f + k).clone());
            }, delay(c.d, i, n), pitch(i, n)));
        }
        return out;
    }

    private static List<Frame> vertical(Ctx c) {
        List<Frame> out = new ArrayList<>();
        int n = c.d.steps;
        List<ItemStack> strip = new ArrayList<>();
        for (int i = 0; i < n + 6; i++) strip.add(c.rand());
        strip.set(n + 2, c.prize.clone());
        int prizeRow = c.d.reverse ? 3 : 2;
        for (int i = 0; i <= n; i++) {
            final int f = i;
            out.add(new Frame(inv -> {
                if (f == 0) {
                    for (int s = 0; s < 54; s++) if (s % 9 != 4) inv.setItem(s, c.paneAt(s));
                    inv.setItem(prizeRow * 9 + 3, pane(Material.ARROW));
                    inv.setItem(prizeRow * 9 + 5, pane(Material.ARROW));
                }
                for (int k = 0; k < 6; k++) {
                    int row = c.d.reverse ? 5 - k : k;
                    inv.setItem(4 + 9 * row, strip.get(f + k).clone());
                }
            }, delay(c.d, i, n), pitch(i, n)));
        }
        return out;
    }

    private static int cornerDist(int s) {
        int r = s / 9;
        int col = s % 9;
        return Math.min(Math.min(r + col, r + 8 - col), Math.min(2 - r + col, 2 - r + 8 - col));
    }

    private static List<Integer> revealOrder(Order o) {
        List<Integer> l = new ArrayList<>();
        for (int i = 0; i < 27; i++) l.add(i);
        switch (o) {
            case RANDOM -> Collections.shuffle(l);
            case SPIRAL -> l = new ArrayList<>(List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 17, 26, 25, 24, 23, 22, 21, 20, 19, 18, 9, 10, 11, 12, 13, 14, 15, 16));
            case ROWS -> {
            }
            case ROWS_REVERSE -> Collections.reverse(l);
            case COLUMNS -> l.sort(Comparator.<Integer>comparingInt(s -> s % 9).thenComparingInt(s -> s / 9));
            case CONVERGE -> l.sort(Comparator.<Integer>comparingInt(s -> -Math.abs(s % 9 - 4)).thenComparingInt(s -> s / 9));
            case CORNERS -> l.sort(Comparator.comparingInt(Animations::cornerDist));
            case DIAGONAL -> l.sort(Comparator.comparingInt(s -> s / 9 + s % 9));
            case EXPAND -> l.sort(Comparator.comparingInt(s -> Math.abs(s % 9 - 4) + Math.abs(s / 9 - 1) * 2));
        }
        l.remove(Integer.valueOf(13));
        l.add(13);
        return l;
    }

    private static List<Frame> reveal(Ctx c) {
        List<Frame> out = new ArrayList<>();
        List<Integer> order = revealOrder(c.d.order);
        int n = order.size();
        for (int i = 0; i < n; i++) {
            final int f = i;
            out.add(new Frame(inv -> {
                if (f == 0) c.fill(inv);
                inv.setItem(order.get(f), f == n - 1 ? c.prize.clone() : c.rand());
            }, delay(c.d, i, n - 1), pitch(i, n - 1)));
        }
        return out;
    }

    private static List<Frame> ring(Ctx c) {
        List<Frame> out = new ArrayList<>();
        int[] ring = {3, 4, 5, 14, 23, 22, 21, 12};
        ItemStack[] base = new ItemStack[8];
        for (int i = 0; i < 8; i++) base[i] = c.rand();
        ItemStack hi = pane(Material.LIME_STAINED_GLASS_PANE);
        int n = c.d.steps;
        for (int i = 0; i <= n; i++) {
            final int f = i;
            int pos = c.d.reverse ? Math.floorMod(-i, 8) : i % 8;
            out.add(new Frame(inv -> {
                if (f == 0) {
                    c.fill(inv);
                    inv.setItem(13, pane(Material.ENDER_EYE));
                }
                for (int k = 0; k < 8; k++) inv.setItem(ring[k], k == pos ? hi.clone() : base[k].clone());
            }, delay(c.d, i, n), pitch(i, n)));
        }
        out.add(new Frame(inv -> {
            c.fill(inv);
            inv.setItem(13, c.prize.clone());
        }, 1, 1.9f));
        return out;
    }

    private static List<Frame> pulse(Ctx c) {
        List<Frame> out = new ArrayList<>();
        int n = c.d.steps;
        for (int i = 0; i <= n; i++) {
            final int f = i;
            out.add(new Frame(inv -> {
                for (int s = 0; s < 27; s++) if (s != 13) inv.setItem(s, f == n ? c.paneAt(0) : c.paneAt(f + s));
                inv.setItem(13, f == n ? c.prize.clone() : c.rand());
            }, delay(c.d, i, n), pitch(i, n)));
        }
        return out;
    }

    private static List<Frame> cascade(Ctx c) {
        List<Frame> out = new ArrayList<>();
        int n = c.d.steps;
        List<ItemStack[]> rows = new ArrayList<>();
        for (int i = 0; i < n + 3; i++) {
            ItemStack[] row = new ItemStack[9];
            for (int k = 0; k < 9; k++) row[k] = c.rand();
            rows.add(row);
        }
        for (int i = 0; i <= n; i++) {
            final int f = i;
            out.add(new Frame(inv -> {
                for (int r = 0; r < 3; r++) {
                    int idx = c.d.reverse ? f + r : f + (2 - r);
                    for (int k = 0; k < 9; k++) inv.setItem(r * 9 + k, rows.get(idx)[k].clone());
                }
                if (f == n) inv.setItem(13, c.prize.clone());
            }, delay(c.d, i, n), pitch(i, n)));
        }
        return out;
    }

    private static List<Frame> shuffle(Ctx c) {
        List<Frame> out = new ArrayList<>();
        int n = c.d.steps;
        int[] slots = {11, 12, 13, 14, 15};
        int[] stop = {(int) (n * 0.5), (int) (n * 0.75), n, (int) (n * 0.88), (int) (n * 0.6)};
        ItemStack[] fixed = new ItemStack[5];
        for (int i = 0; i < 5; i++) fixed[i] = c.rand();
        for (int i = 0; i <= n; i++) {
            final int f = i;
            out.add(new Frame(inv -> {
                if (f == 0) c.fill(inv);
                for (int k = 0; k < 5; k++) {
                    ItemStack it;
                    if (slots[k] == 13) it = f >= n ? c.prize.clone() : c.rand();
                    else it = f >= stop[k] ? fixed[k].clone() : c.rand();
                    inv.setItem(slots[k], it);
                }
            }, delay(c.d, i, n), pitch(i, n)));
        }
        return out;
    }

    private static List<Frame> instant(Ctx c) {
        List<Frame> out = new ArrayList<>();
        out.add(new Frame(inv -> {
            c.fill(inv);
            inv.setItem(13, c.prize.clone());
        }, 10, 1.5f));
        return out;
    }
}

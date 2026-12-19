package dev.synify.pouchs;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import java.util.Map;

public final class Text {
    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static final Map<Character, String> CODES = Map.ofEntries(
            Map.entry('0', "black"), Map.entry('1', "dark_blue"), Map.entry('2', "dark_green"), Map.entry('3', "dark_aqua"),
            Map.entry('4', "dark_red"), Map.entry('5', "dark_purple"), Map.entry('6', "gold"), Map.entry('7', "gray"),
            Map.entry('8', "dark_gray"), Map.entry('9', "blue"), Map.entry('a', "green"), Map.entry('b', "aqua"),
            Map.entry('c', "red"), Map.entry('d', "light_purple"), Map.entry('e', "yellow"), Map.entry('f', "white"),
            Map.entry('k', "obfuscated"), Map.entry('l', "bold"), Map.entry('m', "strikethrough"), Map.entry('n', "underlined"),
            Map.entry('o', "italic"), Map.entry('r', "reset"));

    private Text() {
    }

    public static String legacy(String s) {
        if (s == null || s.indexOf('&') < 0) return s == null ? "" : s;
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '&' && i + 1 < s.length()) {
                char n = Character.toLowerCase(s.charAt(i + 1));
                if (n == '#' && i + 7 < s.length() + 0 && s.substring(i + 2).matches("(?i)^[0-9a-f]{6}.*")) {
                    b.append("<#").append(s, i + 2, i + 8).append('>');
                    i += 7;
                    continue;
                }
                if (CODES.containsKey(n)) {
                    b.append('<').append(CODES.get(n)).append('>');
                    i++;
                    continue;
                }
            }
            b.append(c);
        }
        return b.toString();
    }

    public static Component parse(String s) {
        if (s == null) return Component.empty();
        return MM.deserialize(legacy(s));
    }

    public static Component parse(Player p, String s) {
        if (s == null) return Component.empty();
        if (p != null && SynifyPouchs.get().papi()) s = me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(p, s);
        return parse(s);
    }

    public static Component item(String s) {
        return parse(s).decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
    }

    public static String r(String s, Object... kv) {
        if (s == null) return "";
        for (int i = 0; i + 1 < kv.length; i += 2) s = s.replace("{" + kv[i] + "}", String.valueOf(kv[i + 1]));
        return s;
    }

    public static String fmt(double v) {
        if (v == Math.floor(v) && !Double.isInfinite(v)) return String.valueOf((long) v);
        return String.format(java.util.Locale.US, "%.2f", v);
    }
}

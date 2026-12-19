package dev.synify.pouchs;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import java.lang.reflect.Method;
import java.util.Locale;

public final class Items {
    private Items() {
    }

    public static ItemStack resolve(String spec, int amount) {
        if (spec == null || spec.isBlank()) return null;
        String lower = spec.toLowerCase(Locale.ROOT);
        ItemStack item = null;
        try {
            if (lower.startsWith("saved:")) {
                ItemStack s = SynifyPouchs.get().savedItems().getItemStack(spec.substring(6));
                if (s != null) item = s.clone();
            } else if (lower.startsWith("itemsadder:")) {
                Class<?> cls = Class.forName("dev.lone.itemsadder.api.CustomStack");
                Object stack = cls.getMethod("getInstance", String.class).invoke(null, spec.substring(11));
                if (stack != null) item = (ItemStack) cls.getMethod("getItemStack").invoke(stack);
            } else if (lower.startsWith("oraxen:")) {
                item = builder("io.th0rgal.oraxen.api.OraxenItems", "getItemById", spec.substring(7));
            } else if (lower.startsWith("nexo:")) {
                item = builder("com.nexomc.nexo.api.NexoItems", "itemFromId", spec.substring(5));
            } else if (lower.startsWith("mmoitems:")) {
                String[] parts = spec.substring(9).split(":");
                if (parts.length == 2) {
                    Class<?> mmo = Class.forName("net.Indyuce.mmoitems.MMOItems");
                    Object plugin = mmo.getField("plugin").get(null);
                    item = (ItemStack) plugin.getClass().getMethod("getItem", String.class, String.class).invoke(plugin, parts[0].toUpperCase(Locale.ROOT), parts[1].toUpperCase(Locale.ROOT));
                }
            } else {
                Material m = Material.matchMaterial(spec);
                if (m != null && m.isItem() && !m.isAir()) item = new ItemStack(m);
            }
        } catch (Throwable t) {
            item = null;
        }
        if (item == null) return null;
        item.setAmount(Math.max(1, amount));
        return item;
    }

    private static ItemStack builder(String className, String method, String id) throws Exception {
        Class<?> cls = Class.forName(className);
        Method m = cls.getMethod(method, String.class);
        Object b = m.invoke(null, id);
        if (b == null) return null;
        return (ItemStack) m.getReturnType().getMethod("build").invoke(b);
    }
}

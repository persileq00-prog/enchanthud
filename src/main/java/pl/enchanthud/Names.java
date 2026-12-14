package pl.enchanthud;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.List;
import java.util.Map;

/** Nazwy enchantów: własne, skrócone albo zwykłe z gry. */
public final class Names {
    private Names() {}

    /** Domyślne skróty w trybie kompaktowym. */
    private static final Map<String, String> SHORT = Map.ofEntries(
            Map.entry("protection", "Prot"),
            Map.entry("fire_protection", "Fire Prot"),
            Map.entry("blast_protection", "Blast Prot"),
            Map.entry("projectile_protection", "Proj Prot"),
            Map.entry("feather_falling", "FF"),
            Map.entry("unbreaking", "Unb"),
            Map.entry("mending", "Mend"),
            Map.entry("thorns", "Thorns"),
            Map.entry("respiration", "Resp"),
            Map.entry("aqua_affinity", "Aqua"),
            Map.entry("depth_strider", "Depth"),
            Map.entry("frost_walker", "Frost"),
            Map.entry("soul_speed", "Soul"),
            Map.entry("swift_sneak", "Sneak"),
            Map.entry("binding_curse", "Bind"),
            Map.entry("vanishing_curse", "Vanish"));

    public static String id(Holder<Enchantment> holder) {
        return holder.unwrapKey().map(key -> key.location().toString()).orElse("");
    }

    public static Component line(Holder<Enchantment> holder, int level, Config config) {
        String id = id(holder);
        String custom = config.names.get(id);
        if ((custom == null || custom.isBlank()) && config.compact) {
            custom = SHORT.get(id.substring(id.indexOf(':') + 1));
        }
        if (custom == null || custom.isBlank()) return Enchantment.getFullname(holder, level);

        MutableComponent text = Component.literal(custom);
        if (level != 1 || holder.value().getMaxLevel() != 1) {
            text.append(" ").append(Component.translatable("enchantment.level." + level));
        }
        return text.withStyle(holder.is(EnchantmentTags.CURSE) ? ChatFormatting.RED : ChatFormatting.GRAY);
    }

    /** Wszystkie enchanty znane w bieżącym świecie, posortowane po nazwie. */
    public static List<Holder<Enchantment>> all() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return List.of();
        return mc.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).listElements()
                .<Holder<Enchantment>>map(reference -> reference)
                .sorted((a, b) -> a.value().description().getString()
                        .compareToIgnoreCase(b.value().description().getString()))
                .toList();
    }
}

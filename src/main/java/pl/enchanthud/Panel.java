package pl.enchanthud;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.ArrayList;
import java.util.List;

/** Dane i rysowanie tabelki. */
public record Panel(Component title, List<Row> rows) {
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final int PAD = 5;
    private static final int ICON = 16;
    private static final int GAP = 4;

    public record Row(ItemStack stack, List<Component> lines) {}

    /** Zwraca null, gdy cel nie ma na sobie niczego. */
    public static Panel of(LivingEntity target, Config config) {
        List<Row> rows = new ArrayList<>();
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = target.getItemBySlot(slot);
            if (stack.isEmpty()) continue;

            List<Component> lines = new ArrayList<>();
            for (var entry : stack.getEnchantments().entrySet()) {
                Holder<Enchantment> enchantment = entry.getKey();
                lines.add(Enchantment.getFullname(enchantment, entry.getIntValue()));
            }
            lines.sort((a, b) -> a.getString().compareToIgnoreCase(b.getString()));
            if (lines.isEmpty()) lines.add(Component.literal("brak enchantów"));
            if (config.showDurability && stack.isDamageableItem()) {
                lines.add(durability(stack.getMaxDamage() - stack.getDamageValue(), stack.getMaxDamage()));
            }
            rows.add(new Row(stack, lines));
        }
        return rows.isEmpty() ? null : new Panel(target.getName(), rows);
    }

    /** Ile wytrzymałości zostało: zielony, żółty albo czerwony. */
    private static Component durability(int left, int max) {
        int percent = Math.round(100f * left / max);
        ChatFormatting color = percent > 50 ? ChatFormatting.GREEN
                : percent > 20 ? ChatFormatting.YELLOW : ChatFormatting.RED;
        return Component.literal("Zostało: " + left + "/" + max + " (" + percent + "%)").withStyle(color);
    }

    /** Przykład do ekranu ustawień. */
    public static Panel sample(Config config) {
        return new Panel(Component.literal("Przeciwnik"), List.of(
                sampleRow(config, Items.DIAMOND_HELMET, 300, 363, "Protection IV", "Unbreaking III"),
                sampleRow(config, Items.DIAMOND_CHESTPLATE, 210, 528, "Protection IV", "Thorns III"),
                sampleRow(config, Items.DIAMOND_LEGGINGS, 60, 495, "Blast Protection IV"),
                sampleRow(config, Items.DIAMOND_BOOTS, 400, 429, "Feather Falling IV", "Depth Strider III")));
    }

    private static Row sampleRow(Config config, Item item, int left, int max, String... names) {
        List<Component> lines = new ArrayList<>();
        for (String name : names) lines.add(Component.literal(name));
        if (config.showDurability) lines.add(durability(left, max));
        return new Row(new ItemStack(item), lines);
    }

    private int lineHeight(Font font) {
        return font.lineHeight + 1;
    }

    private int rowHeight(Font font, Row row) {
        return Math.max(ICON, row.lines().size() * lineHeight(font)) + GAP;
    }

    public int width() {
        Font font = Minecraft.getInstance().font;
        int width = font.width(title);
        for (Row row : rows) {
            for (Component line : row.lines()) {
                width = Math.max(width, ICON + GAP + font.width(line));
            }
        }
        return width + PAD * 2;
    }

    public int height() {
        Font font = Minecraft.getInstance().font;
        int height = PAD * 2 + lineHeight(font) + 2;
        for (Row row : rows) height += rowHeight(font, row);
        return height;
    }

    public int screenX(Config config, int screenWidth) {
        return Math.round(config.x * Math.max(0, screenWidth - width() * config.scale));
    }

    public int screenY(Config config, int screenHeight) {
        return Math.round(config.y * Math.max(0, screenHeight - height() * config.scale));
    }

    public void draw(GuiGraphics g, Config config) {
        Font font = Minecraft.getInstance().font;
        int width = width();
        int height = height();

        g.pose().pushPose();
        g.pose().translate(screenX(config, g.guiWidth()), screenY(config, g.guiHeight()), 0);
        g.pose().scale(config.scale, config.scale, 1);

        g.fill(0, 0, width, height, 0xB0101010);
        g.drawString(font, title, PAD, PAD, 0xFFFFD75E);
        int y = PAD + lineHeight(font);
        g.fill(PAD, y, width - PAD, y + 1, 0x80FFFFFF);
        y += 2 + GAP / 2;

        for (Row row : rows) {
            g.renderItem(row.stack(), PAD, y);
            int textY = y + (row.lines().size() == 1 ? 4 : 0);
            for (Component line : row.lines()) {
                g.drawString(font, line, PAD + ICON + GAP, textY, 0xFFFFFFFF);
                textY += lineHeight(font);
            }
            y += rowHeight(font, row);
        }
        g.pose().popPose();
    }
}

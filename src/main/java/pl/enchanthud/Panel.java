package pl.enchanthud;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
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
    private static final int LOW_PERCENT = 15;
    private static final int PER_LINE = 3;

    /** low = zbroja prawie zniszczona, ostatnia linia miga. */
    public record Row(ItemStack stack, List<Component> lines, boolean low) {}

    /** Zwraca null, gdy cel nie ma na sobie niczego. */
    public static Panel of(LivingEntity target, Config config) {
        List<Row> rows = new ArrayList<>();
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = target.getItemBySlot(slot);
            if (stack.isEmpty()) continue;

            List<Component> enchants = new ArrayList<>();
            for (var entry : stack.getEnchantments().entrySet()) {
                Holder<Enchantment> enchantment = entry.getKey();
                enchants.add(Names.line(enchantment, entry.getIntValue(), config));
            }
            int max = stack.isDamageableItem() ? stack.getMaxDamage() : 0;
            int left = max > 0 ? max - stack.getDamageValue() : 0;
            rows.add(row(config, stack.copy(), enchants, left, max));
        }
        return rows.isEmpty() ? null : new Panel(target.getName(), rows);
    }

    private static Row row(Config config, ItemStack stack, List<Component> enchants, int left, int max) {
        enchants.sort((a, b) -> a.getString().compareToIgnoreCase(b.getString()));

        List<Component> lines = new ArrayList<>();
        if (enchants.isEmpty()) {
            lines.add(Component.literal("brak enchantów"));
        } else if (config.compact) {
            for (int i = 0; i < enchants.size(); i += PER_LINE) {
                MutableComponent line = Component.empty();
                for (int j = i; j < Math.min(i + PER_LINE, enchants.size()); j++) {
                    if (j > i) line.append(", ");
                    line.append(enchants.get(j));
                }
                lines.add(line);
            }
        } else {
            lines.addAll(enchants);
        }

        boolean low = false;
        if (max > 0) {
            int percent = Math.round(100f * left / max);
            low = config.lowWarning && percent < LOW_PERCENT;
            if (config.showDurability) {
                ChatFormatting color = percent > 50 ? ChatFormatting.GREEN
                        : percent > 20 ? ChatFormatting.YELLOW : ChatFormatting.RED;
                String text = config.compact ? left + "/" + max : "Zostało: " + left + "/" + max + " (" + percent + "%)";
                lines.add(Component.literal(text).withStyle(color));
            }
            if (low) lines.add(Component.literal("! SŁABA ZBROJA !"));
        }
        return new Row(stack, lines, low);
    }

    /** Przykład do ekranów ustawień. */
    public static Panel sample(Config config) {
        return new Panel(Component.literal("Przeciwnik"), List.of(
                sampleRow(config, Items.DIAMOND_HELMET, 300, 363, "protection", "unbreaking"),
                sampleRow(config, Items.DIAMOND_CHESTPLATE, 210, 528, "protection", "thorns"),
                sampleRow(config, Items.DIAMOND_LEGGINGS, 40, 495, "blast_protection"),
                sampleRow(config, Items.DIAMOND_BOOTS, 400, 429, "feather_falling", "depth_strider")));
    }

    private static Row sampleRow(Config config, Item item, int left, int max, String... ids) {
        List<Component> enchants = new ArrayList<>();
        for (Holder<Enchantment> holder : Names.all()) {
            for (String id : ids) {
                if (Names.id(holder).equals("minecraft:" + id)) {
                    enchants.add(Names.line(holder, holder.value().getMaxLevel(), config));
                }
            }
        }
        return row(config, new ItemStack(item), enchants, left, max);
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
        draw(g, config, screenX(config, g.guiWidth()), screenY(config, g.guiHeight()), config.scale);
    }

    public void draw(GuiGraphics g, Config config, int screenX, int screenY, float scale) {
        Font font = Minecraft.getInstance().font;
        int width = width();
        int height = height();
        boolean blink = System.currentTimeMillis() / 400 % 2 == 0;

        g.pose().pushPose();
        g.pose().translate(screenX, screenY, 0);
        g.pose().scale(scale, scale, 1);

        g.fill(0, 0, width, height, config.background());
        g.drawString(font, title, PAD, PAD, 0xFFFFD75E);
        int y = PAD + lineHeight(font);
        g.fill(PAD, y, width - PAD, y + 1, 0x80FFFFFF);
        y += 2 + GAP / 2;

        for (Row row : rows) {
            g.renderItem(row.stack(), PAD, y);
            int textY = y + (row.lines().size() == 1 ? 4 : 0);
            for (int i = 0; i < row.lines().size(); i++) {
                boolean warning = row.low() && i == row.lines().size() - 1;
                int color = warning ? (blink ? 0xFFFF3030 : 0xFFFFFFFF) : 0xFFFFFFFF;
                g.drawString(font, row.lines().get(i), PAD + ICON + GAP, textY, color);
                textY += lineHeight(font);
            }
            y += rowHeight(font, row);
        }
        g.pose().popPose();
    }
}

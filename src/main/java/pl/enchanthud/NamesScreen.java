package pl.enchanthud;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.List;

/** Własne nazwy enchantów. Puste pole = nazwa domyślna. */
public class NamesScreen extends HudScreen {
    private static final int ROW = 22;
    private static final int TOP = 40;
    private int page;

    public NamesScreen(Config config, Screen parent) {
        super("Nazwy enchantów", config, parent);
    }

    private int perPage() {
        return Math.max(1, (height - TOP - 36) / ROW);
    }

    private List<Holder<Enchantment>> visible() {
        List<Holder<Enchantment>> all = Names.all();
        int from = Math.min(page * perPage(), all.size());
        return all.subList(from, Math.min(from + perPage(), all.size()));
    }

    @Override
    protected void init() {
        int pages = Math.max(1, (Names.all().size() + perPage() - 1) / perPage());
        page = Math.min(page, pages - 1);

        List<Holder<Enchantment>> shown = visible();
        for (int i = 0; i < shown.size(); i++) {
            String id = Names.id(shown.get(i));
            EditBox box = new EditBox(font, width / 2 + 4, TOP + i * ROW, 140, 18, shown.get(i).value().description());
            box.setMaxLength(24);
            box.setValue(config.names.getOrDefault(id, ""));
            box.setResponder(text -> {
                if (text.isBlank()) config.names.remove(id);
                else config.names.put(id, text);
            });
            addRenderableWidget(box);
        }

        addRenderableWidget(Button.builder(Component.literal("< Poprzednie"), b -> {
            page = Math.max(0, page - 1);
            rebuildWidgets();
        }).bounds(width / 2 - 154, height - 28, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Wróć"), b -> onClose())
                .bounds(width / 2 - 50, height - 28, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Następne >"), b -> {
            page = Math.min(pages - 1, page + 1);
            rebuildWidgets();
        }).bounds(width / 2 + 54, height - 28, 100, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        g.drawCenteredString(font, "Wpisz, co ma się wyświetlać (puste = domyślnie)", width / 2, 15, 0xFFFFFFFF);
        List<Holder<Enchantment>> shown = visible();
        for (int i = 0; i < shown.size(); i++) {
            Component name = shown.get(i).value().description();
            g.drawString(font, name, width / 2 - 4 - font.width(name), TOP + i * ROW + 5, 0xFFFFFFFF);
        }
    }
}

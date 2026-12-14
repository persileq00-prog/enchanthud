package pl.enchanthud;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class OptionsScreen extends HudScreen {
    public OptionsScreen(Config config, Screen parent) {
        super("Opcje", config, parent);
    }

    @Override
    protected void init() {
        toggle(0, "Mod", () -> config.enabled, () -> config.enabled = !config.enabled);
        toggle(1, "Wytrzymałość", () -> config.showDurability, () -> config.showDurability = !config.showDurability);
        toggle(2, "Tryb kompaktowy", () -> config.compact, () -> config.compact = !config.compact);
        toggle(3, "Ostrzeżenie o zbroi", () -> config.lowWarning, () -> config.lowWarning = !config.lowWarning);
        cycle(4, () -> "Cele: " + (config.playersOnly ? "gracze" : "gracze i moby"),
                () -> config.playersOnly = !config.playersOnly);
        cycle(5, () -> "Podtrzymanie: " + config.linger + " s", () -> config.linger = (config.linger + 1) % 6);
        addRenderableWidget(Button.builder(Component.literal("Wróć"), b -> onClose())
                .bounds(width / 2 - 100, height - 28, 200, 20).build());
    }

    private void toggle(int index, String name, BooleanSupplier value, Runnable change) {
        cycle(index, () -> name + ": " + (value.getAsBoolean() ? "TAK" : "NIE"), change);
    }

    private void cycle(int index, Supplier<String> label, Runnable change) {
        int x = width / 2 + (index % 2 == 0 ? -154 : 4);
        int y = 40 + index / 2 * 24;
        addRenderableWidget(Button.builder(Component.literal(label.get()), b -> {
            change.run();
            b.setMessage(Component.literal(label.get()));
        }).bounds(x, y, 150, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        g.drawCenteredString(font, title, width / 2, 15, 0xFFFFFFFF);
    }
}

package pl.enchanthud;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.IntConsumer;

/** Kolor i przezroczystość tła, z podglądem po prawej. */
public class LookScreen extends HudScreen {
    private Panel preview;

    public LookScreen(Config config, Screen parent) {
        super("Wygląd tła", config, parent);
    }

    @Override
    protected void init() {
        preview = Panel.sample(config);
        slider(0, "Czerwony", config.bgRed, 255, v -> config.bgRed = v);
        slider(1, "Zielony", config.bgGreen, 255, v -> config.bgGreen = v);
        slider(2, "Niebieski", config.bgBlue, 255, v -> config.bgBlue = v);
        slider(3, "Krycie (%)", config.bgOpacity, 100, v -> config.bgOpacity = v);
        addRenderableWidget(Button.builder(Component.literal("Domyślne"), b -> {
            Config fresh = new Config();
            config.bgRed = fresh.bgRed;
            config.bgGreen = fresh.bgGreen;
            config.bgBlue = fresh.bgBlue;
            config.bgOpacity = fresh.bgOpacity;
            rebuildWidgets();
        }).bounds(10, 136, 150, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Wróć"), b -> onClose())
                .bounds(10, height - 28, 150, 20).build());
    }

    private void slider(int index, String name, int start, int max, IntConsumer setter) {
        addRenderableWidget(new AbstractSliderButton(10, 40 + index * 24, 150, 20,
                Component.literal(name + ": " + start), (double) start / max) {
            @Override
            protected void updateMessage() {
                setMessage(Component.literal(name + ": " + (int) Math.round(value * max)));
            }

            @Override
            protected void applyValue() {
                setter.accept((int) Math.round(value * max));
            }
        });
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        g.drawCenteredString(font, title, width / 2, 15, 0xFFFFFFFF);
        float scale = Math.min(1.0f, Math.min((width - 180f) / preview.width(), (height - 50f) / preview.height()));
        preview.draw(g, config, 170, 40, scale);
    }
}

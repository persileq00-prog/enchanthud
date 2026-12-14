package pl.enchanthud;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Główny ekran: przeciąganie tabelki myszką, scroll zmienia rozmiar. */
public class ConfigScreen extends HudScreen {
    private Panel preview;
    private boolean dragging;
    private double grabX;
    private double grabY;

    public ConfigScreen(Config config) {
        super("Enchant HUD", config, null);
    }

    @Override
    protected void init() {
        preview = Panel.sample(config);
        int left = width / 2 - 122;
        int right = width / 2 + 2;

        addRenderableWidget(Button.builder(Component.literal("Mniejsze (-)"), b -> resize(-0.1f))
                .bounds(left, height - 94, 120, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Większe (+)"), b -> resize(0.1f))
                .bounds(right, height - 94, 120, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Opcje..."),
                        b -> minecraft.setScreen(new OptionsScreen(config, this)))
                .bounds(left, height - 72, 120, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Wygląd..."),
                        b -> minecraft.setScreen(new LookScreen(config, this)))
                .bounds(right, height - 72, 120, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Nazwy enchantów..."),
                        b -> minecraft.setScreen(new NamesScreen(config, this)))
                .bounds(left, height - 50, 120, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Reset pozycji"), b -> {
            Config fresh = new Config();
            config.x = fresh.x;
            config.y = fresh.y;
            config.scale = fresh.scale;
        }).bounds(right, height - 50, 120, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Gotowe"), b -> onClose())
                .bounds(width / 2 - 60, height - 26, 120, 20).build());
    }

    private void resize(float change) {
        config.scale = clamp(config.scale + change, 0.5f, 2.0f);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        g.drawCenteredString(font, "Przeciągnij tabelkę myszką. Scroll = rozmiar.", width / 2, 10, 0xFFFFFFFF);
        g.drawCenteredString(font, "Rozmiar: " + Math.round(config.scale * 100) + "%", width / 2, 22, 0xFFFFFFFF);
        preview.draw(g, config);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Przyciski mają pierwszeństwo, gdyby tabelka na nie zachodziła.
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        int px = preview.screenX(config, width);
        int py = preview.screenY(config, height);
        if (button == 0
                && mouseX >= px && mouseX <= px + preview.width() * config.scale
                && mouseY >= py && mouseY <= py + preview.height() * config.scale) {
            dragging = true;
            grabX = mouseX - px;
            grabY = mouseY - py;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (!dragging) return super.mouseDragged(mouseX, mouseY, button, dx, dy);
        float freeX = width - preview.width() * config.scale;
        float freeY = height - preview.height() * config.scale;
        if (freeX > 0) config.x = clamp((float) (mouseX - grabX) / freeX, 0, 1);
        if (freeY > 0) config.y = clamp((float) (mouseY - grabY) / freeY, 0, 1);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        resize((float) scrollY * 0.1f);
        return true;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}

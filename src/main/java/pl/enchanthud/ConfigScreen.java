package pl.enchanthud;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Przeciąganie tabelki myszką, scroll zmienia rozmiar. */
public class ConfigScreen extends Screen {
    private final Config config;
    private final Panel preview = Panel.sample();
    private boolean dragging;
    private double grabX;
    private double grabY;

    public ConfigScreen(Config config) {
        super(Component.literal("Enchant HUD"));
        this.config = config;
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        addRenderableWidget(Button.builder(targetsLabel(), b -> {
            config.playersOnly = !config.playersOnly;
            b.setMessage(targetsLabel());
        }).bounds(x, height - 76, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Reset pozycji"), b -> {
            Config fresh = new Config();
            config.x = fresh.x;
            config.y = fresh.y;
            config.scale = fresh.scale;
        }).bounds(x, height - 52, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Gotowe"), b -> onClose())
                .bounds(x, height - 28, 200, 20).build());
    }

    private Component targetsLabel() {
        return Component.literal("Cele: " + (config.playersOnly ? "tylko gracze" : "gracze i moby"));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0x60000000);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        g.drawCenteredString(font, "Przeciągnij tabelkę myszką. Scroll = rozmiar.", width / 2, 10, 0xFFFFFFFF);
        preview.draw(g, config);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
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
        return super.mouseClicked(mouseX, mouseY, button);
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
        config.scale = clamp(config.scale + (float) scrollY * 0.1f, 0.5f, 2.0f);
        return true;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    @Override
    public void onClose() {
        config.save();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

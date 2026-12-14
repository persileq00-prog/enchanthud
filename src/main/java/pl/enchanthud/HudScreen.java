package pl.enchanthud;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Wspólna baza ekranów ustawień. */
public abstract class HudScreen extends Screen {
    protected final Config config;
    private final Screen parent;

    protected HudScreen(String title, Config config, Screen parent) {
        super(Component.literal(title));
        this.config = config;
        this.parent = parent;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0x90000000);
    }

    @Override
    public void onClose() {
        config.save();
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

package pl.enchanthud;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import org.lwjgl.glfw.GLFW;

public class EnchantHudClient implements ClientModInitializer {
    private Panel last;
    private long lastSeen;
    private Object lastLevel;

    @Override
    public void onInitializeClient() {
        Config config = Config.load();

        KeyMapping openConfig = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.enchanthud.config", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, "category.enchanthud"));

        KeyMapping toggle = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.enchanthud.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, "category.enchanthud"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (toggle.consumeClick()) {
                config.enabled = !config.enabled;
                config.save();
                if (mc.player != null) {
                    mc.player.displayClientMessage(Component.literal(
                            "Enchant HUD: " + (config.enabled ? "włączony" : "wyłączony")), true);
                }
            }
            while (openConfig.consumeClick()) {
                if (mc.screen == null) mc.setScreen(new ConfigScreen(config));
            }
        });

        HudRenderCallback.EVENT.register((graphics, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (!config.enabled || mc.level == null) {
                last = null;
                return;
            }
            if (mc.options.hideGui || mc.screen instanceof HudScreen) return;

            LivingEntity target = Targeting.find(mc, config, delta.getGameTimeDeltaPartialTick(true));
            long now = System.currentTimeMillis();
            if (target != null) {
                // Zapamiętujemy kopię danych, więc po zjechaniu celownikiem nic się już nie aktualizuje.
                last = Panel.of(target, config);
                lastSeen = now;
                lastLevel = mc.level;
            } else if (lastLevel != mc.level || now - lastSeen >= config.linger * 1000L) {
                last = null;
            }
            if (last != null) last.draw(graphics, config);
        });
    }
}

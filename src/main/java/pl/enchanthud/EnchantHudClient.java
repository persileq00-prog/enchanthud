package pl.enchanthud;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import org.lwjgl.glfw.GLFW;

public class EnchantHudClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config config = Config.load();

        KeyMapping openConfig = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.enchanthud.config", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, "category.enchanthud"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openConfig.consumeClick()) {
                if (mc.screen == null) mc.setScreen(new ConfigScreen(config));
            }
        });

        HudRenderCallback.EVENT.register((graphics, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.options.hideGui || mc.screen instanceof ConfigScreen) return;

            LivingEntity target = Targeting.find(mc, config, delta.getGameTimeDeltaPartialTick(true));
            if (target == null) return;

            Panel panel = Panel.of(target);
            if (panel != null) panel.draw(graphics, config);
        });
    }
}

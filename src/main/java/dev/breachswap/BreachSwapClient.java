package dev.breachswap;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class BreachSwapClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("breachswap", "main"));
        KeyMapping open = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.breachswap.config", GLFW.GLFW_KEY_B, category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            Detector.endTick(client);
            while (open.consumeClick()) client.setScreen(new ConfigScreen(client.screen));
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("breachswap", "indicator"), Hud::render);
    }
}

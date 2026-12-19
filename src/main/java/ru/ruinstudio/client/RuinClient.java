package ru.ruinstudio.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class RuinClient implements ClientModInitializer {
    private static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        RuinSettings.load();
        RuinHud.register();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.ruinclient.open_menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client == null) return;
            RuinDiagnostics.tick(client);
            if (openMenuKey == null) return;
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new RuinMenuScreen());
                }
            }
        });
    }

    static void applyPreset(MinecraftClient client, String preset) {
        if (client == null || client.options == null) return;
        switch (preset) {
            case "PHONE" -> {
                client.options.getViewDistance().setValue(4);
                client.options.getSimulationDistance().setValue(4);
                client.options.getEntityShadows().setValue(false);
                client.options.getBiomeBlendRadius().setValue(0);
            }
            case "BALANCED" -> {
                client.options.getViewDistance().setValue(8);
                client.options.getSimulationDistance().setValue(6);
                client.options.getEntityShadows().setValue(false);
                client.options.getBiomeBlendRadius().setValue(2);
            }
            case "VANILLA" -> {
                client.options.getViewDistance().setValue(12);
                client.options.getSimulationDistance().setValue(8);
                client.options.getEntityShadows().setValue(true);
                client.options.getBiomeBlendRadius().setValue(5);
            }
            default -> { return; }
        }
        RuinSettings.setString("performance.profile", preset);
        client.options.write();
        if (client.player != null) {
            client.player.sendMessage(Text.literal("RuinClient: profile " + preset + " applied"), true);
        }
    }
}

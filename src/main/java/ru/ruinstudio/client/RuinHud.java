package ru.ruinstudio.client;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

/** Lightweight on-screen diagnostics. No shaders, blur, or expensive render passes. */
public final class RuinHud {
    private static boolean enabled = RuinSettings.getBoolean("hud.enabled", true);
    private static boolean coordinatesEnabled = RuinSettings.getBoolean("hud.coordinates", true);

    private RuinHud() {}

    public static void register() {
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            if (!enabled) return;
            MinecraftClient client = MinecraftClient.getInstance();
            if (client == null || client.player == null || client.textRenderer == null) return;

            int y = 6;
            drawContext.drawTextWithShadow(client.textRenderer,
                    Text.literal("RuinClient  |  FPS " + client.getCurrentFps()),
                    6, y, 0xFF48D9FF);
            y += 12;

            if (coordinatesEnabled) {
                var pos = client.player.getBlockPos();
                String coords = "XYZ " + pos.getX() + " / " + pos.getY() + " / " + pos.getZ();
                drawContext.drawTextWithShadow(client.textRenderer, Text.literal(coords),
                        6, y, 0xFFEAF4FF);
                y += 12;
            }

            if (RuinDiagnostics.isEnabled("movement")) {
                drawContext.drawTextWithShadow(client.textRenderer,
                        Text.literal(String.format(java.util.Locale.ROOT, "MOVE %.2f blocks/s", RuinDiagnostics.horizontalSpeed())),
                        6, y, 0xFFB8F4D3);
                y += 12;
            }
            if (RuinDiagnostics.isEnabled("rotation")) {
                drawContext.drawTextWithShadow(client.textRenderer,
                        Text.literal(String.format(java.util.Locale.ROOT, "ROT dYaw %.1f / dPitch %.1f",
                                RuinDiagnostics.yawDelta(), RuinDiagnostics.pitchDelta())),
                        6, y, 0xFFFFD18A);
            }
        });
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void toggleEnabled() {
        enabled = !enabled;
        RuinSettings.setBoolean("hud.enabled", enabled);
    }

    public static boolean areCoordinatesEnabled() {
        return coordinatesEnabled;
    }

    public static void toggleCoordinates() {
        coordinatesEnabled = !coordinatesEnabled;
        RuinSettings.setBoolean("hud.coordinates", coordinatesEnabled);
    }
}

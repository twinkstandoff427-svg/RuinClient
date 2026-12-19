package ru.ruinstudio.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

/**
 * Lightweight, local-only combat and movement diagnostics.
 * This class observes client state only; it never attacks, aims, sends packets,
 * or automates interaction with other players.
 */
public final class RuinDiagnostics {
    private static long lastSampleNanos;
    private static double lastX, lastY, lastZ;
    private static float lastYaw, lastPitch;
    private static double horizontalSpeed;
    private static float yawDelta, pitchDelta;
    private static boolean initialized;

    private RuinDiagnostics() {}

    public static void tick(MinecraftClient client) {
        if (client == null || client.player == null) {
            initialized = false;
            horizontalSpeed = 0;
            yawDelta = pitchDelta = 0;
            return;
        }

        ClientPlayerEntity player = client.player;
        long now = System.nanoTime();
        double x = player.getX(), y = player.getY(), z = player.getZ();
        float yaw = player.getYaw(), pitch = player.getPitch();

        if (initialized && lastSampleNanos != 0L) {
            double seconds = (now - lastSampleNanos) / 1_000_000_000.0;
            if (seconds > 0.0 && seconds < 1.0) {
                double dx = x - lastX, dz = z - lastZ;
                horizontalSpeed = Math.sqrt(dx * dx + dz * dz) / seconds;
                yawDelta = wrapDegrees(yaw - lastYaw);
                pitchDelta = pitch - lastPitch;
            } else {
                horizontalSpeed = 0;
                yawDelta = pitchDelta = 0;
            }
        } else {
            initialized = true;
        }

        lastX = x; lastY = y; lastZ = z;
        lastYaw = yaw; lastPitch = pitch;
        lastSampleNanos = now;
    }

    private static float wrapDegrees(float value) {
        value %= 360.0f;
        if (value >= 180.0f) value -= 360.0f;
        if (value < -180.0f) value += 360.0f;
        return value;
    }

    public static double horizontalSpeed() { return horizontalSpeed; }
    public static float yawDelta() { return yawDelta; }
    public static float pitchDelta() { return pitchDelta; }
    public static boolean isEnabled(String module) {
        return RuinSettings.getBoolean("diagnostics." + module.toLowerCase(), false);
    }
}

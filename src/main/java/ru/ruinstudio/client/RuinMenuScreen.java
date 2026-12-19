package ru.ruinstudio.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Lightweight ClickGUI using vanilla widgets for low-end devices. */
public final class RuinMenuScreen extends Screen {
    private static final int BG = 0xE9091224;
    private static final int PANEL = 0xF0112038;
    private static final int CYAN = 0xFF48D9FF;
    private static final int BLUE = 0xFF397BFF;
    private static final int MUTED = 0xFF9BB2CC;

    private String category = "HOME";

    public RuinMenuScreen() {
        super(Text.literal("RuinClient"));
    }

    @Override
    protected void init() {
        clearChildren();
        int panelWidth = Math.min(540, Math.max(280, width - 16));
        int left = (width - panelWidth) / 2;
        int top = Math.max(8, (height - 300) / 2);
        int navWidth = Math.min(116, Math.max(88, panelWidth / 4));
        int contentX = left + navWidth + 16;
        int buttonWidth = Math.max(100, panelWidth - navWidth - 28);
        int rowY = top + 64;

        addDrawableChild(nav("OVERVIEW", "HOME", left + 8, top + 55, navWidth - 16));
        addDrawableChild(nav("PERFORMANCE", "PERFORMANCE", left + 8, top + 81, navWidth - 16));
        addDrawableChild(nav("MODULES", "MODULES", left + 8, top + 107, navWidth - 16));
        addDrawableChild(nav("HUD", "HUD", left + 8, top + 133, navWidth - 16));
        addDrawableChild(nav("SETTINGS", "SETTINGS", left + 8, top + 159, navWidth - 16));

        if ("HOME".equals(category)) {
            addDrawableChild(action("PHONE  ·  FPS", contentX, rowY, buttonWidth,
                    () -> RuinClient.applyPreset(client, "PHONE")));
            addDrawableChild(action("BALANCED  ·  DEFAULT", contentX, rowY + 29, buttonWidth,
                    () -> RuinClient.applyPreset(client, "BALANCED")));
            addDrawableChild(action("QUALITY  ·  VANILLA", contentX, rowY + 58, buttonWidth,
                    () -> RuinClient.applyPreset(client, "VANILLA")));
            addDrawableChild(action("OPEN MODULES", contentX, rowY + 87, buttonWidth,
                    () -> { category = "MODULES"; init(); }));
        } else if ("PERFORMANCE".equals(category)) {
            addDrawableChild(action("PHONE  ·  4 chunks / low effects", contentX, rowY, buttonWidth,
                    () -> RuinClient.applyPreset(client, "PHONE")));
            addDrawableChild(action("BALANCED  ·  8 chunks", contentX, rowY + 29, buttonWidth,
                    () -> RuinClient.applyPreset(client, "BALANCED")));
            addDrawableChild(action("QUALITY  ·  12 chunks", contentX, rowY + 58, buttonWidth,
                    () -> RuinClient.applyPreset(client, "VANILLA")));
            addDrawableChild(action("Profiles save to Minecraft options", contentX, rowY + 87, buttonWidth,
                    () -> notifyPlayer("RuinClient: profiles update vanilla video settings.")));
        } else if ("MODULES".equals(category)) {
            addDrawableChild(action("FPS OVERLAY: " + state(RuinHud.isEnabled()), contentX, rowY, buttonWidth,
                    () -> { RuinHud.toggleEnabled(); init(); }));
            addDrawableChild(action("COORDINATES: " + state(RuinHud.areCoordinatesEnabled()),
                    contentX, rowY + 29, buttonWidth, () -> { RuinHud.toggleCoordinates(); init(); }));
            addDrawableChild(action("RIGHT SHIFT CLICKGUI", contentX, rowY + 58, buttonWidth,
                    () -> notifyPlayer("RuinClient: Right Shift opens this screen.")));
            addDrawableChild(action("No shader or extra render pass", contentX, rowY + 87, buttonWidth,
                    () -> notifyPlayer("RuinClient: modules use lightweight vanilla rendering.")));
        } else if ("HUD".equals(category)) {
            addDrawableChild(action("FPS HUD: " + state(RuinHud.isEnabled()), contentX, rowY, buttonWidth,
                    () -> { RuinHud.toggleEnabled(); init(); }));
            addDrawableChild(action("COORDINATES: " + state(RuinHud.areCoordinatesEnabled()),
                    contentX, rowY + 29, buttonWidth, () -> { RuinHud.toggleCoordinates(); init(); }));
            addDrawableChild(action("HUD displays FPS and player position", contentX, rowY + 58, buttonWidth,
                    () -> notifyPlayer("RuinClient HUD: top-left FPS and coordinates.")));
        } else {
            addDrawableChild(action("OPEN MENU: RIGHT SHIFT", contentX, rowY, buttonWidth,
                    () -> notifyPlayer("RuinClient: Right Shift opens this menu.")));
            addDrawableChild(action("PERFORMANCE PROFILE: PHONE", contentX, rowY + 29, buttonWidth,
                    () -> RuinClient.applyPreset(client, "PHONE")));
            addDrawableChild(action("CONFIG: config/ruinclient.properties", contentX, rowY + 58, buttonWidth,
                    () -> notifyPlayer("RuinClient saves HUD preferences in its config file.")));
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("CLOSE"), b -> close())
                .dimensions(left + panelWidth - 92, top + 8, 82, 20).build());
    }

    private static String state(boolean enabled) {
        return enabled ? "ON" : "OFF";
    }

    private void notifyPlayer(String message) {
        MinecraftClient mc = client;
        if (mc != null && mc.player != null) {
            mc.player.sendMessage(Text.literal(message), false);
        }
    }

    private ButtonWidget nav(String label, String id, int x, int y, int w) {
        return ButtonWidget.builder(Text.literal((category.equals(id) ? "› " : "") + label), b -> {
            category = id;
            init();
        }).dimensions(x, y, w, 22).build();
    }

    private ButtonWidget action(String label, int x, int y, int w, Runnable task) {
        return ButtonWidget.builder(Text.literal(label), b -> task.run())
                .dimensions(x, y, w, 23).build();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x99030A15);
        int panelWidth = Math.min(540, Math.max(280, width - 16));
        int left = (width - panelWidth) / 2;
        int top = Math.max(8, (height - 300) / 2);
        int panelHeight = Math.min(300, height - top - 8);
        int navWidth = Math.min(116, Math.max(88, panelWidth / 4));

        context.fill(left, top, left + panelWidth, top + panelHeight, BG);
        context.fill(left, top, left + panelWidth, top + 3, BLUE);
        context.fill(left, top + 3, left + panelWidth, top + 4, CYAN);
        context.fill(left + 8, top + 39, left + navWidth, top + panelHeight - 28, PANEL);
        context.fill(left + navWidth + 8, top + 39, left + panelWidth - 8, top + panelHeight - 28, PANEL);

        context.drawTextWithShadow(textRenderer, "RUIN", left + 12, top + 12, CYAN);
        context.drawTextWithShadow(textRenderer, "CLIENT  /  PREMIUM", left + 48, top + 12, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "1.21.11  ·  FABRIC", left + 12, top + 27, MUTED);
        context.drawTextWithShadow(textRenderer, categoryTitle(), left + navWidth + 18, top + 47, CYAN);

        int footerY = top + panelHeight - 20;
        context.drawTextWithShadow(textRenderer, "TIP  ·  Right Shift opens this menu", left + 12, footerY, MUTED);
        context.drawTextWithShadow(textRenderer, "LOW-OVERHEAD UI", left + panelWidth - 108, footerY, 0xFF76B7FF);
        super.render(context, mouseX, mouseY, delta);
    }

    private String categoryTitle() {
        return switch (category) {
            case "PERFORMANCE" -> "PERFORMANCE PROFILES";
            case "MODULES" -> "CLIENT MODULES";
            case "HUD" -> "HUD & OVERLAY";
            case "SETTINGS" -> "CLIENT SETTINGS";
            default -> "WELCOME BACK";
        };
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}

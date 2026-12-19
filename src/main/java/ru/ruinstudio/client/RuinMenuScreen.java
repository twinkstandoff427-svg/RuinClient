package ru.ruinstudio.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

/** Original lightweight category-based ClickGUI for RuinClient. */
public final class RuinMenuScreen extends Screen {
    private static final int BG = 0xF0080C14;
    private static final int PANEL = 0xF0121928;
    private static final int PANEL_ALT = 0xF0182234;
    private static final int CYAN = 0xFF54E5D2;
    private static final int BLUE = 0xFF48A9FF;
    private static final int WHITE = 0xFFF0F5FF;
    private static final int MUTED = 0xFF8C9BB0;

    private String category = "VISUAL";
    private String selected = "HUD";
    private static final String[] COMBAT_MODULES = {"AURA", "ROTATION", "SHIELD", "CRITICALS", "TOTEM", "CLICK", "MOVEMENT"};
    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;
    private int contentX;
    private int contentWidth;
    private float intro = 0.0f;

    public RuinMenuScreen() {
        super(Text.literal("RuinClient"));
    }

    @Override
    protected void init() {
        clearChildren();
        panelWidth = Math.min(760, Math.max(240, width - 16));
        panelHeight = Math.min(430, Math.max(200, height - 16));
        panelLeft = (width - panelWidth) / 2;
        panelTop = (height - panelHeight) / 2;

        int closeX = panelLeft + panelWidth - 68;
        addDrawableChild(ButtonWidget.builder(Text.literal("×"), b -> close())
                .dimensions(closeX, panelTop + 8, 24, 20).build());

        String[] tabs = width < 650 ? new String[]{"FIGHT", "MOVE", "PLAYER", "VISUAL", "HUD", "CLIENT"} : new String[]{"COMBAT", "MOVEMENT", "PLAYER", "VISUAL", "HUD", "CLIENT"};
        int tabX = panelLeft + 14;
        int tabY = panelTop + 40;
        int tabW = Math.max(42, (panelWidth - 28) / tabs.length);
        for (String tab : tabs) {
            addDrawableChild(ButtonWidget.builder(Text.literal(tab), b -> {
                category = tab;
                selected = defaultModule(tab);
                init();
            }).dimensions(tabX, tabY, tabW - 3, 22).build());
            tabX += tabW;
        }

        int sideWidth = Math.min(Math.max(80, panelWidth / 3), Math.min(190, panelWidth - 150));
        int innerTop = panelTop + 76;
        contentX = panelLeft + sideWidth + 26;
        contentWidth = panelWidth - sideWidth - 40;
        if ("COMBAT".equals(category) || "FIGHT".equals(category)) {
            int moduleY = innerTop;
            for (String module : COMBAT_MODULES) {
                final String id = module;
                addDrawableChild(ButtonWidget.builder(Text.literal(diagnosticLabel(id)),
                        b -> { selected = id; init(); })
                        .dimensions(panelLeft + 14, moduleY, sideWidth - 20, 23).build());
                moduleY += 27;
            }
        } else {
            addDrawableChild(ButtonWidget.builder(Text.literal(moduleLabel("HUD")),
                    b -> { selected = "HUD"; init(); })
                    .dimensions(panelLeft + 14, innerTop, sideWidth - 20, 23).build());
        }

        if ("VISUAL".equals(category) || "HUD".equals(category)) {
            addDrawableChild(ButtonWidget.builder(Text.literal(moduleLabel("COORDINATES")),
                    b -> { selected = "COORDINATES"; init(); })
                    .dimensions(panelLeft + 14, innerTop + 29, sideWidth - 20, 23).build());
        }
        if ("CLIENT".equals(category) || "VISUAL".equals(category)) {
            addDrawableChild(ButtonWidget.builder(Text.literal(moduleLabel("PERFORMANCE")),
                    b -> { selected = "PERFORMANCE"; init(); })
                    .dimensions(panelLeft + 14, innerTop + 58, sideWidth - 20, 23).build());
        }

        if (isCombatModule(selected)) {
            String id = selected;
            addAction(diagnosticLabel(id), innerTop,
                    () -> { RuinSettings.setBoolean("diagnostics." + id.toLowerCase(), !RuinSettings.getBoolean("diagnostics." + id.toLowerCase(), false)); init(); });
            addAction("Mode: local diagnostics only", innerTop + 31,
                    () -> notifyPlayer("RuinClient: diagnostic module; no automated attacks or player targeting."));
            addAction("Status: " + (RuinSettings.getBoolean("diagnostics." + id.toLowerCase(), false) ? "ENABLED" : "DISABLED"), innerTop + 62,
                    () -> notifyPlayer("RuinClient: settings are saved in config/ruinclient.properties."));
        } else if ("HUD".equals(selected)) {
            addAction("Enabled: " + onOff(RuinHud.isEnabled()), innerTop,
                    () -> { RuinHud.toggleEnabled(); init(); });
            addAction("Show coordinates: " + onOff(RuinHud.areCoordinatesEnabled()), innerTop + 31,
                    () -> { RuinHud.toggleCoordinates(); init(); });
            addAction("Reset visual profile", innerTop + 62,
                    () -> notifyPlayer("RuinClient: HUD settings are saved automatically."));
        } else if ("COORDINATES".equals(selected)) {
            addAction("Coordinates: " + onOff(RuinHud.areCoordinatesEnabled()), innerTop,
                    () -> { RuinHud.toggleCoordinates(); init(); });
            addAction("Position display is shown in the top-left HUD", innerTop + 31,
                    () -> notifyPlayer("RuinClient: coordinates module selected."));
        } else if ("PERFORMANCE".equals(selected)) {
            addAction("PHONE  ·  4 chunks", innerTop,
                    () -> RuinClient.applyPreset(client, "PHONE"));
            addAction("BALANCED  ·  8 chunks", innerTop + 31,
                    () -> RuinClient.applyPreset(client, "BALANCED"));
            addAction("VANILLA  ·  12 chunks", innerTop + 62,
                    () -> RuinClient.applyPreset(client, "VANILLA"));
        } else {
            addAction("No built-in module in this category yet", innerTop,
                    () -> notifyPlayer("RuinClient: this category is ready for original modules."));
            addAction("No placeholder combat or automation is enabled", innerTop + 31,
                    () -> notifyPlayer("RuinClient: only implemented features are shown as functional."));
        }
    }

    private void addAction(String label, int y, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run())
                .dimensions(contentX, y, Math.max(90, contentWidth), 24).build());
    }

    private static boolean isCombatModule(String id) {
        for (String module : COMBAT_MODULES) if (module.equals(id)) return true;
        return false;
    }

    private String diagnosticLabel(String id) {
        boolean active = RuinSettings.getBoolean("diagnostics." + id.toLowerCase(), false);
        return (selected.equals(id) ? "› " : "") + id + " DIAGNOSTICS" + (active ? "  [ON]" : "");
    }

    private String moduleLabel(String id) {
        boolean active = switch (id) {
            case "HUD" -> RuinHud.isEnabled();
            case "COORDINATES" -> RuinHud.areCoordinatesEnabled();
            default -> false;
        };
        return (selected.equals(id) ? "› " : "") + id + (active ? "  [ON]" : "");
    }

    private static String defaultModule(String tab) {
        return switch (tab) {
            case "HUD" -> "HUD";
            case "CLIENT", "VISUAL" -> "PERFORMANCE";
            case "COMBAT", "FIGHT" -> "AURA";
            default -> "EMPTY";
        };
    }

    private static String onOff(boolean enabled) {
        return enabled ? "ON" : "OFF";
    }

    private void notifyPlayer(String message) {
        MinecraftClient mc = client;
        if (mc != null && mc.player != null) {
            mc.player.sendMessage(Text.literal(message), false);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xB9000000);
        context.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, BG);
        context.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + 3, BLUE);
        context.fill(panelLeft, panelTop + 3, panelLeft + panelWidth, panelTop + 4, CYAN);
        context.fill(panelLeft + 1, panelTop + 1, panelLeft + panelWidth - 1, panelTop + 34, PANEL_ALT);

        context.drawTextWithShadow(textRenderer, "RUINCLIENT", panelLeft + 14, panelTop + 12, WHITE);
        context.drawTextWithShadow(textRenderer, "1.21.11  /  FABRIC", panelLeft + 105, panelTop + 12, MUTED);
        context.drawTextWithShadow(textRenderer, category, panelLeft + 14, panelTop + 69, CYAN);

        int sideWidth = Math.max(100, Math.min(190, panelWidth / 3));
        int bodyTop = panelTop + 68;
        context.fill(panelLeft + 8, bodyTop, panelLeft + sideWidth, panelTop + panelHeight - 24, PANEL);
        context.fill(panelLeft + sideWidth + 8, bodyTop, panelLeft + panelWidth - 8,
                panelTop + panelHeight - 24, PANEL);
        context.drawTextWithShadow(textRenderer, "MODULES", panelLeft + 14, panelTop + 54, MUTED);
        context.drawTextWithShadow(textRenderer, "SETTINGS  /  " + selected,
                panelLeft + sideWidth + 18, panelTop + 54, CYAN);
        context.drawTextWithShadow(textRenderer, "RuinClient  •  Right Shift to toggle menu",
                panelLeft + 14, panelTop + panelHeight - 16, MUTED);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}

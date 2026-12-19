package ru.ruinstudio.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Custom, touch-friendly RuinClient front screen using vanilla rendering only. */
public final class RuinTitleScreen extends Screen {
    private static final int CYAN = 0xFF53DFFF;
    private static final int BLUE = 0xFF397BFF;
    private static final int MUTED = 0xFF9AB4D0;

    public RuinTitleScreen() {
        super(Text.literal("RuinClient"));
    }

    @Override
    protected void init() {
        clearChildren();
        int buttonWidth = Math.min(280, Math.max(190, width - 32));
        int buttonHeight = 24;
        int x = (width - buttonWidth) / 2;
        int startY = Math.max(88, height / 2 - 8);
        int gap = 29;

        addDrawableChild(ButtonWidget.builder(Text.literal("SINGLEPLAYER"), b ->
                client.setScreen(new SelectWorldScreen(this)))
                .dimensions(x, startY, buttonWidth, buttonHeight).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("MULTIPLAYER"), b ->
                client.setScreen(new MultiplayerScreen(this)))
                .dimensions(x, startY + gap, buttonWidth, buttonHeight).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("SETTINGS"), b ->
                client.setScreen(new OptionsScreen(this, client.options)))
                .dimensions(x, startY + gap * 2, buttonWidth, buttonHeight).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("QUIT GAME"), b -> {
            if (client != null) client.scheduleStop();
        }).dimensions(x, startY + gap * 3, buttonWidth, buttonHeight).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Deliberately lightweight: no blur or shaders, to remain friendly to phones.
        context.fill(0, 0, width, height, 0xFF07111F);
        for (int y = 0; y < height; y += 4) {
            int alpha = Math.max(0, 22 - (y * 22 / Math.max(1, height)));
            context.fill(0, y, width, Math.min(height, y + 4), (alpha << 24) | 0x003C8DFF);
        }

        int cardWidth = Math.min(360, Math.max(230, width - 20));
        int left = (width - cardWidth) / 2;
        int top = Math.max(12, height / 2 - 112);
        int bottom = Math.min(height - 8, height / 2 + 128);

        context.fill(left, top, left + cardWidth, bottom, 0xE90E2036);
        context.fill(left, top, left + cardWidth, top + 3, BLUE);
        context.fill(left, top + 3, left + cardWidth, top + 4, CYAN);

        String brand = "RUIN";
        int brandWidth = textRenderer.getWidth(brand);
        context.drawTextWithShadow(textRenderer, brand, (width - brandWidth) / 2, top + 17, CYAN);
        String subtitle = "CLIENT  /  PREMIUM";
        context.drawTextWithShadow(textRenderer, subtitle,
                (width - textRenderer.getWidth(subtitle)) / 2, top + 31, 0xFFFFFFFF);

        String version = "FABRIC 1.21.11";
        context.drawTextWithShadow(textRenderer, version,
                (width - textRenderer.getWidth(version)) / 2, top + 48, MUTED);

        context.fill(left + 18, bottom - 25, left + cardWidth - 18, bottom - 24, 0xFF24415F);
        String footer = "BLUE / CYAN EDITION";
        context.drawTextWithShadow(textRenderer, footer,
                (width - textRenderer.getWidth(footer)) / 2, bottom - 17, 0xFF76B7FF);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return true;
    }
}

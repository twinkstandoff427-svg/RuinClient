package ru.ruinstudio.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Minimal RuinClient title screen: pure black background, brand and vanilla buttons. */
public final class RuinTitleScreen extends Screen {
    private static final int CYAN = 0xFF35C9FF;
    private static final int BLUE = 0xFF247BFF;
    private static final int WHITE = 0xFFF4F8FF;

    public RuinTitleScreen() {
        super(Text.literal("RuinClient"));
    }

    @Override
    protected void init() {
        clearChildren();
        int buttonWidth = Math.min(280, Math.max(190, width - 32));
        int buttonHeight = 24;
        int x = (width - buttonWidth) / 2;
        int gap = 29;
        int startY = Math.max(90, height / 2 - 8);

        addDrawableChild(ButtonWidget.builder(Text.literal("Играть"), b ->
                client.setScreen(new SelectWorldScreen(this)))
                .dimensions(x, startY, buttonWidth, buttonHeight).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Сетевая игра"), b ->
                client.setScreen(new MultiplayerScreen(this)))
                .dimensions(x, startY + gap, buttonWidth, buttonHeight).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Настройки"), b ->
                client.setScreen(new OptionsScreen(this, client.options)))
                .dimensions(x, startY + gap * 2, buttonWidth, buttonHeight).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Выйти из игры"), b -> {
            if (client != null) client.scheduleStop();
        }).dimensions(x, startY + gap * 3, buttonWidth, buttonHeight).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Solid black only: no panorama, gradients, cards, textures or shader effects.
        context.fill(0, 0, width, height, 0xFF000000);

        String brand = "RuinClient";
        int brandWidth = textRenderer.getWidth(brand);
        int brandX = (width - brandWidth) / 2;
        int brandY = Math.max(24, height / 2 - 103);

        // Restrained cyan accent, with no background artwork.
        context.drawTextWithShadow(textRenderer, brand, brandX, brandY, WHITE);
        context.fill(brandX, brandY + 12, brandX + brandWidth, brandY + 13, CYAN);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return true;
    }
}

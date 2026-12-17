package ru.ruinstudio.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class RuinMenuScreen extends Screen {
    public RuinMenuScreen() { super(Text.literal("RuinClient")); }

    @Override
    protected void init() {
        int center = this.width / 2;
        int top = this.height / 2 - 45;
        addDrawableChild(ButtonWidget.builder(Text.literal("PHONE — maximum FPS"), b -> RuinClient.applyPreset(client, "PHONE"))
                .dimensions(center - 105, top, 210, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("BALANCED — recommended"), b -> RuinClient.applyPreset(client, "BALANCED"))
                .dimensions(center - 105, top + 25, 210, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("VANILLA — higher quality"), b -> RuinClient.applyPreset(client, "VANILLA"))
                .dimensions(center - 105, top + 50, 210, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> close())
                .dimensions(center - 105, top + 78, 210, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "RUINCLIENT", width / 2, height / 2 - 75, 0x55CCFF);
        context.drawCenteredTextWithShadow(textRenderer, "Right Shift • Performance profiles", width / 2, height / 2 + 108, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override public boolean shouldPause() { return false; }
}

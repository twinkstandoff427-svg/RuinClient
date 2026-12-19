package ru.ruinstudio.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** RuinClient title screen with animated blue hover outlines. */
public final class RuinTitleScreen extends Screen {
    private static final int CYAN = 0xFF35C9FF;
    private static final int BLUE = 0xFF247BFF;
    private static final int WHITE = 0xFFF4F8FF;
    private float intro = 0.0f;
    private boolean showVersionSubtitle = false;

    public RuinTitleScreen() {
        super(Text.literal("RuinClient"));
    }

    private int buttonWidth() { return Math.min(280, Math.max(190, width - 32)); }
    private int buttonX() { return (width - buttonWidth()) / 2; }
    private int startY() { return Math.max(90, height / 2 - 8); }

    @Override
    protected void init() {
        clearChildren();
        int w = buttonWidth(), x = buttonX(), y = startY(), h = 24, gap = 29;
        addDrawableChild(ButtonWidget.builder(Text.literal("Играть"), b ->
                client.setScreen(new SelectWorldScreen(this)))
                .dimensions(x, y, w, h).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Сетевая игра"), b ->
                client.setScreen(new MultiplayerScreen(this)))
                .dimensions(x, y + gap, w, h).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Настройки"), b ->
                client.setScreen(new OptionsScreen(this, client.options)))
                .dimensions(x, y + gap * 2, w, h).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Выйти из игры"), b -> {
            if (client != null) client.scheduleStop();
        }).dimensions(x, y + gap * 3, w, h).build());
    }

    private void outline(DrawContext ctx, int x, int y, int w, int h, int color, int thickness) {
        ctx.fill(x, y, x + w, y + thickness, color);
        ctx.fill(x, y + h - thickness, x + w, y + h, color);
        ctx.fill(x, y, x + thickness, y + h, color);
        ctx.fill(x + w - thickness, y, x + w, y + h, color);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        intro = Math.min(1.0f, intro + delta * 0.055f);
        context.fill(0, 0, width, height, 0xFF000000);
        // Keep the clean black style requested by the user; the background is a normal texture-ready area.
        String brand = "RuinClient";
        int bw = textRenderer.getWidth(brand);
        int bx = (width - bw) / 2;
        int by = Math.max(24, height / 2 - 103);
        context.drawTextWithShadow(textRenderer, brand, bx, by, WHITE);
        context.fill(bx, by + 12, bx + (int)(bw * intro), by + 13, CYAN);

        String version = "Minecraft 1.21.11";
        int versionW = textRenderer.getWidth(version);
        int versionX = (width - versionW) / 2;
        int versionY = by + 25;
        context.drawText(textRenderer, version, versionX, versionY, CYAN, false);
        if (showVersionSubtitle) {
            String subtitle = "The end is not the end.";
            int subW = textRenderer.getWidth(subtitle);
            context.drawText(textRenderer, subtitle, (width - subW) / 2, versionY + 12, 0xFF9AAAB8, false);
        }

        String license = "Лицензия: не подключена";
        int licenseW = textRenderer.getWidth(license);
        context.drawText(textRenderer, license, (width - licenseW) / 2, height - 18, 0xFF777777, false);

        super.render(context, mouseX, mouseY, delta);

        int w = buttonWidth(), x = buttonX(), y = startY(), h = 24, gap = 29;
        for (int i = 0; i < 4; i++) {
            int byButton = y + gap * i;
            if (mouseX >= x && mouseX < x + w && mouseY >= byButton && mouseY < byButton + h) {
                int pulse = (int)(Math.sin((intro + i * 0.13) * 8.0) * 25.0 + 230.0);
                outline(context, x - 1, byButton - 1, w + 2, h + 2, (pulse << 24) | (BLUE & 0x00FFFFFF), 2);
                outline(context, x - 2, byButton - 2, w + 4, h + 4, 0x7735C9FF, 1);
            }
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        if (button == 0) {
            String version = "Minecraft 1.21.11";
            int versionW = textRenderer.getWidth(version);
            int versionX = (width - versionW) / 2;
            int versionY = Math.max(24, height / 2 - 103) + 25;
            if (mouseX >= versionX && mouseX <= versionX + versionW
                    && mouseY >= versionY - 2 && mouseY <= versionY + textRenderer.fontHeight + 2) {
                showVersionSubtitle = !showVersionSubtitle;
                return true;
            }
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean shouldPause() { return true; }
}

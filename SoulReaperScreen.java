package com.example.soulreaper;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class SoulReaperScreen extends HandledScreen<SoulReaperScreenHandler> {
    // バニラのチェスト画面のテクスチャを流用(1段分だけ描画)
    private static final Identifier TEXTURE = Identifier.ofVanilla("textures/gui/container/generic_54.png");
    private static final int ROWS = 1;

    public SoulReaperScreen(SoulReaperScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundHeight = 114 + ROWS * 18;
        this.playerInventoryTitleY = this.backgroundHeight - 94;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        drawMouseoverTooltip(context, mouseX, mouseY);
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        int x = (this.width - this.backgroundWidth) / 2;
        int y = (this.height - this.backgroundHeight) / 2;
        context.drawTexture(RenderLayer::getGuiTextured, TEXTURE, x, y, 0f, 0f,
                this.backgroundWidth, ROWS * 18 + 17, 256, 256);
        context.drawTexture(RenderLayer::getGuiTextured, TEXTURE, x, y + ROWS * 18 + 17, 0f, 126f,
                this.backgroundWidth, 96, 256, 256);
    }
}

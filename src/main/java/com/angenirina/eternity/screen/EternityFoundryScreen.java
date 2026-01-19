package com.angenirina.eternity.screen;

import com.angenirina.eternity.Eternity;
import com.angenirina.eternity.menu.EternityFoundryMenu;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class EternityFoundryScreen extends AbstractContainerScreen<EternityFoundryMenu> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(Eternity.MOD_ID, "textures/gui/eternity_foundry_gui.png");

    public EternityFoundryScreen(EternityFoundryMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
        super(pMenu, pPlayerInventory, pTitle);
    }

    @Override
    protected void init() {
        super.init();
        // 这里的titleLabelX可以调整标题文字位置
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, TEXTURE);

        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        // 1. 绘制背景
        guiGraphics.blit(TEXTURE, x, y, 0, 0, imageWidth, imageHeight);

        // 2. 绘制进度箭头 (假设你的箭头素材在贴图的 176, 0 位置，尺寸 26x8)
        // 坐标调整为 x=110, y=30 (根据之前设定)
        if(menu.isCrafting()) {
            guiGraphics.blit(TEXTURE, x + 110, y + 30, 176, 0, menu.getScaledProgress(), 17);
        }

// 3. 绘制火焰
        // 前提：请确保 EternityFoundryMenu.java 中的 getScaledFuel() 里的 flameHeight 已经改成了 33
        if(menu.hasFuel()) {
            // k 是当前根据剩余燃料算出来的高度 (范围 0 ~ 33)
            int k = menu.getScaledFuel();

            // 火焰的总高度常数
            int totalHeight = 33;

            // --- 核心绘制逻辑 (blit) ---
            // 目标是：让绘制出来的矩形底部固定在 y + 45 的位置，高度随 k 变化。
            guiGraphics.blit(TEXTURE,
                    x + 23,                  // [Dest X] 屏幕上的起始 X 坐标
                    y + 45 - k,              // [Dest Y] 屏幕上的起始 Y 坐标 (底部固定算法：底部坐标 - 当前高度)
                    176,                     // [Source U] 贴图素材的起始 X 坐标
                    50 - k,                  // [Source V] 贴图素材的起始 Y 坐标 (底部固定算法：素材底部Y - 当前高度)
                    7,                       // [Width]  绘制宽度
                    k                        // [Height] 绘制高度 (当前这一个 tick 需要画多高)
            );
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
        renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, delta);
        renderTooltip(guiGraphics, mouseX, mouseY);
    }
}
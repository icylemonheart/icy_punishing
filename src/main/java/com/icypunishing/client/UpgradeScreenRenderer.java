package com.icypunishing.client;

import com.icylib.client.upgrade.IUpgradeScreenRenderer;
import com.icylib.menu.UpgradeMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class UpgradeScreenRenderer implements IUpgradeScreenRenderer {
    @Override
    public void renderBackground(GuiGraphics guiGraphics, int x, int y, int width, int height, float partialTick) {
        guiGraphics.fillGradient(x, y, x + width, y + height, 0xCC0A0F14, 0xE0141A21);
    }

    @Override
    public void renderAdditional(GuiGraphics guiGraphics, AbstractContainerScreen<UpgradeMenu> screen,
                                 float partialTick, int mouseX, int mouseY) {
    }
}

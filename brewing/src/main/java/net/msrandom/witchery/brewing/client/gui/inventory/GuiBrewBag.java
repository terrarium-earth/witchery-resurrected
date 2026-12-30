package net.msrandom.witchery.brewing.client.gui.inventory;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.msrandom.witchery.WitcheryResurrected;
import net.msrandom.witchery.brewing.inventory.ContainerBrewBag;

public class GuiBrewBag extends AbstractContainerScreen<ContainerBrewBag> {
    private static final ResourceLocation TEXTURE = WitcheryResurrected.identifier("textures/gui/generic_54.png");

    public GuiBrewBag(ContainerBrewBag container, Inventory inventory, Component title) {
        super(container, inventory, title);
        this.imageHeight = 132;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        guiGraphics.blit(GuiBrewBag.TEXTURE, x, y, 0, 0, this.imageWidth, 18 + 17);
        guiGraphics.blit(GuiBrewBag.TEXTURE, x, y + 18 + 17, 0, 126, this.imageWidth, 96);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }
}

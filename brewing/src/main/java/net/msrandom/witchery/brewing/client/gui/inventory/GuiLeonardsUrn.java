package net.msrandom.witchery.brewing.client.gui.inventory;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.msrandom.witchery.brewing.WitcheryBrewing;
import net.msrandom.witchery.brewing.inventory.ContainerLeonardsUrn;

public class GuiLeonardsUrn extends AbstractContainerScreen<ContainerLeonardsUrn> {
    public static final ResourceLocation SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/slot");
    private static final ResourceLocation CONTAINER_BACKGROUND = WitcheryBrewing.identifier("textures/gui/leonards_urn.png");
    private final ContainerLeonardsUrn container;

    public GuiLeonardsUrn(ContainerLeonardsUrn container, Inventory inventory, Component title) {
        super(container, inventory, title);
        this.container = container;
        this.imageHeight = 181;
        this.inventoryLabelY = 87;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
        int left = (this.width - this.imageWidth) / 2;
        int top = (this.height - this.imageHeight) / 2;
        guiGraphics.blit(CONTAINER_BACKGROUND, left, top, 0, 0, this.imageWidth, this.imageHeight);
        for (int i = 0; i < this.container.getUrnSize(); ++i) {
            Slot slot = this.container.getSlot(i);
            guiGraphics.blitSprite(SLOT_SPRITE, left + slot.x - 1, top + slot.y - 1, 18, 18);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }
}

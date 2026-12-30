package net.msrandom.witchery.client.gui.inventory

import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.ImageButton
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.inventory.ClickType
import net.minecraft.world.inventory.Slot
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.menu.DistilleryMenu

class GuiDistillery(private val container: DistilleryMenu, inventory: Inventory?, title: Component?) : AbstractContainerScreen<DistilleryMenu>(
    container, inventory, title
), RecipeUpdateListener {
    private val recipeBook: RecipeBookComponent = DistilleryRecipeBookComponent()
    private var widthTooNarrow = false

    override fun init() {
        super.init()
        titleLabelX = imageWidth / 2 - font.width(title) / 2
        widthTooNarrow = width < 379
        recipeBook.init(width, height, minecraft, widthTooNarrow, menu)
        leftPos = recipeBook.updateScreenPosition(width, imageWidth)
        addRenderableWidget(ImageButton(leftPos + 5, height / 2 - 49, 20, 18, RecipeBookComponent.RECIPE_BUTTON_SPRITES) {
            recipeBook.toggleVisibility()
            leftPos = recipeBook.updateScreenPosition(width, imageWidth)
            (it as ImageButton).setPosition(leftPos + 5, height / 2 - 49)
        })
    }

    override fun renderBg(guiGraphics: GuiGraphics, partialTick: Float, mouseX: Int, mouseY: Int) {
        guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f)
        val k = leftPos
        val l = (height - imageHeight) / 2
        guiGraphics.blit(TEXTURE, k, l, 0, 0, imageWidth, imageHeight)
        var brewTime = container.distillingProgress
        if (container.powerLevel <= 0) {
            guiGraphics.blit(TEXTURE, k + 77, l + 34, 197, 0, 28, 17)
        }
        if (brewTime > 0) {
            guiGraphics.blit(TEXTURE, k + 77, l + 37, 176, 29, brewTime, 9)
            val bubbleFrame = (800 - container.distillingTime) / 2 % 7
            when (bubbleFrame) {
                0 -> brewTime = 29
                1 -> brewTime = 24
                2 -> brewTime = 20
                3 -> brewTime = 16
                4 -> brewTime = 11
                5 -> brewTime = 6
                6 -> brewTime = 0
            }
            if (brewTime > 0) {
                guiGraphics.blit(TEXTURE, k + 40, l + 18 + 29 - brewTime, 185, 29 - brewTime, 12, brewTime)
            }
        }
    }

    override fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick)
        if (recipeBook.isVisible && widthTooNarrow) {
            renderBg(guiGraphics, partialTick, mouseX, mouseY)
            recipeBook.render(guiGraphics, mouseX, mouseY, partialTick)
        } else {
            recipeBook.render(guiGraphics, mouseX, mouseY, partialTick)
            super.render(guiGraphics, mouseX, mouseY, partialTick)
            recipeBook.renderGhostRecipe(guiGraphics, leftPos, topPos, false, partialTick)
        }
        this.renderTooltip(guiGraphics, mouseX, mouseY)
    }

    override fun isHovering(x: Int, y: Int, width: Int, height: Int, mouseX: Double, mouseY: Double): Boolean {
        return (!widthTooNarrow || !recipeBook.isVisible) && super.isHovering(x, y, width, height, mouseX, mouseY)
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        return if (!recipeBook.mouseClicked(mouseX, mouseY, button)) {
            if (!widthTooNarrow || !recipeBook.isVisible) {
                super.mouseClicked(mouseX, mouseY, button)
            } else false
        } else true
    }

    override fun hasClickedOutside(mouseX: Double, mouseY: Double, guiLeft: Int, guiTop: Int, mouseButton: Int): Boolean {
        val lvt_5_1_ = mouseX < guiLeft || mouseY < guiTop || mouseX >= guiLeft + imageWidth || mouseY >= guiTop + imageHeight
        return recipeBook.hasClickedOutside(mouseX, mouseY, leftPos, topPos, imageWidth, imageHeight, mouseButton) && lvt_5_1_
    }

    override fun containerTick() {
        super.containerTick()
        recipeBook.tick()
    }

    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        return if (recipeBook.keyPressed(keyCode, scanCode, modifiers)) {
            true
        } else super.keyPressed(keyCode, scanCode, modifiers)
    }

    override fun slotClicked(slot: Slot?, slotId: Int, mouseButton: Int, type: ClickType) {
        super.slotClicked(slot, slotId, mouseButton, type)
        recipeBook.slotClicked(slot)
    }

    override fun recipesUpdated() {
        recipeBook.recipesUpdated()
    }

    override fun getRecipeBookComponent(): RecipeBookComponent {
        return recipeBook
    }

    companion object {
        val TEXTURE: ResourceLocation = WitcheryResurrected.identifier("textures/gui/distillery.png")
    }
}

package net.msrandom.witchery.werewolves.client

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.ImageButton
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen
import net.minecraft.client.gui.screens.inventory.InventoryScreen
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.inventory.ClickType
import net.minecraft.world.inventory.Slot
import net.msrandom.witchery.werewolves.PlayerWerewolfInventory.WolfInventoryMenu

class WolfInventoryScreen(menu: WolfInventoryMenu, playerInventory: Inventory, title: Component) : EffectRenderingInventoryScreen<WolfInventoryMenu>(menu, playerInventory, title), RecipeUpdateListener {
    private var xMouse = 0f
    private var yMouse = 0f
    private val recipeBookComponent = RecipeBookComponent()
    private var widthTooNarrow = false
    private var buttonClicked = false

    init {
        this.titleLabelX = 97
    }

    override fun containerTick() {
        if (this.minecraft!!.gameMode!!.hasInfiniteItems()) {
            this.minecraft!!.setScreen(
                CreativeModeInventoryScreen(
                    this.minecraft!!.player,
                    this.minecraft!!.player!!.connection.enabledFeatures(),
                    this.minecraft!!.options.operatorItemsTab().get()
                )
            )
        } else {
            this.recipeBookComponent.tick()
        }
    }

    override fun init() {
        if (this.minecraft!!.gameMode!!.hasInfiniteItems()) {
            this.minecraft!!.setScreen(
                CreativeModeInventoryScreen(
                    this.minecraft!!.player,
                    this.minecraft!!.player!!.connection.enabledFeatures(),
                    this.minecraft!!.options.operatorItemsTab().get(),
                )
            )
        } else {
            super.init()
            this.widthTooNarrow = this.width < 379
            this.recipeBookComponent.init(this.width, this.height, this.minecraft, this.widthTooNarrow, this.menu)
            this.leftPos = this.recipeBookComponent.updateScreenPosition(this.width, this.imageWidth)

            this.addRenderableWidget(
                ImageButton(
                    this.leftPos + 104,
                    this.height / 2 - 22,
                    20,
                    18,
                    RecipeBookComponent.RECIPE_BUTTON_SPRITES
                ) { recipeButton ->
                    this.recipeBookComponent.toggleVisibility()
                    this.leftPos = this.recipeBookComponent.updateScreenPosition(this.width, this.imageWidth)
                    recipeButton.setPosition(this.leftPos + 104, this.height / 2 - 22)
                    this.buttonClicked = true
                }
            )

            this.addWidget(this.recipeBookComponent)
        }
    }

    override fun renderLabels(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int) {
        guiGraphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 4210752, false)
    }

    override fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        if (this.recipeBookComponent.isVisible && this.widthTooNarrow) {
            this.renderBackground(guiGraphics, mouseX, mouseY, partialTick)
            this.recipeBookComponent.render(guiGraphics, mouseX, mouseY, partialTick)
        } else {
            super.render(guiGraphics, mouseX, mouseY, partialTick)
            this.recipeBookComponent.render(guiGraphics, mouseX, mouseY, partialTick)
            this.recipeBookComponent.renderGhostRecipe(guiGraphics, this.leftPos, this.topPos, false, partialTick)
        }

        this.renderTooltip(guiGraphics, mouseX, mouseY)
        this.recipeBookComponent.renderTooltip(guiGraphics, this.leftPos, this.topPos, mouseX, mouseY)
        this.xMouse = mouseX.toFloat()
        this.yMouse = mouseY.toFloat()

        repeat(4) {
            guiGraphics.blitSprite(DISABLED_SLOT_LOCATION_SPRITE, leftPos + 7, topPos + 7 + 18 * it, 18, 20)
        }
    }

    override fun renderBg(guiGraphics: GuiGraphics, partialTick: Float, mouseX: Int, mouseY: Int) {
        val x = this.leftPos
        val y = this.topPos

        guiGraphics.blit(INVENTORY_LOCATION, x, y, 0, 0, this.imageWidth, this.imageHeight)

        InventoryScreen.renderEntityInInventoryFollowsMouse(
            guiGraphics,
            x + 26,
            y + 8,
            x + 75,
            y + 78,
            30,
            0.0625f,
            this.xMouse,
            this.yMouse,
            this.minecraft!!.player!!,
        )
    }

    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        return this.recipeBookComponent.keyPressed(keyCode, scanCode, modifiers) || super.keyPressed(keyCode, scanCode, modifiers)
    }

    override fun charTyped(codePoint: Char, modifiers: Int): Boolean {
        return this.recipeBookComponent.charTyped(codePoint, modifiers) || super.charTyped(codePoint, modifiers)
    }

    override fun isHovering(x: Int, y: Int, width: Int, height: Int, mouseX: Double, mouseY: Double): Boolean {
        if (this.widthTooNarrow && this.recipeBookComponent.isVisible) {
            return false
        }

        return super.isHovering(x, y, width, height, mouseX, mouseY)
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        if (this.recipeBookComponent.mouseClicked(mouseX, mouseY, button)) {
            this.focused = this.recipeBookComponent
            return true
        }

        if (this.widthTooNarrow && this.recipeBookComponent.isVisible) {
            return false
        }

        return super.mouseClicked(mouseX, mouseY, button)
    }

    override fun mouseReleased(mouseX: Double, mouseY: Double, button: Int): Boolean {
        if (this.buttonClicked) {
            this.buttonClicked = false
            return true
        } else {
            return super.mouseReleased(mouseX, mouseY, button)
        }
    }

    override fun hasClickedOutside(
        mouseX: Double,
        mouseY: Double,
        guiLeft: Int,
        guiTop: Int,
        mouseButton: Int,
    ): Boolean {
        val outside = mouseX < guiLeft.toDouble() || mouseY < guiTop.toDouble() || mouseX >= (guiLeft + this.imageWidth).toDouble() || mouseY >= (guiTop + this.imageHeight).toDouble()

        return this.recipeBookComponent.hasClickedOutside(mouseX, mouseY, this.leftPos, this.topPos, this.imageWidth, this.imageHeight, mouseButton) && outside
    }

    override fun slotClicked(slot: Slot?, slotId: Int, mouseButton: Int, type: ClickType) {
        super.slotClicked(slot, slotId, mouseButton, type)
        this.recipeBookComponent.slotClicked(slot)
    }

    override fun recipesUpdated() {
        this.recipeBookComponent.recipesUpdated()
    }

    override fun getRecipeBookComponent(): RecipeBookComponent {
        return this.recipeBookComponent
    }

    companion object {
        private val DISABLED_SLOT_LOCATION_SPRITE = ResourceLocation.withDefaultNamespace("container/bundle/blocked_slot")
    }
}

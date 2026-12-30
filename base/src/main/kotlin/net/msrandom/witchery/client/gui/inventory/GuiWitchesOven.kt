package net.msrandom.witchery.client.gui.inventory

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.ImageButton
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen
import net.minecraft.client.gui.screens.inventory.FurnaceScreen
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.player.Inventory
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.menu.WitchesOvenMenu

class GuiWitchesOven(private val container: WitchesOvenMenu, inventory: Inventory?, title: Component?) : AbstractFurnaceScreen<WitchesOvenMenu>(
    container,
    WitchesOvenRecipeBookComponent(),
    inventory,
    title,
    TEXTURE,
    FurnaceScreen.LIT_PROGRESS_SPRITE,
    FurnaceScreen.BURN_PROGRESS_SPRITE,
), RecipeUpdateListener {
    override fun init() {
        super.init()

        val oldRecipeBookWidget = renderables[0] as GuiEventListener

        val newRecipeBookWidget = ImageButton(this.leftPos + 20, this.height / 2 - 57, 20, 18, RecipeBookComponent.RECIPE_BUTTON_SPRITES) {
            this.recipeBookComponent.toggleVisibility()
            this.leftPos = this.recipeBookComponent.updateScreenPosition(this.width, this.imageWidth)
            it.setPosition(this.leftPos + 20, this.height / 2 - 57)
        }

        removeWidget(oldRecipeBookWidget)
        addRenderableWidget(newRecipeBookWidget)
    }

    companion object {
        private val TEXTURE: ResourceLocation = WitcheryResurrected.identifier("textures/gui/witches_oven.png")
    }
}

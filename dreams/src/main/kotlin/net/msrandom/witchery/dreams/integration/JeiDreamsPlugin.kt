package net.msrandom.witchery.dreams.integration

import net.msrandom.witchery.dreams.WitcheryDreams
import mezz.jei.api.IModPlugin
import mezz.jei.api.JeiPlugin
import mezz.jei.api.registration.IGuiHandlerRegistration
import mezz.jei.api.registration.IRecipeCatalystRegistration
import mezz.jei.api.registration.IRecipeCategoryRegistration
import mezz.jei.api.registration.IRecipeRegistration
import mezz.jei.api.registration.IRecipeTransferRegistration
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import net.msrandom.witchery.dreams.ContainerSpinningWheel
import net.msrandom.witchery.dreams.block.DreamBlocks
import net.msrandom.witchery.dreams.client.gui.GuiSpinningWheel

@JeiPlugin
class JeiDreamsPlugin : IModPlugin {
    override fun getPluginUid() = WitcheryDreams.identifier("jei")

    override fun registerCategories(registry: IRecipeCategoryRegistration) {
        val guiHelper = registry.jeiHelpers.guiHelper
        registry.addRecipeCategories(SpinningWheelRecipeCategory(guiHelper))
    }

    override fun registerRecipes(registration: IRecipeRegistration) {
        SpinningWheelRecipeCategory.addRecipes(registration)
    }

    override fun registerRecipeCatalysts(registration: IRecipeCatalystRegistration) {
        registration.addRecipeCatalyst(ItemStack(DreamBlocks.spinningWheel), SpinningWheelRecipeCategory.recipeType)
    }

    override fun registerGuiHandlers(registration: IGuiHandlerRegistration) {
        registration.addRecipeClickArea(
            GuiSpinningWheel::class.java,
            78,
            24,
            28,
            23,
            SpinningWheelRecipeCategory.recipeType
        )
    }

    override fun registerRecipeTransferHandlers(registration: IRecipeTransferRegistration) {
        registration.addRecipeTransferHandler(
            ContainerSpinningWheel::class.java,
            WitcheryDreams.spinningWheelContainer,
            SpinningWheelRecipeCategory.recipeType,
            0,
            4,
            5,
            36,
        )
    }
}

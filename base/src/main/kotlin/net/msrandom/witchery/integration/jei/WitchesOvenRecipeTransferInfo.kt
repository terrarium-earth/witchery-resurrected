package net.msrandom.witchery.integration.jei

import mezz.jei.api.recipe.transfer.IRecipeTransferInfo
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity
import net.msrandom.witchery.block.entity.TileEntityWitchesOven
import net.msrandom.witchery.menu.WitcheryMenuTypes
import net.msrandom.witchery.menu.WitchesOvenMenu
import java.util.*

object WitchesOvenRecipeTransferInfo : IRecipeTransferInfo<WitchesOvenMenu, WitchesOvenRecipeCategory.OvenRecipe> {
    override fun getContainerClass() = WitchesOvenMenu::class.java
    override fun getMenuType() = Optional.of(WitcheryMenuTypes.witchesOven)
    override fun getRecipeType() = WitchesOvenRecipeCategory.RECIPE_TYPE

    override fun canHandle(
        container: WitchesOvenMenu,
        recipe: WitchesOvenRecipeCategory.OvenRecipe
    ) = true

    override fun getRecipeSlots(
        container: WitchesOvenMenu,
        recipe: WitchesOvenRecipeCategory.OvenRecipe
    ) = listOf(
        container.getSlot(AbstractFurnaceBlockEntity.SLOT_INPUT),
        container.getSlot(TileEntityWitchesOven.SLOT_JARS),
    )

    override fun getInventorySlots(
        container: WitchesOvenMenu,
        recipe: WitchesOvenRecipeCategory.OvenRecipe
    ) = List(36) {
        container.getSlot(TileEntityWitchesOven.SLOT_BY_PRODUCT + it + 1)
    }
}

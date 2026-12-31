package net.msrandom.witchery.integration.jei

import mezz.jei.api.IModPlugin
import mezz.jei.api.JeiPlugin
import mezz.jei.api.constants.RecipeTypes
import mezz.jei.api.constants.VanillaTypes
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter
import mezz.jei.api.ingredients.subtypes.UidContext
import mezz.jei.api.registration.*
import mezz.jei.library.plugins.jei.info.IngredientInfoRecipe
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.TileEntityWitchesOven
import net.msrandom.witchery.client.gui.inventory.GuiDistillery
import net.msrandom.witchery.client.gui.inventory.GuiWitchesOven
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.menu.DistilleryMenu
import net.msrandom.witchery.menu.WitcheryMenuTypes
import net.msrandom.witchery.menu.WitchesOvenMenu
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.makeDescriptionId

@Suppress("unused")
@JeiPlugin
class JeiWitcheryPlugin : IModPlugin {
    override fun registerRecipes(registration: IRecipeRegistration) {
        WitchesOvenRecipeCategory.addRecipes(registration)
        DistilleryRecipeCategory.addRecipes(registration)
        KettleRecipeCategory.addRecipes(registration)
        CauldronRecipeCategory.addRecipes(registration)

        val herbologyInfo = herbologyItems.map {
            val item = it.asItem()
            val id = BuiltInRegistries.ITEM.getKey(item)

            IngredientInfoRecipe.create(
                registration.ingredientManager,
                listOf(item.defaultInstance),
                VanillaTypes.ITEM_STACK,
                makeDescriptionId("herbology_description", id).asTranslated,
            )
        }

        registration.addRecipes(RecipeTypes.INFORMATION, herbologyInfo)
    }

    override fun registerItemSubtypes(registration: ISubtypeRegistration) {
        super.registerItemSubtypes(registration)

        registration.registerSubtypeInterpreter(
            WitcheryGeneralItems.CIRCLE_TALISMAN,
            object : ISubtypeInterpreter<ItemStack> {
                override fun getSubtypeData(
                    ingredient: ItemStack,
                    context: UidContext
                ) = ingredient.get(WitcheryComponents.circles)

                override fun getLegacyStringSubtypeInfo(
                    ingredient: ItemStack,
                    context: UidContext
                ) = ""
            })
    }

    override fun registerRecipeCatalysts(registration: IRecipeCatalystRegistration) {
        registration.addRecipeCatalyst(WitcheryBlocks.WITCHES_OVEN, WitchesOvenRecipeCategory.RECIPE_TYPE, RecipeTypes.FUELING)
        registration.addRecipeCatalyst(WitcheryBlocks.DISTILLERY, DistilleryRecipeCategory.RECIPE_TYPE)
        registration.addRecipeCatalyst(WitcheryBlocks.KETTLE, KettleRecipeCategory.recipeType)
        registration.addRecipeCatalyst(WitcheryBlocks.fluidCauldron, CauldronRecipeCategory.recipeType)
    }

    override fun registerRecipeTransferHandlers(registration: IRecipeTransferRegistration) {
        registration.addRecipeTransferHandler(
            DistilleryMenu::class.java,
            WitcheryMenuTypes.distillery,
            DistilleryRecipeCategory.RECIPE_TYPE,
            0,
            3,
            7,
            36,
        )

        registration.addRecipeTransferHandler(WitchesOvenRecipeTransferInfo)

        registration.addRecipeTransferHandler(
            WitchesOvenMenu::class.java,
            WitcheryMenuTypes.witchesOven,
            RecipeTypes.FUELING,
            AbstractFurnaceBlockEntity.SLOT_FUEL,
            1,
            TileEntityWitchesOven.SLOT_BY_PRODUCT + 1,
            36,
        )
    }

    override fun registerGuiHandlers(registration: IGuiHandlerRegistration) {
        registration.addRecipeClickArea(
            GuiDistillery::class.java,
            76,
            36,
            32,
            15,
            DistilleryRecipeCategory.RECIPE_TYPE,
        )

        registration.addRecipeClickArea(
            GuiWitchesOven::class.java,
            78,
            32,
            28,
            23,
            WitchesOvenRecipeCategory.RECIPE_TYPE,
            RecipeTypes.FUELING,
        )
    }

    override fun registerCategories(registry: IRecipeCategoryRegistration) {
        val guiHelper = registry.jeiHelpers.guiHelper

        registry.addRecipeCategories(
            WitchesOvenRecipeCategory(guiHelper),
            DistilleryRecipeCategory(guiHelper),
            KettleRecipeCategory(guiHelper),
            CauldronRecipeCategory(guiHelper),
        )
    }

    override fun registerModInfo(modAliasRegistration: IModInfoRegistration) {
        modAliasRegistration.addModAliases(WitcheryResurrected.MOD_ID, "Witchery")
    }

    override fun getPluginUid() = UID

    private companion object {
        private val UID: ResourceLocation = WitcheryResurrected.identifier("jei")
    }
}

package net.msrandom.witchery.brewing.integration

import net.msrandom.witchery.brewing.WitcheryBrewing
import mezz.jei.api.IModPlugin
import mezz.jei.api.JeiPlugin
import mezz.jei.api.constants.VanillaTypes
import mezz.jei.api.runtime.IJeiRuntime
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.brewing.item.BrewingItems

@JeiPlugin
class JeiBrewingPlugin : IModPlugin {
    override fun onRuntimeAvailable(jeiRuntime: IJeiRuntime) {
        jeiRuntime.ingredientManager.removeIngredientsAtRuntime(
            VanillaTypes.ITEM_STACK,
            listOf(
                BrewingItems.brew.defaultInstance,
                BrewingItems.splashBrew.defaultInstance,
                BrewingItems.lingeringBrew.defaultInstance,
            ),
        )
    }

    override fun getPluginUid() = UID

    companion object {
        private val UID = WitcheryBrewing.identifier(WitcheryBrewing.MODULE_ID)
    }
}

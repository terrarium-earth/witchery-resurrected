package net.msrandom.witchery.integration.jei

import net.minecraft.world.level.ItemLike
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryWoodTypes
import net.msrandom.witchery.init.items.WitcheryIngredientItems

// TODO (release) Change tooltips for these items
val herbologyItems: List<ItemLike> by lazy(LazyThreadSafetyMode.NONE) {
    listOf(
        WitcheryIngredientItems.BELLADONNA,
        WitcheryBlocks.EMBER_MOSS,
        WitcheryBlocks.GLINT_WEED,
        WitcheryIngredientItems.MANDRAKE_ROOT,
        WitcheryBlocks.SPANISH_MOSS,
        WitcheryBlocks.WILD_BRAMBLE,
        WitcheryBlocks.ENDER_BRAMBLE,
        WitcheryBlocks.VOID_BRAMBLE,
        WitcheryIngredientItems.ARTICHOKE,
        WitcheryWoodTypes.ALDER.sapling,
        WitcheryWoodTypes.HAWTHORN.sapling,
        WitcheryWoodTypes.ROWAN.sapling,
    )
}

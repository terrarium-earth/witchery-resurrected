package net.msrandom.witchery.data.client

import net.minecraft.data.models.ItemModelGenerators
import net.minecraft.data.models.model.ModelTemplate
import net.minecraft.data.models.model.ModelTemplates
import net.minecraft.data.models.model.TextureMapping
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.init.WitcheryWoodTypes
import net.msrandom.witchery.init.items.WitcheryBookItems
import java.util.Optional

fun provideItemModels(generators: ItemModelGenerators) {
    for (woodType in arrayOf(WitcheryWoodTypes.ROWAN, WitcheryWoodTypes.ALDER, WitcheryWoodTypes.HAWTHORN)) {
        generators.generateFlatItem(woodType.boat, ModelTemplates.FLAT_ITEM)
        generators.generateFlatItem(woodType.chestBoat, ModelTemplates.FLAT_ITEM)
    }

    val altarTemplate = ModelTemplate(Optional.of(blockModel(blockId(WitcheryBlocks.ALTAR))), Optional.empty())
    altarTemplate.create(blockId(WitcheryBlocks.creativeAltar).withPrefix("item/"), TextureMapping(), generators.output)
}

package net.msrandom.witchery.dreams.data.client

import net.minecraft.data.PackOutput
import net.minecraft.data.models.BlockModelGenerators
import net.minecraft.data.models.ItemModelGenerators
import net.minecraft.data.models.model.ModelTemplates
import net.msrandom.witchery.data.client.CustomModelProvider
import net.msrandom.witchery.dreams.block.DreamBlocks
import net.msrandom.witchery.dreams.item.DreamItems
import kotlin.streams.asStream

class DreamsModelProvider(output: PackOutput) : CustomModelProvider(output) {
    override fun provideBlockModels(generators: BlockModelGenerators) {
        generators.skipAutoItemBlock(DreamBlocks.wormwoodCrop)
        generators.skipAutoItemBlock(DreamBlocks.minedrakeCrop)
        generators.skipAutoItemBlock(DreamBlocks.wispyCotton)

        generators.skipAutoItemBlock(DreamBlocks.spinningWheel)
        generators.skipAutoItemBlock(DreamBlocks.fastingDreamWeaver)
        generators.skipAutoItemBlock(DreamBlocks.fleetFootDreamWeaver)
        generators.skipAutoItemBlock(DreamBlocks.intensityDreamWeaver)
        generators.skipAutoItemBlock(DreamBlocks.ironArmDreamWeaver)
        generators.skipAutoItemBlock(DreamBlocks.nightmaresDreamWeaver)
    }

    override fun provideItemModels(generators: ItemModelGenerators) {
        generators.generateFlatItem(DreamItems.rowanBarkBelt, ModelTemplates.FLAT_ITEM)
        generators.generateFlatItem(DreamItems.alderBarkBelt, ModelTemplates.FLAT_ITEM)
        generators.generateFlatItem(DreamItems.hawthornBarkBelt, ModelTemplates.FLAT_ITEM)
        generators.generateFlatItem(DreamItems.bitingBelt, ModelTemplates.FLAT_ITEM)
    }

    override fun requiredBlocks() = DreamBlocks.entries.asSequence().asStream()
}

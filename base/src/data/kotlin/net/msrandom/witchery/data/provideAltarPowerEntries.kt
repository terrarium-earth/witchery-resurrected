package net.msrandom.witchery.data

import net.minecraft.tags.BlockTags
import net.minecraft.tags.TagKey
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.msrandom.witchery.common.AltarPowerEntry
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryWoodTypes
import net.neoforged.neoforge.common.data.DataMapProvider

fun provideAltarPowerEntries(builder: DataMapProvider.Builder<AltarPowerEntry, Block>) {
    fun add(tag: TagKey<Block>, power: Int, limit: Int, replace: Boolean = false) {
        builder.add(tag, AltarPowerEntry(power, limit), replace)
    }

    fun add(block: Block, power: Int, limit: Int, replace: Boolean = false) {
        builder.add(block.builtInRegistryHolder(), AltarPowerEntry(power, limit), replace)
    }

    add(BlockTags.CROPS, 2, 4)
    add(BlockTags.SAPLINGS, 4, 20)
    add(BlockTags.LOGS, 2, 50)
    add(BlockTags.LEAVES, 3, 100)
    add(Blocks.GRASS_BLOCK, 2, 80)
    add(Blocks.DIRT, 1, 80)
    add(Blocks.FARMLAND, 1, 100)
    add(Blocks.SHORT_GRASS, 3, 50)
    add(BlockTags.FLOWERS, 4, 30)
    add(Blocks.WHEAT, 4, 20)
    add(Blocks.WATER, 1, 50)
    add(Blocks.RED_MUSHROOM, 3, 20)
    add(Blocks.BROWN_MUSHROOM, 3, 20)
    add(Blocks.CACTUS, 3, 50)
    add(Blocks.SUGAR_CANE, 3, 50)
    add(Blocks.PUMPKIN, 4, 20)
    add(Blocks.PUMPKIN_STEM, 3, 20)
    add(Blocks.BROWN_MUSHROOM_BLOCK, 3, 20)
    add(Blocks.RED_MUSHROOM_BLOCK, 3, 20)
    add(Blocks.MELON, 4, 20)
    add(Blocks.MELON_STEM, 3, 20)
    add(Blocks.VINE, 2, 50)
    add(Blocks.MYCELIUM, 1, 80)
    add(Blocks.DRAGON_EGG, 250, 1)
    add(WitcheryBlocks.DEMON_HEART, 40, 2)
    add(WitcheryBlocks.WALL_DEMON_HEART, 40, 2)
    add(Blocks.COCOA, 3, 20)
    add(Blocks.CARROTS, 4, 20, replace = true)
    add(Blocks.POTATOES, 4, 20, replace = true)
    add(WitcheryBlocks.belladonnaCrop, 4, 20, replace = true)
    add(WitcheryBlocks.mandrakeCrop, 4, 20, replace = true)
    add(WitcheryBlocks.artichokeCrop, 4, 20, replace = true)
    add(WitcheryBlocks.snowbellCrop, 4, 20, replace = true)
    add(WitcheryBlocks.EMBER_MOSS, 4, 20)
    add(WitcheryWoodTypes.ROWAN.leaves, 4, 50, replace = true)
    add(WitcheryWoodTypes.ALDER.leaves, 4, 50, replace = true)
    add(WitcheryWoodTypes.HAWTHORN.leaves, 4, 50, replace = true)
    add(WitcheryWoodTypes.ROWAN.log, 3, 100, replace = true)
    add(WitcheryWoodTypes.ALDER.log, 3, 100, replace = true)
    add(WitcheryWoodTypes.HAWTHORN.log, 3, 100, replace = true)
    add(WitcheryBlocks.SPANISH_MOSS, 3, 20)
    add(WitcheryBlocks.GLINT_WEED, 2, 20)

    /*
        add(WitcheryBlocks.CRITTER_SNARE, 2, 10);
        add(WitcheryBlocks.BLOOD_POPPY, 2, 10);
        add(WitcheryBlocks.GRASSPER, 2, 10);
        add(WitcheryBlocks.WISPY_COTTON, 3, 20);
    */
}

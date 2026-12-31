package net.msrandom.witchery.data.tags

import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.tags.BlockTags
import net.minecraft.tags.TagKey
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.TileEntityKettle
import net.msrandom.witchery.block.wood.WitcheryWoodType
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.tags.WitcheryTags
import net.msrandom.witchery.init.WitcheryWoodTypes
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.data.BlockTagsProvider
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

@JvmField
val LOW_HEAT_SOURCE: TagKey<Block> = TagKey.create(Registries.BLOCK, WitcheryResurrected.identifier("heat_sources/low"))

@JvmField
val NORMAL_HEAT_SOURCE: TagKey<Block> = TagKey.create(Registries.BLOCK, WitcheryResurrected.identifier("heat_sources/normal"))

@JvmField
val HIGH_HEAT_SOURCE: TagKey<Block> = TagKey.create(Registries.BLOCK, WitcheryResurrected.identifier("heat_sources/high"))

private val NORMAL_OR_BETTER_HEAT_SOURCE = TagKey.create(Registries.BLOCK, WitcheryResurrected.identifier("heat_sources/normal_or_better"))

class WitcheryBlockTagsProvider(
    output: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper?
) : BlockTagsProvider(output, lookupProvider, WitcheryResurrected.MOD_ID, existingFileHelper) {
    fun WitcheryWoodType.addBlockTags() {
        tag(BlockTags.PLANKS).add(planks)
        tag(BlockTags.WOODEN_BUTTONS).add(button)
        tag(BlockTags.WOODEN_STAIRS).add(stairs)
        tag(BlockTags.WOODEN_SLABS).add(slab)
        tag(BlockTags.WOODEN_FENCES).add(fence)
        tag(BlockTags.WOODEN_PRESSURE_PLATES).add(pressurePlate)
        tag(BlockTags.WOODEN_TRAPDOORS).add(trapdoor)
        tag(BlockTags.SAPLINGS).add(sapling)
        tag(BlockTags.LOGS_THAT_BURN).add(log)
        tag(WitcheryTags.MAGICAL_LEAVES).add(leaves)
        tag(BlockTags.MINEABLE_WITH_AXE).add(wood, strippedWood, strippedLog,)
        tag(BlockTags.SIGNS).add(sign, wallSign)
        tag(BlockTags.ALL_HANGING_SIGNS).add(hangingSign, wallHangingSign)

        tag(logsBlockTag).add(log, wood, strippedLog, strippedWood)
    }

    override fun addTags(provider: HolderLookup.Provider) {
        WitcheryWoodTypes.ROWAN.addBlockTags()
        WitcheryWoodTypes.ALDER.addBlockTags()
        WitcheryWoodTypes.HAWTHORN.addBlockTags()

        tag(BlockTags.WOODEN_DOORS).add(
            WitcheryBlocks.ROWAN_DOOR,
            WitcheryBlocks.ALDER_DOOR,
            WitcheryBlocks.DISGUISED_ALDER_DOOR,
            WitcheryBlocks.hawthornDoor,
        )

        tag(BlockTags.MINEABLE_WITH_HOE).add(
            WitcheryBlocks.WICKER_BUNDLE,
            WitcheryBlocks.BLOODIED_WICKER_BUNDLE
        )

        tag(WitcheryTags.CAN_BE_REPLACED_BY_CACTUS)
            .add(
                Blocks.CLAY,
                Blocks.GRASS_BLOCK,
                Blocks.SPONGE,
                Blocks.CACTUS,
            )
            .addTags(
                BlockTags.SNOW,
                BlockTags.DIRT,
                BlockTags.BASE_STONE_OVERWORLD,
                BlockTags.SAND,
            )

        tag(BlockTags.CROPS).add(
            WitcheryBlocks.artichokeCrop,
            WitcheryBlocks.belladonnaCrop,
            WitcheryBlocks.mandrakeCrop,
            WitcheryBlocks.snowbellCrop,
        )

        tag(BlockTags.LEAVES).addTag(WitcheryTags.MAGICAL_LEAVES)

        tag(WitcheryTags.CAN_BE_TRAPPED_PLANT_BLOCK)
            .addTags(BlockTags.SMALL_FLOWERS, WitcheryTags.SWEET_BERRY_BUSH)
            .add(Blocks.DEAD_BUSH)

        tag(WitcheryTags.SWEET_BERRY_BUSH).add(Blocks.SWEET_BERRY_BUSH)

        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(
            WitcheryBlocks.CANDELABRA_3,
            WitcheryBlocks.CANDELABRA_5,
            WitcheryBlocks.CANDELABRA_7,
            WitcheryBlocks.CANDELABRA_9,
            WitcheryBlocks.STATUE_GODDESS,
            WitcheryBlocks.WITCHES_OVEN,
            WitcheryBlocks.FUME_FUNNEL,
            WitcheryBlocks.FILTERED_FUME_FUNNEL,
            WitcheryBlocks.ALTAR,
            WitcheryBlocks.KETTLE,
            WitcheryBlocks.POPPET_SHELF,
            WitcheryBlocks.DISTILLERY,
            WitcheryBlocks.fluidCauldron
        )

        tag(BlockTags.MOB_INTERACTABLE_DOORS).add(WitcheryBlocks.ALDER_DOOR, WitcheryBlocks.DISGUISED_ALDER_DOOR)

        tag(NORMAL_OR_BETTER_HEAT_SOURCE).addTags(NORMAL_HEAT_SOURCE, HIGH_HEAT_SOURCE)
        tag(TileEntityKettle.HEAT_SOURCE).addTags(LOW_HEAT_SOURCE, NORMAL_OR_BETTER_HEAT_SOURCE)

        tag(LOW_HEAT_SOURCE).add(Blocks.CAMPFIRE, Blocks.LAVA)
        tag(NORMAL_HEAT_SOURCE).add(Blocks.FIRE, Blocks.SOUL_CAMPFIRE, Blocks.MAGMA_BLOCK)
        tag(HIGH_HEAT_SOURCE).add(Blocks.SOUL_FIRE)

        tag(Tags.Blocks.RELOCATION_NOT_SUPPORTED)
            .add(WitcheryBlocks.ALTAR)
            .add(WitcheryBlocks.STATUE_GODDESS)
            .add(WitcheryBlocks.VOID_BRAMBLE)

        tag(WitcheryTags.CHALK)
            .add(
                WitcheryBlocks.GLYPH_RITUAL,
                WitcheryBlocks.GLYPH_INFERNAL,
                WitcheryBlocks.GLYPH_OTHERWHERE,
                WitcheryBlocks.HEART_GLYPH,
            )

        tag(BlockTags.MINEABLE_WITH_AXE)
            .add(WitcheryBlocks.ENDER_BRAMBLE)
            .add(WitcheryBlocks.WILD_BRAMBLE)
    }
}

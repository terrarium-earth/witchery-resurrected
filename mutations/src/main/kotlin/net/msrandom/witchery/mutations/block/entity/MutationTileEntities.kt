package net.msrandom.witchery.mutations.block.entity

import net.msrandom.witchery.mutations.WitcheryMutations
import net.minecraft.world.level.block.entity.BlockEntityType
import net.msrandom.witchery.init.WitcheryTileEntities
import net.msrandom.witchery.mutations.block.MutationBlocks
import net.minecraft.core.registries.Registries
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue

object MutationTileEntities : ContentRegistrar<BlockEntityType<*>>(Registries.BLOCK_ENTITY_TYPE, WitcheryMutations.MOD_ID) {
    @JvmStatic
    val grassper: BlockEntityType<TileEntityGrassper> by WitcheryTileEntities.create("grassper", this) {
        BlockEntityType.Builder.of(::TileEntityGrassper, MutationBlocks.grassper)
    }

    @JvmStatic
    val leechChest: BlockEntityType<TileEntityLeechChest> by WitcheryTileEntities.create("leech_chest", this) {
        BlockEntityType.Builder.of(::TileEntityLeechChest, MutationBlocks.leechChest)
    }
}

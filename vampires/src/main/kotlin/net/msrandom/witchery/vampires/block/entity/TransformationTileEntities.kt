package net.msrandom.witchery.vampires.block.entity

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.core.registries.Registries
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.vampires.block.VampireBlocks

object TransformationTileEntities : ContentRegistrar<BlockEntityType<*>>(Registries.BLOCK_ENTITY_TYPE, WitcheryVampires.MOD_ID) {
    @JvmStatic
    val coffin: BlockEntityType<TileEntityCoffin> by register("coffin") {
        BlockEntityType.Builder.of(::TileEntityCoffin, *VampireBlocks.COFFINS.map { it.value.get() }.toTypedArray()).build(null)
    }
}

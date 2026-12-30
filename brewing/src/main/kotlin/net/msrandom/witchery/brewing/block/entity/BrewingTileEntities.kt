package net.msrandom.witchery.brewing.block.entity

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.core.registries.Registries
import net.minecraft.world.level.block.entity.BlockEntityType
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.brewing.block.BrewingBlocks
import net.msrandom.witchery.init.WitcheryTileEntities

object BrewingTileEntities : ContentRegistrar<BlockEntityType<*>>(Registries.BLOCK_ENTITY_TYPE, WitcheryBrewing.MOD_ID) {
    @JvmStatic
    val liquidBrew by WitcheryTileEntities.create("liquid_brew", this) {
        BlockEntityType.Builder.of(
            ::TileEntityLiquidBrew,
            BrewingBlocks.liquidBrew
        )
    }

    @JvmStatic
    val gasBrew by WitcheryTileEntities.create("gas_brew", this) {
        BlockEntityType.Builder.of(
            ::TileEntityGasBrew,
            BrewingBlocks.gasBrew,
        )
    }

    @JvmStatic
    val hold by WitcheryTileEntities.create("hold", this) {
        BlockEntityType.Builder.of(
            ::HoldBlockEntity,
            BrewingBlocks.temporaryHold,
        )
    }
}

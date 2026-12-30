package net.msrandom.witchery.dreams.block.entity

import net.msrandom.witchery.dreams.WitcheryDreams
import net.minecraft.core.registries.Registries
import net.minecraft.world.level.block.entity.BlockEntityType
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.dreams.block.DreamBlocks
import net.msrandom.witchery.init.WitcheryTileEntities
import net.msrandom.witchery.util.getValue

object DreamBlockEntities : ContentRegistrar<BlockEntityType<*>>(Registries.BLOCK_ENTITY_TYPE, WitcheryDreams.MOD_ID) {
    @JvmStatic
    val dreamWeaver by WitcheryTileEntities.create("dream_weaver", this) {
        BlockEntityType.Builder.of(::TileEntityDreamWeaver, DreamBlocks.fleetFootDreamWeaver, DreamBlocks.ironArmDreamWeaver, DreamBlocks.fastingDreamWeaver, DreamBlocks.nightmaresDreamWeaver, DreamBlocks.intensityDreamWeaver)
    }

    @JvmStatic
    val spinningWheel by WitcheryTileEntities.create("spinning_wheel", this) {
        BlockEntityType.Builder.of(::TileEntitySpinningWheel, DreamBlocks.spinningWheel)
    }
}

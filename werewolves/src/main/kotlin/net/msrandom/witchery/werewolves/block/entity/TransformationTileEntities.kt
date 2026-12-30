package net.msrandom.witchery.werewolves.block.entity

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.minecraft.core.registries.Registries
import net.minecraft.world.level.block.entity.BlockEntityType
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.init.WitcheryTileEntities
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.werewolves.block.WerewolvesBlocks

object TransformationTileEntities : ContentRegistrar<BlockEntityType<*>>(Registries.BLOCK_ENTITY_TYPE, WitcheryWerewolves.MOD_ID) {
    @JvmStatic
    val beartrap by WitcheryTileEntities.create("beartrap", ::TileEntityBeartrap, this, WerewolvesBlocks::beartrap, WerewolvesBlocks::wolftrap)

    @JvmStatic
    val wolfAltar by WitcheryTileEntities.create("wolf_altar", ::TileEntityWolfAltar, this, WerewolvesBlocks::wolfAltar)

    @JvmStatic
    val silverVat by WitcheryTileEntities.create("silver_vat", ::TileEntitySilverVat, this, WerewolvesBlocks::silverVat)
}

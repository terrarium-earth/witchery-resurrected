package net.msrandom.witchery.symbology.data

import net.msrandom.witchery.symbology.WitcherySymbology
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.tags.BlockTags
import net.minecraft.tags.TagKey
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.msrandom.witchery.symbology.spell.TemperSpellEffect
import net.neoforged.neoforge.common.data.DataMapProvider
import java.util.concurrent.CompletableFuture

val HARDENS_TO_STONE: TagKey<Block> = TagKey.create(Registries.BLOCK, WitcherySymbology.identifier("hardens_to_stone"))

class SymbologyDataMapProvider(packOutput: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>) : DataMapProvider(packOutput, lookupProvider) {
    override fun gather(provider: HolderLookup.Provider) {
        builder(TemperSpellEffect.HARDENED_FORM_DATA_MAP)
            .add(HARDENS_TO_STONE, Blocks.STONE, false)
            .add(Blocks.COBBLED_DEEPSLATE.builtInRegistryHolder(), Blocks.DEEPSLATE, false)
            .add(BlockTags.WOODEN_DOORS, Blocks.IRON_DOOR, false)
            .add(Blocks.CLAY.builtInRegistryHolder(), Blocks.TERRACOTTA, false)
    }
}

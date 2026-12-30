package net.msrandom.witchery.brewing.data

import com.mojang.datafixers.util.Either
import net.minecraft.core.HolderLookup
import net.minecraft.core.HolderSet
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.tags.BlockTags
import net.minecraft.util.random.Weight
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.block.Blocks
import net.msrandom.witchery.brewing.actions.effects.IceWorldBrewEffect
import net.msrandom.witchery.brewing.actions.effects.PulverizationBrewEffect
import net.msrandom.witchery.brewing.actions.effects.RaisingBrewEffect
import net.msrandom.witchery.brewing.block.BrewingBlocks
import net.msrandom.witchery.data.tags.HAS_DESERT_STRUCTURES
import net.msrandom.witchery.data.tags.HAS_SNOWY_STRUCTURES
import net.msrandom.witchery.data.tags.HAS_STRAW_MAN_COLD
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.tags.LateBound
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.data.DataMapProvider
import net.neoforged.neoforge.registries.holdersets.AnyHolderSet
import net.neoforged.neoforge.registries.holdersets.NotHolderSet
import java.util.concurrent.CompletableFuture

class BrewingDataMapProvider(packOutput: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>) : DataMapProvider(packOutput, lookupProvider) {
    override fun gather(provider: HolderLookup.Provider) {
        val biomes = provider.lookupOrThrow(Registries.BIOME)

        val hotBiomes = biomes.getOrThrow(Tags.Biomes.IS_HOT)
        val coldBiomes = biomes.getOrThrow(Tags.Biomes.IS_COLD)

        builder(PulverizationBrewEffect.PULVERISED_FORM_DATA_MAP)
            .add(
                Blocks.STONE.builtInRegistryHolder(),
                Either.left(Blocks.COBBLESTONE),
                false,
            )
            .add(
                Blocks.DEEPSLATE.builtInRegistryHolder(),
                Either.left(Blocks.COBBLED_DEEPSLATE),
                false,
            )
            .add(
                Blocks.COBBLESTONE.builtInRegistryHolder(),
                Either.left(Blocks.GRAVEL),
                false,
            )
            .add(
                Blocks.COBBLED_DEEPSLATE.builtInRegistryHolder(),
                Either.left(Blocks.GRAVEL),
                false,
            )
            .add(
                Blocks.GRAVEL.builtInRegistryHolder(),
                Either.left(Blocks.CLAY),
                false,
            )
            .add(
                Blocks.SANDSTONE.builtInRegistryHolder(),
                Either.left(Blocks.SAND),
                false,
            )
            .add(
                Blocks.CLAY.builtInRegistryHolder(),
                Either.right(PulverizationBrewEffect.FinalPulverisedForm(true)),
                false,
            )
            .add(
                Blocks.SAND.builtInRegistryHolder(),
                Either.right(PulverizationBrewEffect.FinalPulverisedForm(true)),
                false,
            )

        builder(IceWorldBrewEffect.ICE_FORM_DATA_MAP)
            .add(
                BlockTags.DIRT,
                Blocks.SNOW_BLOCK,
                false,
            )
            .add(
                BlockTags.SAND,
                Blocks.SNOW_BLOCK,
                false,
            )
            .add(
                BlockTags.LOGS,
                Blocks.PACKED_ICE,
                false,
            )
            .add(
                Tags.Blocks.COBBLESTONES,
                Blocks.PACKED_ICE,
                false,
            )
            .add(
                BlockTags.WOODEN_PRESSURE_PLATES,
                BrewingBlocks.perpetualIcePressurePlate,
                false,
            )
            .add(
                BlockTags.STONE_PRESSURE_PLATES,
                BrewingBlocks.perpetualIcePressurePlate,
                false,
            )
            .add(
                BlockTags.WOODEN_DOORS,
                BrewingBlocks.perpetualIceDoor,
                false,
            )
            .add(
                Tags.Blocks.FENCE_GATES,
                BrewingBlocks.perpetualIceFenceGate,
                false,
            )
            .add(
                Tags.Blocks.FENCES,
                BrewingBlocks.perpetualIceFence,
                false,
            )
            .add(
                BlockTags.WALLS,
                BrewingBlocks.perpetualIceFence,
                false,
            )
            .add(
                BlockTags.SLABS,
                BrewingBlocks.perpetualIceSlab,
                false,
            )
            .add(
                BlockTags.STAIRS,
                BrewingBlocks.perpetualIceStairs,
                false,
            )

        builder(RaisingBrewEffect.SUMMONS_DATA_MAP)
            .add(
                EntityType.ZOMBIE.builtInRegistryHolder(),
                LateBound(
                    RaisingBrewEffect.RaisingSummon(
                        NotHolderSet(
                            null,
                            hotBiomes,
                        ),
                        Weight.of(20),
                    )
                ),
                false,
            )
            .add(
                EntityType.HUSK.builtInRegistryHolder(),
                LateBound(
                    RaisingBrewEffect.RaisingSummon(
                        hotBiomes,
                        Weight.of(20),
                    )
                ),
                false,
            )
            .add(
                EntityType.SKELETON.builtInRegistryHolder(),
                LateBound(
                    RaisingBrewEffect.RaisingSummon(
                        NotHolderSet(
                            null,
                            coldBiomes,
                        ),
                        Weight.of(12),
                    )
                ),
                false,
            )
            .add(
                EntityType.STRAY.builtInRegistryHolder(),
                LateBound(
                    RaisingBrewEffect.RaisingSummon(
                        coldBiomes,
                        Weight.of(12),
                    )
                ),
                false,
            )
            .add(
                EntityType.ZOMBIFIED_PIGLIN.builtInRegistryHolder(),
                LateBound(
                    RaisingBrewEffect.RaisingSummon(
                        AnyHolderSet(null),
                        Weight.of(1),
                    )
                ),
                false,
            )
    }
}

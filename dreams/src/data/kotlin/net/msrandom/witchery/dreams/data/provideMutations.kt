package net.msrandom.witchery.dreams.data

import net.msrandom.witchery.dreams.WitcheryDreams
import com.mojang.datafixers.util.Either
import net.minecraft.advancements.critereon.EntityPredicate
import net.minecraft.advancements.critereon.FluidPredicate
import net.minecraft.advancements.critereon.LocationPredicate
import net.minecraft.advancements.critereon.StatePropertiesPredicate
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.resources.ResourceKey
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.CropBlock
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.material.Fluids
import net.msrandom.witchery.dreams.block.DreamBlocks
import net.msrandom.witchery.dreams.item.DreamItems
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.mutations.*
import net.msrandom.witchery.mutations.Pattern.Companion.Pattern
import net.msrandom.witchery.mutations.block.MutationBlocks
import net.msrandom.witchery.mutations.data.grassperPredicate
import java.util.*

fun provideMutations(context: BootstrapContext<MutationPattern>) {
    fun register(name: String, pattern: MutationPattern) {
        context.register(ResourceKey.create(MutationPattern.REGISTRY, WitcheryDreams.identifier(name)), pattern)
    }

    register(
        "minedrake",
        MutationPattern(
            Pattern(
                mapOf(
                    'G' to PatternElement.Data(
                        Either.right(MutationPattern.CompoundBlockPredicate.Data(listOf('C', 'F', 'M', 'M'))),
                        StateBlockReplacement(MutationBlocks.grassper.defaultBlockState(), Optional.empty()),
                    ),
                    'S' to PatternElement.Data(
                        Either.left(
                            MutationPattern.MatchingBlockPredicate(
                                WitcheryBlocks.mandrakeCrop,
                                properties = StatePropertiesPredicate.Builder.properties()
                                    .hasProperty(BlockStateProperties.AGE_4, 4),
                            ),
                        ),
                        StateBlockReplacement(DreamBlocks.minedrakeCrop.defaultBlockState(), Optional.empty()),
                    ),
                    'W' to PatternElement.Data(
                        Either.left(MutationPattern.MatchingBlockPredicate(Blocks.COBWEB)),
                    ),
                    'M' to PatternElement.Data(
                        Either.left(grassperPredicate(WitcheryIngredientItems.mutandisExtremis)),
                    ),
                    'C' to PatternElement.Data(
                        Either.left(grassperPredicate(WitcheryIngredientItems.CHARGED_ATTUNED_STONE)),
                    ),
                    'F' to PatternElement.Data(
                        Either.left(
                            grassperPredicate(DreamItems.focusedWill),
                        ),
                    ),
                    'L' to PatternElement.Data(
                        Either.left(
                            MutationPattern.MatchingBlockPredicate(
                                LocationPredicate.Builder.location().setFluid(FluidPredicate.Builder.fluid().of(Fluids.WATER)).build()
                            ),
                        ),
                        PreserveBlockReplacement,
                    ),
                ),
                Pattern.PatternData(
                    Optional.of(listOf("   ", " L ", "   ")),
                    listOf("GSG", "SWS", "GSG"),
                    Optional.empty(),
                ),
            ),
            entities = listOf(
                EntityPredicate.Builder.entity().of(EntityType.CREEPER).build(),
                EntityPredicate.Builder.entity().of(WitcheryEntities.mandrake).build(),
            ),
            sound = Optional.of(SoundEvents.SLIME_JUMP),
            particle = Optional.of(ParticleTypes.ITEM_SLIME),
        )
    )

    register(
        "wormwood",
        MutationPattern(
            Pattern(
                mapOf(
                    'W' to PatternElement.Data(
                        Either.left(
                            MutationPattern.MatchingBlockPredicate(
                                LocationPredicate.Builder.location().setFluid(FluidPredicate.Builder.fluid().of(Fluids.WATER)).build()
                            ),
                        ),
                        PreserveBlockReplacement,
                    ),
                    'S' to PatternElement.Data(
                        Either.left(
                            MutationPattern.MatchingBlockPredicate(
                                Blocks.WHEAT,
                                StatePropertiesPredicate.Builder.properties().hasProperty(CropBlock.AGE, CropBlock.MAX_AGE),
                            ),
                        ),
                        StateBlockReplacement(DreamBlocks.wormwoodCrop.defaultBlockState(), Optional.empty()),
                    ),
                    'C' to PatternElement.Data(
                        Either.left(
                            MutationPattern.MatchingBlockPredicate(DreamBlocks.wispyCotton),
                        ),
                    ),
                ),
                Pattern.PatternData(
                    Optional.of(listOf("W W", "   ", "W W")),
                    listOf(" C ", "CSC", " C "),
                    Optional.empty(),
                ),
            ),
            sound = Optional.of(SoundEvents.SLIME_JUMP),
            particle = Optional.of(ParticleTypes.ITEM_SLIME),
        )
    )
}

package net.msrandom.witchery.mutations.data

import com.mojang.datafixers.util.Either
import net.minecraft.advancements.critereon.EntityPredicate
import net.minecraft.advancements.critereon.FluidPredicate
import net.minecraft.advancements.critereon.LocationPredicate
import net.minecraft.advancements.critereon.StatePropertiesPredicate
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.Registries
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.resources.ResourceKey
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.FluidTags
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.CocoaBlock
import net.minecraft.world.level.material.Fluids
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryWoodTypes
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.mutations.*
import net.msrandom.witchery.mutations.Pattern.Companion.Pattern
import net.msrandom.witchery.mutations.block.BlockCritterSnare
import net.msrandom.witchery.mutations.block.MutationBlocks
import net.msrandom.witchery.mutations.entity.MutationEntities
import net.msrandom.witchery.mutations.entity.TrappedInCritterSnareSubPredicate
import java.util.*

fun grassperPredicate(item: Item) = MutationPattern.MatchingBlockPredicate(
    MutationBlocks.grassper,
    nbt = Optional.of(CompoundTag().apply {
        put("Item", CompoundTag().apply {
            putString("id", item.builtInRegistryHolder().key().location().toString())
        })
    }),
)

fun provideMutations(context: BootstrapContext<MutationPattern>) {
    fun register(name: String, pattern: MutationPattern) {
        context.register(ResourceKey.create(MutationPattern.REGISTRY, WitcheryMutations.identifier(name)), pattern)
    }

    val anyWater = LocationPredicate.Builder.location()
        .setFluid(FluidPredicate.Builder.fluid().of(context.lookup(Registries.FLUID).getOrThrow(FluidTags.WATER)))
        .build()

    val waterSource = LocationPredicate.Builder.location()
        .setFluid(FluidPredicate.Builder.fluid().of(Fluids.WATER))
        .build()

    register(
        "blood_poppy",
        MutationPattern(
            Pattern(
                mapOf(
                    'C' to PatternElement.Data(
                        Either.left(
                            MutationPattern.MatchingBlockPredicate(
                                MutationBlocks.leechChest,
                                nbt = Optional.of(CompoundTag().apply {
                                    put("Items", ListTag())
                                }),
                            ),
                        ),
                    ),
                    'F' to PatternElement.Data(
                        Either.left(MutationPattern.MatchingBlockPredicate(Blocks.POPPY)),
                        StateBlockReplacement(MutationBlocks.bloodPoppy.defaultBlockState(), Optional.empty()),
                    ),
                    'W' to PatternElement.Data(
                        Either.left(
                            MutationPattern.MatchingBlockPredicate(anyWater),
                        ),
                        PreserveBlockReplacement,
                    ),
                ),
                Pattern.PatternData(
                    Optional.of(listOf("   ", " W ", "   ")),
                    listOf(" F ", "FCF", " F "),
                    Optional.empty(),
                ),
            ),
            sound = Optional.of(SoundEvents.SLIME_JUMP),
            particle = Optional.of(ParticleTypes.ITEM_SLIME),
        )
    )

    register(
        "clay",
        MutationPattern(
            Pattern(
                mapOf(
                    'C' to PatternElement.Data(
                        replacement = StateBlockReplacement(Blocks.CLAY.defaultBlockState(), Optional.empty()),
                    ),
                    'D' to PatternElement.Data(
                        Either.left(MutationPattern.MatchingBlockPredicate(Blocks.DIRT)),
                        StateBlockReplacement(Blocks.CLAY.defaultBlockState(), Optional.empty()),
                    ),
                    'W' to PatternElement.Data(
                        Either.left(MutationPattern.MatchingBlockPredicate(anyWater)),
                    ),
                ),
                Pattern.PatternData(
                    Optional.empty(),
                    listOf(" C ", "CDC", " C "),
                    Optional.of(listOf("   ", " W ", "   ")),
                ),
            ),
        )
    )

    register(
        "critter_snare",
        MutationPattern(
            Pattern(
                mapOf(
                    'C' to PatternElement.Data(
                        Either.left(MutationPattern.MatchingBlockPredicate(Blocks.COBWEB)),
                    ),
                    'S' to PatternElement.Data(
                        Either.left(MutationPattern.MatchingBlockPredicate(WitcheryWoodTypes.ALDER.sapling)),
                        StateBlockReplacement(MutationBlocks.critterSnare.defaultBlockState(), Optional.empty()),
                    ),
                    'W' to PatternElement.Data(
                        Either.left(
                            MutationPattern.MatchingBlockPredicate(waterSource),
                        ),
                        PreserveBlockReplacement,
                    ),
                ),
                Pattern.PatternData(
                    Optional.of(listOf("   ", " W ", "   ")),
                    listOf(" S ", "SCS", " S "),
                    Optional.empty(),
                ),
            ),
            entities = listOf(EntityPredicate.Builder.entity().of(EntityType.ZOMBIE).build()),
            sound = Optional.of(SoundEvents.SLIME_JUMP),
            particle = Optional.of(ParticleTypes.ITEM_SLIME),
        )
    )

    register(
        "ender_bramble",
        MutationPattern(
            Pattern(
                mapOf(
                    'G' to PatternElement.Data(
                        Either.left(grassperPredicate(Items.ENDER_PEARL)),
                        StateBlockReplacement(MutationBlocks.grassper.defaultBlockState(), Optional.empty()),
                    ),
                    'S' to PatternElement.Data(
                        Either.left(MutationPattern.MatchingBlockPredicate(WitcheryBlocks.SPANISH_MOSS)),
                    ),
                    'R' to PatternElement.Data(
                        Either.left(MutationPattern.MatchingBlockPredicate(Blocks.SUGAR_CANE)),
                        PreserveBlockReplacement,
                    ),
                    'L' to PatternElement.Data(
                        Either.left(
                            MutationPattern.MatchingBlockPredicate(waterSource),
                        ),
                        PreserveBlockReplacement,
                    ),
                ),
                Pattern.PatternData(
                    Optional.of(listOf(" L ", "L L", " L ")),
                    listOf("GSG", "SRS", "GSG"),
                    Optional.empty(),
                ),
            ),
            postReplacements = Optional.of(
                MutationPattern.PostReplacements(
                    MutationPattern.MatchingBlockPredicate(Blocks.SUGAR_CANE),
                    Optional.of(
                        StateBlockReplacement(
                            WitcheryBlocks.ENDER_BRAMBLE.defaultBlockState(),
                            Optional.empty()
                        )
                    ),
                    15,
                )
            ),
            sound = Optional.of(SoundEvents.SLIME_JUMP),
            particle = Optional.of(ParticleTypes.ITEM_SLIME),
        )
    )

    register(
        "grass",
        MutationPattern(
            Pattern(
                mapOf(
                    'M' to PatternElement.Data(
                        Either.left(MutationPattern.MatchingBlockPredicate(Blocks.MYCELIUM)),
                        StateBlockReplacement(Blocks.GRASS_BLOCK.defaultBlockState(), Optional.empty()),
                    ),
                ),
                Pattern.PatternData(
                    Optional.empty(),
                    listOf("   ", " M ", "   "),
                    Optional.empty(),
                ),
            ),
            sound = Optional.of(SoundEvents.SLIME_JUMP),
            particle = Optional.of(ParticleTypes.INSTANT_EFFECT),
        )
    )

    register(
        "grassper",
        MutationPattern(
            Pattern(
                mapOf(
                    'C' to PatternElement.Data(
                        Either.left(
                            MutationPattern.MatchingBlockPredicate(
                                Blocks.CHEST,
                                nbt = Optional.of(CompoundTag().apply {
                                    put("Items", ListTag())
                                }),
                            ),
                        ),
                    ),
                    'G' to PatternElement.Data(
                        Either.left(MutationPattern.MatchingBlockPredicate(Blocks.SHORT_GRASS)),
                        StateBlockReplacement(MutationBlocks.grassper.defaultBlockState(), Optional.empty()),
                    ),
                    'W' to PatternElement.Data(
                        Either.left(
                            MutationPattern.MatchingBlockPredicate(waterSource),
                        ),
                        PreserveBlockReplacement,
                    ),
                ),
                Pattern.PatternData(
                    Optional.of(listOf("   ", " W ", "   ")),
                    listOf(" G ", "GCG", " G "),
                    Optional.empty(),
                ),
            ),
            sound = Optional.of(SoundEvents.SLIME_JUMP),
            particle = Optional.of(ParticleTypes.ITEM_SLIME),
        )
    )

    register(
        "leech_chest",
        MutationPattern(
            Pattern(
                mapOf(
                    'W' to PatternElement.Data(
                        Either.left(
                            MutationPattern.MatchingBlockPredicate(waterSource),
                        ),
                        PreserveBlockReplacement,
                    ),
                    'V' to PatternElement.Data(
                        Either.left(MutationPattern.MatchingBlockPredicate(Blocks.VINE)),
                    ),
                    'C' to PatternElement.Data(
                        Either.left(
                            MutationPattern.MatchingBlockPredicate(
                                Blocks.TRAPPED_CHEST,
                                nbt = Optional.of(CompoundTag().apply {
                                    put("Items", ListTag())
                                }),
                            ),
                        ),
                        StateBlockReplacement(MutationBlocks.leechChest.defaultBlockState(), Optional.empty()),
                    ),
                ),
                Pattern.PatternData(
                    Optional.of(listOf(" W ", "W W", " W ")),
                    listOf(" V ", "VCV", " V "),
                    Optional.empty(),
                ),
            ),
            sound = Optional.of(SoundEvents.SLIME_JUMP),
            particle = Optional.of(ParticleTypes.ITEM_SLIME),
        )
    )

    register(
        "mycelium",
        MutationPattern(
            Pattern(
                mapOf(
                    'G' to PatternElement.Data(
                        Either.left(MutationPattern.MatchingBlockPredicate(Blocks.GRASS_BLOCK)),
                        StateBlockReplacement(Blocks.MYCELIUM.defaultBlockState(), Optional.empty()),
                    ),
                ),
                Pattern.PatternData(
                    Optional.empty(),
                    listOf("   ", " G ", "   "),
                    Optional.empty(),
                ),
            ),
            sound = Optional.of(SoundEvents.SLIME_JUMP),
            particle = Optional.of(ParticleTypes.INSTANT_EFFECT),
        )
    )

    register(
        "owl",
        MutationPattern(
            Pattern(
                mapOf(
                    'G' to PatternElement.Data(
                        Either.right(MutationPattern.CompoundBlockPredicate.Data(listOf('C', 'M', 'M', 'M'))),
                        StateBlockReplacement(MutationBlocks.grassper.defaultBlockState(), Optional.empty()),
                    ),
                    'B' to PatternElement.Data(
                        Either.left(
                            MutationPattern.MatchingBlockPredicate(
                                MutationBlocks.critterSnare,
                                properties = StatePropertiesPredicate.Builder.properties()
                                    .hasProperty(BlockCritterSnare.CLOSED, true),
                                entities = listOf(
                                    EntityPredicate.Builder.entity().of(EntityType.PARROT)
                                        .subPredicate(TrappedInCritterSnareSubPredicate(true)).build(),
                                ),
                            ),
                        ),
                        EntityBlockReplacement(MutationEntities.owl),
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
                    'L' to PatternElement.Data(
                        Either.left(
                            MutationPattern.MatchingBlockPredicate(waterSource),
                        ),
                        PreserveBlockReplacement,
                    ),
                ),
                Pattern.PatternData(
                    Optional.of(listOf("   ", " L ", "   ")),
                    listOf("GBG", "BWB", "GBG"),
                    Optional.empty(),
                ),
            ),
            entities = listOf(
                EntityPredicate.Builder.entity().of(EntityType.WOLF).build(),
            ),
            sound = Optional.of(SoundEvents.SLIME_JUMP),
            particle = Optional.of(ParticleTypes.ITEM_SLIME),
        )
    )

    register(
        "parasytic_louse",
        MutationPattern(
            Pattern(
                mapOf(
                    'G' to PatternElement.Data(
                        Either.right(MutationPattern.CompoundBlockPredicate.Data(listOf('C', 'T', 'M', 'M'))),
                        StateBlockReplacement(MutationBlocks.grassper.defaultBlockState(), Optional.empty()),
                    ),
                    'W' to PatternElement.Data(
                        Either.left(MutationPattern.MatchingBlockPredicate(Blocks.LILY_PAD)),
                    ),
                    'F' to PatternElement.Data(
                        Either.left(
                            MutationPattern.MatchingBlockPredicate(
                                MutationBlocks.critterSnare,
                                properties = StatePropertiesPredicate.Builder.properties()
                                    .hasProperty(BlockCritterSnare.CLOSED, true),
                                entities = listOf(
                                    EntityPredicate.Builder.entity().of(EntityType.SILVERFISH)
                                        .subPredicate(TrappedInCritterSnareSubPredicate(true)).build(),
                                ),
                            ),
                        ),
                        EntityBlockReplacement(MutationEntities.parasyticLouse),
                    ),
                    'M' to PatternElement.Data(
                        Either.left(grassperPredicate(WitcheryIngredientItems.mutandisExtremis)),
                    ),
                    'C' to PatternElement.Data(
                        Either.left(grassperPredicate(WitcheryIngredientItems.CHARGED_ATTUNED_STONE)),
                    ),
                    'T' to PatternElement.Data(
                        Either.left(grassperPredicate(WitcheryIngredientItems.DOG_TONGUE)),
                    ),
                    'L' to PatternElement.Data(
                        Either.left(
                            MutationPattern.MatchingBlockPredicate(waterSource),
                        ),
                        PreserveBlockReplacement,
                    ),
                ),
                Pattern.PatternData(
                    Optional.of(listOf(" L ", "L L", " L ")),
                    listOf("GWG", "WFW", "GWG"),
                    Optional.empty(),
                ),
            ),
            sound = Optional.of(SoundEvents.SLIME_JUMP),
            particle = Optional.of(ParticleTypes.ITEM_SLIME),
        )
    )

    register(
        "newt",
        MutationPattern(
            Pattern(
                mapOf(
                    'G' to PatternElement.Data(
                        Either.right(MutationPattern.CompoundBlockPredicate.Data(listOf('C', 'M', 'M', 'M'))),
                        StateBlockReplacement(MutationBlocks.grassper.defaultBlockState(), Optional.empty()),
                    ),
                    'S' to PatternElement.Data(
                        Either.left(
                            MutationPattern.MatchingBlockPredicate(
                                MutationBlocks.critterSnare,
                                properties = StatePropertiesPredicate.Builder.properties()
                                    .hasProperty(BlockCritterSnare.CLOSED, true),
                                entities = listOf(
                                    EntityPredicate.Builder.entity().of(EntityType.SLIME).subPredicate(TrappedInCritterSnareSubPredicate(true)).build(),
                                ),
                            ),
                        ),
                        EntityBlockReplacement(MutationEntities.newt),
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
                    'L' to PatternElement.Data(
                        Either.left(
                            MutationPattern.MatchingBlockPredicate(waterSource),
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
                EntityPredicate.Builder.entity().of(EntityType.AXOLOTL).build(),
            ),
            sound = Optional.of(SoundEvents.SLIME_JUMP),
            particle = Optional.of(ParticleTypes.ITEM_SLIME),
        )
    )

    register(
        "wild_bramble",
        MutationPattern(
            Pattern(
                mapOf(
                    'G' to PatternElement.Data(
                        Either.right(MutationPattern.CompoundBlockPredicate.Data(listOf('W', 'W', 'B', 'B'))),
                        StateBlockReplacement(MutationBlocks.grassper.defaultBlockState(), Optional.empty()),
                    ),
                    'S' to PatternElement.Data(
                        Either.left(MutationPattern.MatchingBlockPredicate(WitcheryBlocks.SPANISH_MOSS)),
                    ),
                    'C' to PatternElement.Data(
                        Either.left(MutationPattern.MatchingBlockPredicate(Blocks.CACTUS)),
                        PreserveBlockReplacement,
                    ),
                    'W' to PatternElement.Data(
                        Either.left(
                            grassperPredicate(Items.BONE_MEAL)
                        ),
                    ),
                    'B' to PatternElement.Data(
                        Either.left(grassperPredicate(Items.BLAZE_POWDER)),
                    ),
                    'L' to PatternElement.Data(
                        Either.left(
                            MutationPattern.MatchingBlockPredicate(waterSource),
                        ),
                        PreserveBlockReplacement,
                    ),
                ),
                Pattern.PatternData(
                    Optional.of(listOf(" L ", "L L", " L ")),
                    listOf("GSG", "SCS", "GSG"),
                    Optional.empty(),
                ),
            ),
            postReplacements = Optional.of(
                MutationPattern.PostReplacements(
                    MutationPattern.MatchingBlockPredicate(Blocks.CACTUS),
                    Optional.of(
                        StateBlockReplacement(
                            WitcheryBlocks.WILD_BRAMBLE.defaultBlockState(),
                            Optional.empty()
                        )
                    ),
                    4,
                )
            ),
            sound = Optional.of(SoundEvents.SLIME_JUMP),
            particle = Optional.of(ParticleTypes.ITEM_SLIME),
        )
    )

    register(
        "winged_monkey",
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
                                Blocks.COCOA,
                                properties = StatePropertiesPredicate.Builder.properties()
                                    .hasProperty(CocoaBlock.AGE, 2),
                            ),
                        ),
                    ),
                    'W' to PatternElement.Data(
                        Either.left(MutationPattern.MatchingBlockPredicate(Blocks.COBWEB)),
                        EntityBlockReplacement(MutationEntities.wingedMonkey),
                    ),
                    'M' to PatternElement.Data(
                        Either.left(grassperPredicate(WitcheryIngredientItems.mutandisExtremis)),
                    ),
                    'C' to PatternElement.Data(
                        Either.left(grassperPredicate(WitcheryIngredientItems.CHARGED_ATTUNED_STONE)),
                    ),
                    'F' to PatternElement.Data(
                        Either.left(grassperPredicate(Items.POPPY)),
                    ),
                    'L' to PatternElement.Data(
                        Either.left(
                            MutationPattern.MatchingBlockPredicate(waterSource),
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
                EntityPredicate.Builder.entity().of(EntityType.WOLF).build(),
                EntityPredicate.Builder.entity().of(MutationEntities.owl).build(),
            ),
            sound = Optional.of(SoundEvents.SLIME_JUMP),
            particle = Optional.of(ParticleTypes.ITEM_SLIME),
        )
    )
}

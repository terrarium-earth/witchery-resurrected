package net.msrandom.witchery.data

import net.minecraft.advancements.critereon.BlockPredicate
import net.minecraft.core.registries.Registries
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.resources.ResourceKey
import net.minecraft.tags.BlockTags
import net.minecraft.util.random.SimpleWeightedRandomList
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryWoodTypes
import net.msrandom.witchery.init.items.WitcheryBrewItems
import net.msrandom.witchery.init.items.WitcheryFumeItems
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.rite.Rite
import net.msrandom.witchery.rite.RiteSortingHints
import net.msrandom.witchery.rite.RitualCircle
import net.msrandom.witchery.rite.effect.RiteEffectNaturesPower
import net.msrandom.witchery.rite.effect.RiteEffectTransposeOres
import net.msrandom.witchery.rite.sacrifice.CopyDataSacrificedItemReturn
import net.msrandom.witchery.rite.sacrifice.ItemRiteSacrifice
import java.util.Optional

fun provideRites(context: BootstrapContext<Rite>) {
    val selfLookup = context.lookup(Rite.REGISTRY)
    val blocks = context.lookup(Registries.BLOCK)

    fun key(name: String) =
        ResourceKey.create(Rite.REGISTRY, WitcheryResurrected.identifier(name))

    fun ref(key: ResourceKey<Rite>) =
        selfLookup.getOrThrow(key)

    val oreTranspositionPredicates = RiteEffectTransposeOres.defaultOreTranspose(blocks, null)

    val oreTranspositionItemRequirements = listOf(
        ItemRiteSacrifice.ItemRequirement(
            Items.ENDER_PEARL,
        ),
        ItemRiteSacrifice.ItemRequirement(
            Items.IRON_INGOT,
        ),
        ItemRiteSacrifice.ItemRequirement(
            Items.BLAZE_POWDER,
        ),
        ItemRiteSacrifice.ItemRequirement(
            WitcheryFumeItems.DIAMOND_VAPOR,
        ),
        ItemRiteSacrifice.ItemRequirement(
            WitcheryIngredientItems.CHARGED_ATTUNED_STONE,
            CopyDataSacrificedItemReturn(WitcheryIngredientItems.ATTUNED_STONE),
        ),
    )

    val oreTransposition = Rite(
        Rite.TranslationKey.Inferred,
        Rite.TranslationKey.Inferred,
        WitcheryResurrected.identifier("transposition"),
        RiteSortingHints(
            Optional.of(ref(key("entity_transposition"))),
            Optional.of(ref(key("sanctity"))),
        ),
        false,
        listOf(ItemRiteSacrifice(oreTranspositionItemRequirements)),
        emptyList(),
        listOf(
            RitualCircle.ritualBig(WitcheryBlocks.GLYPH_OTHERWHERE),
        ),
        listOf(
            RiteEffectTransposeOres(
                8,
                mapOf(
                    0 to oreTranspositionPredicates[0],
                    3 to oreTranspositionPredicates[1],
                    6 to oreTranspositionPredicates[2],
                ),
            )
        ),
    )

    context.register(key("ore_transposition"), oreTransposition)

    // TODO Maybe have a similar system to mutandis so important plants have a higher chance while tags add however many entries they want?
    val naturesPowerBlocks = SimpleWeightedRandomList.builder<BlockState>()
        .add(Blocks.OAK_SAPLING.defaultBlockState())
        .add(Blocks.SPRUCE_SAPLING.defaultBlockState())
        .add(Blocks.BIRCH_SAPLING.defaultBlockState())
        .add(Blocks.JUNGLE_SAPLING.defaultBlockState())
        .add(Blocks.ACACIA_SAPLING.defaultBlockState())
        .add(Blocks.DARK_OAK_SAPLING.defaultBlockState())
        .add(WitcheryWoodTypes.ROWAN.sapling.defaultBlockState())
        .add(WitcheryWoodTypes.ALDER.sapling.defaultBlockState())
        .add(WitcheryWoodTypes.HAWTHORN.sapling.defaultBlockState())
        .add(WitcheryBlocks.EMBER_MOSS.defaultBlockState())
        .add(Blocks.SHORT_GRASS.defaultBlockState(), 7)
        .add(Blocks.FERN.defaultBlockState(), 7)
        .add(Blocks.BROWN_MUSHROOM.defaultBlockState())
        .add(Blocks.RED_MUSHROOM.defaultBlockState())
        .add(Blocks.DANDELION.defaultBlockState())
        .add(Blocks.POPPY.defaultBlockState())
        .add(Blocks.BLUE_ORCHID.defaultBlockState())
        .add(Blocks.ALLIUM.defaultBlockState())
        .add(Blocks.AZURE_BLUET.defaultBlockState())
        .add(Blocks.RED_TULIP.defaultBlockState())
        .add(Blocks.ORANGE_TULIP.defaultBlockState())
        .add(Blocks.WHITE_TULIP.defaultBlockState())
        .add(Blocks.PINK_TULIP.defaultBlockState())
        .add(Blocks.OXEYE_DAISY.defaultBlockState())
        .add(Blocks.CORNFLOWER.defaultBlockState())
        .add(Blocks.LILY_OF_THE_VALLEY.defaultBlockState())
        .add(Blocks.WITHER_ROSE.defaultBlockState())
        .add(Blocks.PUMPKIN.defaultBlockState())
        .add(Blocks.MELON.defaultBlockState())
        .add(WitcheryBlocks.GLINT_WEED.defaultBlockState())
        .build()

    val naturesPowerItemRequirements = listOf(
        ItemRiteSacrifice.ItemRequirement(WitcheryBrewItems.SPROUTING_BREW),
                ItemRiteSacrifice.ItemRequirement(WitcheryWoodTypes.ROWAN.sapling),
                ItemRiteSacrifice.ItemRequirement(WitcheryWoodTypes.ALDER.sapling),
                ItemRiteSacrifice.ItemRequirement(WitcheryWoodTypes.HAWTHORN.sapling),
                ItemRiteSacrifice.ItemRequirement(Items.OAK_SAPLING),
                ItemRiteSacrifice.ItemRequirement(Items.SPRUCE_SAPLING),
                ItemRiteSacrifice.ItemRequirement(Items.BIRCH_SAPLING),
                ItemRiteSacrifice.ItemRequirement(WitcheryIngredientItems.CHARGED_ATTUNED_STONE, replacement = CopyDataSacrificedItemReturn(WitcheryIngredientItems.ATTUNED_STONE)),
    )

    val naturesPower = Rite(
        Rite.TranslationKey.Inferred,
        Rite.TranslationKey.Inferred,
        WitcheryResurrected.identifier("nature"),
        RiteSortingHints(
            Optional.of(ref(key("portable_fertility"))),
            Optional.of(ref(key("broiling"))),
        ),
        false,
        listOf(ItemRiteSacrifice(naturesPowerItemRequirements)),
        emptyList(),
        listOf(RitualCircle.ritualMedium(WitcheryBlocks.GLYPH_OTHERWHERE)),
        listOf(
            RiteEffectNaturesPower(
                14,
                8,
                150,
                2,
                BlockPredicate.Builder.block().of(BlockTags.REPLACEABLE_BY_TREES).build(),
                naturesPowerBlocks,
            )
        ),
    )

    context.register(key("natures_power"), naturesPower)
}

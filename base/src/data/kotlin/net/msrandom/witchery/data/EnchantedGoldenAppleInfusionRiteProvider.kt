package net.msrandom.witchery.data

import net.minecraft.core.HolderLookup
import net.minecraft.core.RegistrySetBuilder
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.data.PackOutput
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.items.WitcheryBrewItems
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.rite.Rite
import net.msrandom.witchery.rite.RiteSortingHints
import net.msrandom.witchery.rite.RitualCircle
import net.msrandom.witchery.rite.effect.RiteEffectItemSummoning
import net.msrandom.witchery.rite.sacrifice.ItemRiteSacrifice
import net.msrandom.witchery.rite.sacrifice.PowerRiteSacrifice
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider
import java.util.concurrent.CompletableFuture

private fun bootstrap() = RegistrySetBuilder()
    .add(Rite.REGISTRY) {
        it.register(
            ResourceKey.create(Rite.REGISTRY, WitcheryResurrected.identifier("enchanted_golden_apple_infusion")),
            Rite(
                Rite.TranslationKey.Inferred,
                Rite.TranslationKey.Inferred,
                WitcheryResurrected.identifier("infusion"),
                RiteSortingHints.DEFAULT,
                false,
                listOf(
                    ItemRiteSacrifice(
                        listOf(
                            ItemRiteSacrifice.ItemRequirement(Items.GOLDEN_APPLE),
                            ItemRiteSacrifice.ItemRequirement(Items.GOLD_BLOCK),
                            ItemRiteSacrifice.ItemRequirement(WitcheryBrewItems.MYSTIC_UNGUENT),
                            ItemRiteSacrifice.ItemRequirement(WitcheryIngredientItems.toeOfFrog),
                        )
                    ),
                    PowerRiteSacrifice(3000),
                ),
                emptyList(),
                listOf(
                    RitualCircle.ritualSmall(WitcheryBlocks.GLYPH_RITUAL),
                    RitualCircle.ritualMedium(WitcheryBlocks.GLYPH_RITUAL),
                ),
                listOf(RiteEffectItemSummoning(ItemStack(Items.ENCHANTED_GOLDEN_APPLE), emptyList(), ParticleTypes.EFFECT, 0.5, 1.5, 0.3)),
            )
        )
    }

class EnchantedGoldenAppleInfusionRiteProvider(
    output: PackOutput,
    registries: CompletableFuture<HolderLookup.Provider>,
) : DatapackBuiltinEntriesProvider(output, registries, bootstrap(), setOf(WitcheryResurrected.MOD_ID))

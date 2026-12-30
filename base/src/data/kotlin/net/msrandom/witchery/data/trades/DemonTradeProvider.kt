package net.msrandom.witchery.data.trades

import com.mojang.datafixers.util.Pair
import net.minecraft.core.Holder
import net.minecraft.core.HolderSet
import net.minecraft.core.registries.Registries
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.resources.ResourceKey
import net.minecraft.tags.TagKey
import net.minecraft.util.Mth
import net.minecraft.util.random.SimpleWeightedRandomList
import net.minecraft.util.valueproviders.ConstantInt
import net.minecraft.util.valueproviders.UniformInt
import net.minecraft.world.item.EnchantedBookItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.enchantment.EnchantmentInstance
import net.minecraft.world.item.enchantment.LevelBasedValue
import net.minecraft.world.item.trading.ItemCost
import net.minecraft.world.item.trading.MerchantOffer
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.minecraft.world.level.storage.loot.functions.LootItemFunction
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.entity.trade.TradeCost
import net.msrandom.witchery.entity.trade.VillagerTrade
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.items.WitcheryBrewItems
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.world.loot.functions.LevelledRandomEnchantment
import java.util.Collections
import java.util.Optional

private fun key(path: String): ResourceKey<VillagerTrade> =
    ResourceKey.create(VillagerTrade.REGISTRY, WitcheryResurrected.identifier(path))

private fun tag(path: String): TagKey<VillagerTrade> =
    TagKey.create(VillagerTrade.REGISTRY, WitcheryResurrected.identifier(path))

val BLAZE_ROD_ENCHANTED_BOOK = key("blaze_rod_enchanted_book")
val MAGMA_CREAM_ENCHANTED_BOOK = key("magma_cream_enchanted_book")
val DIAMOND_ENCHANTED_BOOK = key("diamond_enchanted_book")
val EMERALD_ENCHANTED_BOOK = key("emerald_enchanted_book")
val GOLD_INGOT_ENCHANTED_BOOK = key("gold_ingot_enchanted_book")

val DEMON_ENCHANTED_BOOK = tag("demond_enchanted_book")

val BLAZE_ROD_SPECTRAL_DUST = key("blaze_rod_spectral_dust")
val MAGMA_CREAM_SPECTRAL_DUST = key("magma_cream_spectral_dust")
val DIAMOND_SPECTRAL_DUST = key("diamond_spectral_dust")
val EMERALD_SPECTRAL_DUST = key("emerald_spectral_dust")
val GOLD_INGOT_SPECTRAL_DUST = key("gold_ingot_spectral_dust")

val DEMON_SPECTRAL_DUST = tag("demon_spectral_dust")

val BLAZE_ROD_TONGUE_OF_DOG = key("blaze_rod_tongue_of_dog")
val MAGMA_CREAM_TONGUE_OF_DOG = key("magma_cream_tongue_of_dog")
val DIAMOND_TONGUE_OF_DOG = key("diamond_tongue_of_dog")
val EMERALD_TONGUE_OF_DOG = key("emerald_tongue_of_dog")
val GOLD_INGOT_TONGUE_OF_DOG = key("gold_ingot_tongue_of_dog")

val DEMON_TONGUE_OF_DOG = tag("demon_tongue_of_dog")

val BLAZE_ROD_REDSTONE_SOUP = key("blaze_rod_redstone_soup")
val MAGMA_CREAM_REDSTONE_SOUP = key("magma_cream_redstone_soup")
val DIAMOND_REDSTONE_SOUP = key("diamond_redstone_soup")
val EMERALD_REDSTONE_SOUP = key("emerald_redstone_soup")
val GOLD_INGOT_REDSTONE_SOUP = key("gold_ingot_redstone_soup")

val DEMON_REDSTONE_SOUP = tag("demon_redstone_soup")

val DIAMOND_GHAST_TEAR = key("diamond_ghast_tear")

val DIAMOND_ENDER_PEARL = key("diamond_ender_pearl")

val BLAZE_ROD_DEMON_HEART = key("blaze_rod_demon_heart")
val MAGMA_CREAM_DEMON_HEART = key("magma_cream_demon_heart")
val DIAMOND_DEMON_HEART = key("diamond_demon_heart")
val EMERALD_DEMON_HEART = key("emerald_demon_heart")
val GOLD_INGOT_DEMON_HEART = key("gold_ingot_demon_heart")

val DEMON_HEART = tag("demon_heart")

fun bootstrapDemonTrades(context: BootstrapContext<VillagerTrade>) {
    fun enchantFunction(minFactor: Float, minConstant: Float, maxFactor: Float, maxConstant: Float): LootItemFunction.Builder {
        return LootItemFunction.Builder {
            val standardMaximum = 64f

            val minLookup = List(255) { it * minFactor + minConstant }.filter { it < standardMaximum }
            val maxLookup = List(255) { it * maxFactor + maxConstant }.filter { it < standardMaximum }

            LevelledRandomEnchantment(
                emptyList(),
                0,
                HolderSet.empty(),
                Optional.of(
                    Pair.of(
                        LevelBasedValue.lookup(minLookup, LevelBasedValue.constant(standardMaximum)),
                        LevelBasedValue.lookup(maxLookup, LevelBasedValue.constant(standardMaximum)),
                    )
                )
            )
        }
    }

    fun chance(value: Float) = LootItemRandomChanceCondition.randomChance(value).build()

    fun register(key: ResourceKey<VillagerTrade>, trade: VillagerTrade.Builder) {
        context.register(key, trade.build())
    }

    val diamondChance = chance(0.456850f)
    val standardChance = chance(0.832963f)
    val commonChance = chance(0.999f)

    val diamondEnchantmentChance = chance(0.456850f)
    val standardEnchantmentChance = chance(0.832963f)
    val commonEnchantmentChance = chance(0.999f)

    val goldEnchantFunction = enchantFunction(3f, 5f, 13f, 19f)
    val emeraldEnchantFunction = enchantFunction(1f, 1.666666f, 4.333333f, 6.33333f)
    val standardEnchantFunction = enchantFunction(0.75f, 1.25f, 3.25f, 4.75f)
    val diamondEnchantFunction = enchantFunction(0.6f, 1f, 2.6f, 3.8f)

    val book = ItemStack(Items.BOOK)

    register(BLAZE_ROD_ENCHANTED_BOOK, VillagerTrade.builder(TradeCost(Items.BLAZE_ROD, 1), book, 2, 5, 1f).addModifier(standardEnchantFunction).merchantPredicate(standardEnchantmentChance))
    register(MAGMA_CREAM_ENCHANTED_BOOK, VillagerTrade.builder(TradeCost(Items.MAGMA_CREAM, 1), book, 2, 5, 1f).addModifier(standardEnchantFunction).merchantPredicate(standardEnchantmentChance))
    register(DIAMOND_ENCHANTED_BOOK, VillagerTrade.builder(TradeCost(Items.DIAMOND, 1), book, 2, 5, 1f).addModifier(diamondEnchantFunction).merchantPredicate(diamondEnchantmentChance))
    register(EMERALD_ENCHANTED_BOOK, VillagerTrade.builder(TradeCost(Items.EMERALD, 1), book, 2, 5, 1f).addModifier(emeraldEnchantFunction).merchantPredicate(commonEnchantmentChance))
    register(GOLD_INGOT_ENCHANTED_BOOK, VillagerTrade.builder(TradeCost(Items.GOLD_INGOT, 30), book, 2, 5, 1f).addModifier(goldEnchantFunction).merchantPredicate(commonEnchantmentChance))

    val spectralDust = ItemStack(WitcheryGeneralItems.spectralDust)
    val setSpectralDustCount = SetItemCountFunction.setCount(UniformGenerator.between(3f, 6f))

    register(BLAZE_ROD_SPECTRAL_DUST, VillagerTrade.builder(TradeCost(Items.BLAZE_ROD, ConstantValue.exactly(2f)), spectralDust, 2, 10, 1f).addModifier(setSpectralDustCount).merchantPredicate(standardChance))
    register(MAGMA_CREAM_SPECTRAL_DUST, VillagerTrade.builder(TradeCost(Items.MAGMA_CREAM, ConstantValue.exactly(2f)), spectralDust, 2, 10, 1f).addModifier(setSpectralDustCount).merchantPredicate(standardChance))
    register(DIAMOND_SPECTRAL_DUST, VillagerTrade.builder(TradeCost(Items.DIAMOND, UniformGenerator.between(1f, 2f)), spectralDust, 2, 10, 1f).addModifier(setSpectralDustCount).merchantPredicate(diamondChance))
    register(EMERALD_SPECTRAL_DUST, VillagerTrade.builder(TradeCost(Items.EMERALD, UniformGenerator.between(2f, 3f)), spectralDust, 2, 10, 1f).addModifier(setSpectralDustCount).merchantPredicate(commonChance))
    register(GOLD_INGOT_SPECTRAL_DUST, VillagerTrade.builder(TradeCost(Items.GOLD_INGOT, UniformGenerator.between(8f, 10f)), spectralDust, 2, 10, 1f).addModifier(setSpectralDustCount).merchantPredicate(commonChance))

    val tongueOfDog = ItemStack(WitcheryIngredientItems.DOG_TONGUE)
    val setDogTongueCount = SetItemCountFunction.setCount(UniformGenerator.between(4f, 7f))

    register(BLAZE_ROD_TONGUE_OF_DOG, VillagerTrade.builder(TradeCost(Items.BLAZE_ROD, ConstantValue.exactly(2f)), tongueOfDog, 2, 10, 1f).addModifier(setDogTongueCount).merchantPredicate(standardChance))
    register(MAGMA_CREAM_TONGUE_OF_DOG, VillagerTrade.builder(TradeCost(Items.MAGMA_CREAM, ConstantValue.exactly(2f)), tongueOfDog, 2, 10, 1f).addModifier(setDogTongueCount).merchantPredicate(standardChance))
    register(DIAMOND_TONGUE_OF_DOG, VillagerTrade.builder(TradeCost(Items.DIAMOND, UniformGenerator.between(1f, 2f)), tongueOfDog, 2, 10, 1f).addModifier(setDogTongueCount).merchantPredicate(diamondChance))
    register(EMERALD_TONGUE_OF_DOG, VillagerTrade.builder(TradeCost(Items.EMERALD, UniformGenerator.between(2f, 3f)), tongueOfDog, 2, 10, 1f).addModifier(setDogTongueCount).merchantPredicate(commonChance))
    register(GOLD_INGOT_TONGUE_OF_DOG, VillagerTrade.builder(TradeCost(Items.GOLD_INGOT, UniformGenerator.between(8f, 10f)), tongueOfDog, 2, 10, 1f).addModifier(setDogTongueCount).merchantPredicate(commonChance))

    val redstoneSoup = ItemStack(WitcheryBrewItems.REDSTONE_SOUP, 1)

    register(BLAZE_ROD_REDSTONE_SOUP, VillagerTrade.builder(TradeCost(Items.BLAZE_ROD, UniformGenerator.between(5f, 7f)), redstoneSoup, 2, 10, 1f).merchantPredicate(standardChance))
    register(MAGMA_CREAM_REDSTONE_SOUP, VillagerTrade.builder(TradeCost(Items.MAGMA_CREAM, UniformGenerator.between(5f, 7f)), redstoneSoup, 2, 10, 1f).merchantPredicate(standardChance))
    register(DIAMOND_REDSTONE_SOUP, VillagerTrade.builder(TradeCost(Items.DIAMOND, UniformGenerator.between(4f, 5f)), redstoneSoup, 2, 10, 1f).merchantPredicate(diamondChance))
    register(EMERALD_REDSTONE_SOUP, VillagerTrade.builder(TradeCost(Items.EMERALD, UniformGenerator.between(6f, 9f)), redstoneSoup, 2, 10, 1f).merchantPredicate(commonChance))
    register(GOLD_INGOT_REDSTONE_SOUP, VillagerTrade.builder(TradeCost(Items.GOLD_INGOT, UniformGenerator.between(20f, 29f)), redstoneSoup, 2, 10, 1f).merchantPredicate(commonChance))

    register(DIAMOND_GHAST_TEAR, VillagerTrade.builder(TradeCost(Items.DIAMOND, 1), ItemStack(Items.GHAST_TEAR, 2), 2, 5, 1f))
    register(DIAMOND_ENDER_PEARL, VillagerTrade.builder(TradeCost(Items.DIAMOND, 1), ItemStack(Items.ENDER_PEARL, 2), 2, 5, 1f))

    val demonHeart = ItemStack(WitcheryBlocks.DEMON_HEART)

    register(BLAZE_ROD_DEMON_HEART, VillagerTrade.builder(TradeCost(Items.BLAZE_ROD, 3), demonHeart, 2, 15, 1f).merchantPredicate(standardChance))
    register(MAGMA_CREAM_DEMON_HEART, VillagerTrade.builder(TradeCost(Items.MAGMA_CREAM, 3), demonHeart, 2, 15, 1f).merchantPredicate(standardChance))
    register(DIAMOND_DEMON_HEART, VillagerTrade.builder(TradeCost(Items.DIAMOND, 3), demonHeart, 2, 15, 1f).merchantPredicate(diamondChance))
    register(EMERALD_DEMON_HEART, VillagerTrade.builder(TradeCost(Items.EMERALD, 3), demonHeart, 2, 15, 1f).merchantPredicate(commonChance))
    register(GOLD_INGOT_DEMON_HEART, VillagerTrade.builder(TradeCost(Items.GOLD_INGOT, 30), demonHeart, 2, 15, 1f).merchantPredicate(commonChance))
}

package net.msrandom.witchery.world.loot.functions

import com.mojang.datafixers.util.Pair
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.HolderSet
import net.minecraft.core.RegistryCodecs
import net.minecraft.core.registries.Registries
import net.minecraft.util.Mth
import net.minecraft.world.item.EnchantedBookItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.EnchantmentInstance
import net.minecraft.world.item.enchantment.LevelBasedValue
import net.minecraft.world.level.storage.loot.LootContext
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition
import net.msrandom.witchery.entity.trade.VillagerTrade
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.util.component1
import net.msrandom.witchery.util.component2
import net.neoforged.neoforge.server.ServerLifecycleHooks
import org.apache.logging.log4j.LogManager
import java.util.*
import kotlin.jvm.optionals.getOrNull
import kotlin.math.roundToInt
import kotlin.streams.asSequence

class LevelledRandomEnchantment(
    conditions: List<LootItemCondition>,
    private val level: Int,
    private val enchantments: HolderSet<Enchantment>,
    private val additionalCost: Optional<Pair<LevelBasedValue, LevelBasedValue>> = Optional.empty(),
) : LootItemConditionalFunction(conditions) {
    private fun fail(stack: ItemStack) = stack.also {
        LOGGER.warn("Couldn't find a compatible enchantment for {}", it)
    }

    override fun getType() = TYPE

    override fun run(stack: ItemStack, context: LootContext): ItemStack {
        val holder = if (enchantments.size() == 0) {
            val server = ServerLifecycleHooks.getCurrentServer()!!

            val access = server.registryAccess()
            val enchantmentRegistry = access.registryOrThrow(Registries.ENCHANTMENT)

            if (stack.item === Items.BOOK) {
                enchantmentRegistry.getHolder(context.random.nextInt(enchantmentRegistry.size())).getOrNull()
                    ?: return fail(stack)
            } else {
                val applicableEnchantments = enchantmentRegistry
                    .holders()
                    .asSequence()
                    .filter(stack::supportsEnchantment)
                    .toList()

                applicableEnchantments[context.random.nextInt(applicableEnchantments.size)]
            }
        } else {
            enchantments.getRandomElement(context.random).getOrNull() ?: return fail(stack)
        }

        val enchantment = holder.value()

        val minLevel = (enchantment.minLevel + level).coerceAtMost(enchantment.maxLevel)
        val level = Mth.nextInt(context.random, minLevel, enchantment.maxLevel)

        val resultStack = if (stack.item === Items.BOOK) {
            EnchantedBookItem.createForEnchantment(EnchantmentInstance(holder, level))
        } else {
            stack.enchant(holder, level)
            stack
        }

        if (context.hasParam(VillagerTrade.ADDITIONAL_COST_COMPONENT_ALLOWED) && additionalCost.isPresent) {
            val (min, max) = additionalCost.get()

            resultStack.set(
                WitcheryComponents.additionalTradeCost,
                Mth.nextInt(
                    context.random,
                    min.calculate(level).roundToInt(),
                    max.calculate(level).roundToInt(),
                ),
            )
        }

        return resultStack
    }

    companion object {
        private val LOGGER = LogManager.getLogger()

        val MAP_CODEC: MapCodec<LevelledRandomEnchantment> = RecordCodecBuilder.mapCodec {
            commonFields(it).and(
                it.group(
                    Codec.INT.optionalFieldOf("level", 0).forGetter(LevelledRandomEnchantment::level),
                    RegistryCodecs.homogeneousList(Registries.ENCHANTMENT, Enchantment.DIRECT_CODEC)
                        .optionalFieldOf("enchantments", HolderSet.empty())
                        .forGetter(LevelledRandomEnchantment::enchantments),
                    Codec.mapPair(
                        LevelBasedValue.CODEC.fieldOf("min"),
                        LevelBasedValue.CODEC.fieldOf("max"),
                    ).codec().optionalFieldOf("additional_trade_cost").forGetter(LevelledRandomEnchantment::additionalCost)
                )
            ).apply(it, ::LevelledRandomEnchantment)
        }

        val TYPE = LootItemFunctionType(MAP_CODEC)
    }
}

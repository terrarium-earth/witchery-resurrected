package net.msrandom.witchery.common

import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.world.item.enchantment.LevelBasedValue
import net.minecraft.world.level.storage.loot.LootContext
import net.minecraft.world.level.storage.loot.parameters.LootContextParam
import net.minecraft.world.level.storage.loot.providers.number.LootNumberProviderType
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders

class LevelBasedNumberProvider(
    val level: NumberProvider,
    val baseValue: NumberProvider,
    val amount: LevelBasedValue,
): NumberProvider {
    override fun getReferencedContextParams(): Set<LootContextParam<*>> =
        level.referencedContextParams + baseValue.referencedContextParams

    override fun getFloat(lootContext: LootContext): Float {
        val level = level.getInt(lootContext)

        return if (level > 0) {
            amount.calculate(level)
        } else {
            baseValue.getFloat(lootContext)
        }
    }

    override fun getType() = TYPE

    companion object {
        private val CODEC = RecordCodecBuilder.mapCodec {
            it.group(
                NumberProviders.CODEC.fieldOf("level").forGetter(LevelBasedNumberProvider::level),
                NumberProviders.CODEC.fieldOf("base_value").forGetter(LevelBasedNumberProvider::baseValue),
                LevelBasedValue.CODEC.fieldOf("level_amount").forGetter(LevelBasedNumberProvider::amount),
            ).apply(it, ::LevelBasedNumberProvider)
        }

        @JvmField
        val TYPE = LootNumberProviderType(CODEC)
    }
}

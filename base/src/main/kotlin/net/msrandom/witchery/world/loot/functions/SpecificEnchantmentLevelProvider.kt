package net.msrandom.witchery.world.loot.functions

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.Holder
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.EnchantmentHelper
import net.minecraft.world.level.storage.loot.LootContext
import net.minecraft.world.level.storage.loot.providers.number.LootNumberProviderType
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider

class SpecificEnchantmentLevelProvider(
    val enchantment: Holder<Enchantment>,
    val target: LootContext.EntityTarget = LootContext.EntityTarget.ATTACKER,
) : NumberProvider {
    override fun getReferencedContextParams() =
        setOf(target.param)

    override fun getFloat(lootContext: LootContext): Float {
        val entity = lootContext.getParamOrNull(target.param)

        return if (entity is LivingEntity) {
            EnchantmentHelper.getEnchantmentLevel(enchantment, entity).toFloat()
        } else {
            0f
        }
    }

    override fun getType() = TYPE

    companion object {
        @JvmField
        val CODEC: MapCodec<SpecificEnchantmentLevelProvider> = RecordCodecBuilder.mapCodec {
            it.group(
                Enchantment.CODEC.fieldOf("enchantment").forGetter(SpecificEnchantmentLevelProvider::enchantment),
                LootContext.EntityTarget.CODEC.optionalFieldOf("entity", LootContext.EntityTarget.ATTACKER).forGetter(SpecificEnchantmentLevelProvider::target),
            ).apply(it, ::SpecificEnchantmentLevelProvider)
        }

        @JvmField
        val TYPE = LootNumberProviderType(CODEC)
    }
}

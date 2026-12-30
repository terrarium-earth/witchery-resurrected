package net.msrandom.witchery.common

import com.mojang.serialization.MapCodec
import net.minecraft.world.level.block.CandleBlock
import net.minecraft.world.level.storage.loot.LootContext
import net.minecraft.world.level.storage.loot.parameters.LootContextParams
import net.minecraft.world.level.storage.loot.providers.number.LootNumberProviderType
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider
import net.msrandom.witchery.block.entity.CandelabraBlockEntity

object CandelabraLitCandlesNumberProvider : NumberProvider {
    @JvmField
    val TYPE = LootNumberProviderType(MapCodec.unit(CandelabraLitCandlesNumberProvider))

    override fun getFloat(lootContext: LootContext): Float {
        val blockEntity = lootContext
            .getParamOrNull(LootContextParams.BLOCK_ENTITY) as? CandelabraBlockEntity
            ?: return 0f

        return blockEntity.candles.values.count {
            it != null && CandleBlock.LIT in it.properties && it.getValue(CandleBlock.LIT)
        }.toFloat()
    }

    override fun getType() = TYPE
}

package net.msrandom.witchery.world.loot.functions

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.storage.loot.LootContext
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.util.EntityBinding

class SetEntityBindingFunction(
    predicates: List<LootItemCondition>,
    private val target: LootContext.EntityTarget,
) : LootItemConditionalFunction(predicates) {
    override fun getReferencedContextParams() = setOf(target.param)

    override fun getType() = TYPE

    override fun run(
        stack: ItemStack,
        context: LootContext
    ): ItemStack {
        val entity = context.getParamOrNull(target.param) ?: return stack

        if (entity !is LivingEntity) {
            return stack
        }

        return stack.copy().apply {
            set(WitcheryComponents.entityBinding, EntityBinding.from(entity))
        }
    }

    companion object {
        @JvmField
        val MAP_CODEC: MapCodec<SetEntityBindingFunction> = RecordCodecBuilder.mapCodec {
            it.group(
                commonFields(it).t1(),
                LootContext.EntityTarget.CODEC.fieldOf("target").forGetter(SetEntityBindingFunction::target),
            ).apply(it, ::SetEntityBindingFunction)
        }

        @JvmField
        val TYPE = LootItemFunctionType(MAP_CODEC)
    }
}

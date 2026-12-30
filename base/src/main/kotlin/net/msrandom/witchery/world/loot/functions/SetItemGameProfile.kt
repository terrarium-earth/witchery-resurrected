package net.msrandom.witchery.world.loot.functions

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.component.DataComponents
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.ResolvableProfile
import net.minecraft.world.level.storage.loot.LootContext
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition

class SetItemGameProfile(
    predicates: MutableList<LootItemCondition>,
    private val target: LootContext.EntityTarget = LootContext.EntityTarget.THIS,
) : LootItemConditionalFunction(predicates) {
    override fun getReferencedContextParams() = setOf(target.param)

    override fun getType() = TYPE

    override fun run(
        stack: ItemStack,
        context: LootContext,
    ): ItemStack {
        val entity = context.getParamOrNull(target.param) ?: return stack

        if (entity is Player) {
            stack.set(DataComponents.PROFILE, ResolvableProfile(entity.gameProfile))
        }

        return stack
    }

    companion object {
        val MAP_CODEC: MapCodec<SetItemGameProfile> = RecordCodecBuilder.mapCodec {
            commonFields(it).and(
                LootContext.EntityTarget.CODEC.optionalFieldOf("entity", LootContext.EntityTarget.THIS).forGetter(SetItemGameProfile::target),
            ).apply(it, ::SetItemGameProfile)
        }

        val TYPE = LootItemFunctionType(MAP_CODEC)
    }
}

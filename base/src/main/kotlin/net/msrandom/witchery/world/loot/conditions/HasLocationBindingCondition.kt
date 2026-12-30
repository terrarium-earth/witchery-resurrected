package net.msrandom.witchery.world.loot.conditions

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.advancements.critereon.ItemPredicate
import net.minecraft.core.BlockPos
import net.minecraft.core.Vec3i
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.storage.loot.LootContext
import net.minecraft.world.level.storage.loot.parameters.LootContextParams
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType
import net.msrandom.witchery.block.wood.BlockRowanDoor
import net.msrandom.witchery.init.WitcheryComponents

// TODO Can this be removed? from what I checked, no since component predicates are (presently) very limited
class HasLocationBindingCondition(
    private val itemPredicate: ItemPredicate,
    private val target: LootContext.EntityTarget = LootContext.EntityTarget.THIS,
    private val offset: BlockPos = BlockPos.ZERO,
) : LootItemCondition {
    override fun getReferencedContextParams() = setOf(LootContextParams.ORIGIN, target.param)

    override fun getType() = TYPE

    override fun test(context: LootContext): Boolean {
        val origin = context.getParamOrNull(LootContextParams.ORIGIN) ?: return false
        val entity = context.getParamOrNull(target.param) as? LivingEntity ?: return false

        val targetPos = BlockPos(
            (origin.x + offset.x).toInt(),
            (origin.y + offset.y).toInt(),
            (origin.z + offset.z).toInt(),
        )

        return BlockRowanDoor.hasLocationBinding(
            entity.level(),
            targetPos,
            entity,
            itemPredicate,
        )
    }

    companion object {
        private val OFFSET_CODEC = RecordCodecBuilder.mapCodec {
            it.group(
                Codec.INT.optionalFieldOf("offsetX", 0).forGetter(Vec3i::getX),
                Codec.INT.optionalFieldOf("offsetY", 0).forGetter(Vec3i::getY),
                Codec.INT.optionalFieldOf("offsetZ", 0).forGetter(Vec3i::getZ)
            ).apply(it, ::BlockPos)
        }

        @JvmField
        val TYPE = LootItemConditionType(RecordCodecBuilder.mapCodec<HasLocationBindingCondition> {
            it.group(
                ItemPredicate.CODEC.fieldOf("item_predicate").forGetter(HasLocationBindingCondition::itemPredicate),
                LootContext.EntityTarget.CODEC.optionalFieldOf("entity", LootContext.EntityTarget.THIS).forGetter(HasLocationBindingCondition::target),
                OFFSET_CODEC.forGetter(HasLocationBindingCondition::offset),
            ).apply(it, ::HasLocationBindingCondition)
        })
    }
}

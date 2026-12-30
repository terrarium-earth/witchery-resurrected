package net.msrandom.witchery.vampires.item

import com.mojang.serialization.Codec
import net.minecraft.advancements.critereon.ItemSubPredicate
import net.minecraft.world.item.ItemStack

object UnfilledObservationsOfAnImmortalPredicate : ItemSubPredicate {
    @JvmField
    val TYPE = ItemSubPredicate.Type(Codec.unit(this))

    override fun matches(stack: ItemStack) = stack.getOrDefault(VampireComponents.level, 0) < 9
}

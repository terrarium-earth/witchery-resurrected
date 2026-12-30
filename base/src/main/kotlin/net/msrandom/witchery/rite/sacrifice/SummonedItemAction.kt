package net.msrandom.witchery.rite.sacrifice

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.msrandom.witchery.REGISTRIES
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.ActiveRite

fun interface SummonedItemActionType<T : SummonedItemAction> {
    fun codec(): MapCodec<T>

    companion object {
        @JvmField
        val REGISTRY = REGISTRIES.builtIn<SummonedItemActionType<*>>(WitcheryResurrected.identifier("summoned_item_action_type"))

        @JvmStatic
        fun <T : SummonedItemAction> simple(factory: () -> T) = SummonedItemActionType<T> {
            MapCodec.unit(factory())
        }
    }
}

abstract class SummonedItemAction : (ItemStack, Level, BlockPos, ActiveRite) -> Boolean {
    companion object {
        @JvmField
        val CODEC: Codec<SummonedItemAction> = SummonedItemActionType.REGISTRY.byNameCodec().dispatch(SummonedItemAction::type, SummonedItemActionType<*>::codec)
    }

    abstract val type: SummonedItemActionType<*>

    abstract override operator fun invoke(stack: ItemStack, world: Level, position: BlockPos, ritual: ActiveRite): Boolean
}

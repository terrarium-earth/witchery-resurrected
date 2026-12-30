package net.msrandom.witchery.brewing.mixin

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod
import com.llamalad7.mixinextras.injector.wrapoperation.Operation
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.phys.BlockHitResult
import net.msrandom.witchery.brewing.CurseMap
import org.spongepowered.asm.mixin.Mixin

@Mixin(BlockBehaviour.BlockStateBase::class)
class BlockStateBaseMixin {
    @WrapMethod(method = ["useItemOn"])
    fun useItemOn(stack: ItemStack, level: Level, player: Player, hand: InteractionHand, hitResult: BlockHitResult, operation: Operation<ItemInteractionResult>): ItemInteractionResult {
        val result = operation.call(stack, level, player, hand, hitResult)

        if (result.consumesAction()) {
            CurseMap.handleBlockInteraction(level, player, hitResult.blockPos)
        }

        return result
    }

    @WrapMethod(method = ["useWithoutItem"])
    fun useWithoutItem(level: Level, player: Player, hitResult: BlockHitResult, operation: Operation<InteractionResult>): InteractionResult {
        val result = operation.call(level, player, hitResult)

        if (result.consumesAction()) {
            CurseMap.handleBlockInteraction(level, player, hitResult.blockPos)
        }

        return result
    }
}

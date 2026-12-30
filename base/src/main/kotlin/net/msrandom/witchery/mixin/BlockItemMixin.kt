@file:JvmName("BlockItemMixin")
@file:Mixin(BlockItem::class)

package net.msrandom.witchery.mixin

import net.minecraft.core.BlockPos
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.block.SetBlockDataEvent
import net.msrandom.witchery.block.TrappedPlants
import net.neoforged.neoforge.common.NeoForge
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable

@Inject(at = [At("HEAD")], method = ["updateCustomBlockEntityTag"])
private fun updateCustomBlockEntityTag(pos: BlockPos, level: Level, player: Player?, stack: ItemStack, state: BlockState, callbackInfo: CallbackInfoReturnable<Boolean>) {
    if (!level.isClientSide) {
        TrappedPlants.onBlockPlaced(level, pos, null, stack)
        NeoForge.EVENT_BUS.post(SetBlockDataEvent(pos, level, player, stack, state))
    }
}

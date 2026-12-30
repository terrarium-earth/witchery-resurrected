package net.msrandom.witchery.dreams.mixin

import net.minecraft.core.BlockPos
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.dreams.PitTrapMap
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable

@Mixin(BlockBehaviour.BlockStateBase::class)
class BlockStateBaseMixin {
    @Inject(
        method = ["getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;"],
        at = [At("HEAD")],
        cancellable = true,
    )
    fun getCollisionShape(level: BlockGetter, pos: BlockPos, context: CollisionContext, callbackInfoReturnable: CallbackInfoReturnable<VoxelShape>) {
        PitTrapMap.getNewCollisionShape(level, pos)?.let {
            callbackInfoReturnable.returnValue = it
        }
    }
}

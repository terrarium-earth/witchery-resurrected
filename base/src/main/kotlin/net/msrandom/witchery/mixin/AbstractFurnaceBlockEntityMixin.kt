@file:JvmName("AbstractFurnaceBlockEntityMixin")
@file:Mixin(AbstractFurnaceBlockEntity::class)

package net.msrandom.witchery.mixin

import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity
import net.msrandom.witchery.block.entity.TileEntityWitchesOven
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable

@Inject(at = [At("HEAD")], method = ["getTotalCookTime"], cancellable = true)
private fun getTotalCookTime(level: Level, blockEntity: AbstractFurnaceBlockEntity, callback: CallbackInfoReturnable<Int>) {
    if (blockEntity is TileEntityWitchesOven) {
        callback.returnValue = blockEntity.getCookingTime(level)
        callback.cancel()
    }
}

package net.msrandom.witchery.dreams.mixin

import net.msrandom.witchery.dreams.WitcheryDreams
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod
import com.llamalad7.mixinextras.injector.wrapoperation.Operation
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelTimeAccess
import net.msrandom.witchery.dreams.globalNightmareTimeOfDay
import org.spongepowered.asm.mixin.Mixin

@Mixin(LevelTimeAccess::class)
interface LevelTimeAccessMixin {
    @WrapMethod(method = ["getTimeOfDay"])
    fun getTimeOfDay(partialTick: Float, operation: Operation<Float>): Float {
        if (this is Level && dimension() == WitcheryDreams.SPIRIT_WORLD) {
            return globalNightmareTimeOfDay
        }

        return operation.call(partialTick)
    }
}

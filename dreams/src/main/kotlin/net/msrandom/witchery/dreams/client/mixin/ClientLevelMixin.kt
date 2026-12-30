package net.msrandom.witchery.dreams.client.mixin

import net.msrandom.witchery.dreams.WitcheryDreams
import com.llamalad7.mixinextras.injector.wrapoperation.Operation
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
import com.llamalad7.mixinextras.sugar.Local
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.dreams.clientNightmareTimeOfDay
import net.msrandom.witchery.dreams.hasNightmare
import net.msrandom.witchery.dreams.localizedNightmareTimeOfDay
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable

@Mixin(ClientLevel::class)
abstract class ClientLevelMixin {
    @Inject(at = [At("HEAD")], method = ["getStarBrightness"], cancellable = true)
    fun getStarBrightness(partialTick: Float, callbackInfoReturnable: CallbackInfoReturnable<Float>) {
        @Suppress("CAST_NEVER_SUCCEEDS")
        if ((this as? Level)?.dimension() == WitcheryDreams.SPIRIT_WORLD) {
            callbackInfoReturnable.returnValue = 0f
            return
        }
    }

    @WrapOperation(
        method = ["getSkyDarken"],
        at = [At("INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getTimeOfDay(F)F")]
    )
    fun getSkyDarkenTimeOfDay(instance: ClientLevel, partialTick: Float, operation: Operation<Float>): Float {
        if (instance.dimension() == WitcheryDreams.SPIRIT_WORLD) {
            val minecraft = Minecraft.getInstance()
            val player = minecraft.player

            if (player == null || !player.hasNightmare) {
                val cameraPosition = minecraft.gameRenderer.mainCamera.position
                return instance.clientNightmareTimeOfDay(player, cameraPosition, partialTick)
            }
        }

        return operation.call(instance, partialTick)
    }

    @WrapOperation(
        method = ["getSkyColor"],
        at = [At("INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getTimeOfDay(F)F")],
    )
    fun getSkyColorTimeOfDay(instance: ClientLevel, partialTick: Float, operation: Operation<Float>, @Local(argsOnly = true) pos: Vec3): Float {
        if (instance.dimension() == WitcheryDreams.SPIRIT_WORLD) {
            val player = Minecraft.getInstance().player
            if (player == null || !player.hasNightmare) {
                return instance.clientNightmareTimeOfDay(player, pos, partialTick)
            }
        }

        return operation.call(instance, partialTick)
    }
}

package net.msrandom.witchery.mixin

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod
import com.llamalad7.mixinextras.injector.wrapoperation.Operation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityDimensions
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Pose
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.ForgeCommonEvents
import net.msrandom.witchery.tags.WitcheryCreatureTraits
import net.msrandom.witchery.tags.hasCreatureTrait
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable

@Mixin(LivingEntity::class)
class LivingEntityMixin {
    @Inject(at = [At("HEAD")], method = ["isInvertedHealAndHarm"], cancellable = true)
    private fun isInvertedHealAndHarm(callbackInfoReturnable: CallbackInfoReturnable<Boolean>) {
        if ((this as Entity).hasCreatureTrait(WitcheryCreatureTraits.INVERTED_HEALING_AND_HARM)) {
            callbackInfoReturnable.returnValue = true
        }
    }

    // This does not use `EntityEvent.Size` as that does not cover every time getDimensions is called, only the bounding box calculation.
    //   This means the game can't accurately predict the size of an entity in different poses.
    @WrapMethod(method = ["getDimensions"])
    fun getDimensions(pose: Pose, original: Operation<EntityDimensions>): EntityDimensions {
        val poseDimensions = original.call(pose)

        @Suppress("IMPOSSIBLE_IS_CHECK_WARNING")
        if (this !is Player) {
            return poseDimensions
        }

        @Suppress("CAST_NEVER_SUCCEEDS")
        return ForgeCommonEvents.handleEntitySize(this as Player, poseDimensions, pose)
    }
}

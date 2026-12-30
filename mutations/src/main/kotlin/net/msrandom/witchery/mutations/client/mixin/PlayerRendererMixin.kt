package net.msrandom.witchery.mutations.client.mixin

import com.llamalad7.mixinextras.injector.wrapoperation.Operation
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.client.renderer.entity.player.PlayerRenderer
import net.minecraft.world.InteractionHand
import net.msrandom.witchery.mutations.entity.WingedMonkey
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At

@Mixin(PlayerRenderer::class)
class PlayerRendererMixin {
    @WrapOperation(
        method = ["setModelProperties"],
        at = [At("INVOKE", target = $$"Lnet/minecraft/client/renderer/entity/player/PlayerRenderer;getArmPose(Lnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/client/model/HumanoidModel$ArmPose;")]
    )
    fun wrapArmPose(player: AbstractClientPlayer, hand: InteractionHand, operation: Operation<HumanoidModel.ArmPose>): HumanoidModel.ArmPose {
        if (player.vehicle is WingedMonkey) {
            return HumanoidModel.ArmPose.THROW_SPEAR
        }

        return operation.call(player, hand)
    }
}

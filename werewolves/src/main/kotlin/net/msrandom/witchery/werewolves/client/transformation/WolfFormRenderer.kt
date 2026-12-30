package net.msrandom.witchery.werewolves.client.transformation

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.model.WolfModel
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.WolfRenderer
import net.minecraft.client.renderer.entity.player.PlayerRenderer
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.HumanoidArm
import net.minecraft.world.entity.animal.Wolf
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.client.shaders.WitcheryPostShaders
import net.msrandom.witchery.client.transformation.EntityFormRenderer
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.werewolves.extensions.WerewolvesDataExtensions
import net.msrandom.witchery.werewolves.traits.werewolfVariant

class WolfFormRenderer : EntityFormRenderer<Wolf, WolfRenderer>(EntityType.WOLF) {
    override val shader
        get() = WitcheryPostShaders.WOLF_VISION

    override fun shouldRenderItems(hand: InteractionHand) = hand == InteractionHand.MAIN_HAND

    public override fun syncPlayer(player: Player, gui: Boolean) {
        super.syncPlayer(player, gui)
        proxyEntity.isInSittingPose = player.isPassenger

        WerewolvesDataExtensions.WEREWOLF_VARIANT[player].ifPresent {
            proxyEntity.variant = it
        }

        proxyEntity.setItemSlot(EquipmentSlot.BODY, player.getItemBySlot(EquipmentSlot.BODY))
    }

    override fun renderArm(
        player: AbstractClientPlayer,
        renderer: PlayerRenderer,
        poseStack: PoseStack,
        bufferSource: MultiBufferSource,
        hand: HumanoidArm,
        equipProgress: Float,
        attackAnim: Float,
        packedLight: Int,
        partialTicks: Float,
    ) {
        super.renderArm(player, renderer, poseStack, bufferSource, hand, equipProgress, attackAnim, packedLight, partialTicks)

        val variant = player.werewolfVariant

        val model = proxyRenderer.model as WolfModel

        val leg = if (hand == HumanoidArm.RIGHT) {
            model.rightFrontLeg
        } else {
            model.leftFrontLeg
        }

        poseStack.mulPose(Axis.XN.rotationDegrees(20f))
        poseStack.translate(0f, -0.95f, 0.5f)
        poseStack.scale(1.2f, 1.3f, 1.2f)

        prepareArmRendering(player, partialTicks)
        leg.xRot += 0.262f
        leg.render(poseStack, bufferSource.getBuffer(model.renderType(variant.value().wildTexture())), packedLight, OverlayTexture.NO_OVERLAY)
    }
}

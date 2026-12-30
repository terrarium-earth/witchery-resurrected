package net.msrandom.witchery.werewolves.client.transformation

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.player.PlayerRenderer
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.HumanoidArm
import net.msrandom.witchery.client.shaders.WitcheryPostShaders
import net.msrandom.witchery.client.transformation.EntityFormRenderer
import net.msrandom.witchery.werewolves.client.renderer.entity.RenderWolfman
import net.msrandom.witchery.werewolves.entity.EntityWolfman
import net.msrandom.witchery.werewolves.entity.WerewolvesEntities
import net.msrandom.witchery.werewolves.traits.werewolfVariant

class WolfmanFormRenderer : EntityFormRenderer<EntityWolfman, RenderWolfman>(WerewolvesEntities.werewolf) {
    override val shader
        get() = WitcheryPostShaders.WOLFMAN_VISION

    override fun syncPlayer(player: Player, gui: Boolean) {
        super.syncPlayer(player, gui)
        proxyEntity.variant = player.werewolfVariant
        proxyEntity.isSitting = player.isPassenger
    }

    override fun shouldRenderItems(hand: InteractionHand) = false

    override fun renderArm(
        player: AbstractClientPlayer,
        renderer: PlayerRenderer,
        poseStack: PoseStack,
        bufferSource: MultiBufferSource,
        hand: HumanoidArm,
        equipProgress: Float,
        attackAnim: Float,
        packedLight: Int,
        partialTicks: Float
    ) {
        super.renderArm(player, renderer, poseStack, bufferSource, hand, equipProgress, attackAnim, packedLight, partialTicks)

        val model = proxyRenderer.model
        model.crouching = false
        model.riding = false

        val arm = if (hand == HumanoidArm.RIGHT) {
            model.rightArm
        } else {
            model.leftArm
        }

        poseStack.mulPose(Axis.XN.rotationDegrees(20f))
        poseStack.translate(0f, 0f, 0.25f)
        prepareArmRendering(player, partialTicks)
        arm.xRot += 0.262f

        val renderType = model.renderType(RenderWolfman.getTexture(player.werewolfVariant))
        arm.render(poseStack, bufferSource.getBuffer(renderType), packedLight, OverlayTexture.NO_OVERLAY)
    }
}

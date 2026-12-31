package net.msrandom.witchery.client.transformation

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.model.EntityModel
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.LivingEntityRenderer
import net.minecraft.client.renderer.entity.player.PlayerRenderer
import net.minecraft.world.entity.HumanoidArm
import net.minecraft.world.entity.LivingEntity

abstract class CreatureFormProxyRenderer<R : LivingEntityRenderer<out LivingEntity, out EntityModel<out LivingEntity>>> : CreatureFormRenderer {
    protected lateinit var proxyRenderer: R

    override fun render(player: AbstractClientPlayer, renderer: PlayerRenderer, poseStack: PoseStack, partialTicks: Float, packedLight: Int, buffer: MultiBufferSource, gui: Boolean, fakeMovement: Boolean) {
        if (!::proxyRenderer.isInitialized || !isProxyValid(renderer)) setProxyRenderer(renderer)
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
        partialTicks: Float
    ) {
        if (!::proxyRenderer.isInitialized || !isProxyValid(renderer)) setProxyRenderer(renderer)
    }

    protected open fun isProxyValid(renderer: PlayerRenderer) = true

    protected abstract fun setProxyRenderer(renderer: PlayerRenderer)

    protected fun getYaw(entity: LivingEntity, gui: Boolean, partialTicks: Float) = if (gui) {
        0f
    } else {
        entity.yRotO + (entity.yRot - entity.yRotO) * partialTicks
    }
}

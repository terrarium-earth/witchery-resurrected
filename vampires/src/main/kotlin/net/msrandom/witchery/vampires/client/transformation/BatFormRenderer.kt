package net.msrandom.witchery.vampires.client.transformation

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.BatRenderer
import net.minecraft.client.renderer.entity.player.PlayerRenderer
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.ambient.Bat
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.client.transformation.EntityFormRenderer

class BatFormRenderer : EntityFormRenderer<Bat, BatRenderer>(EntityType.BAT) {
    private var tick = 0.0

    public override fun syncPlayer(player: Player, gui: Boolean) {
        super.syncPlayer(player, gui)
        proxyEntity.isResting = false
        proxyEntity.flyAnimationState.startIfStopped(proxyEntity.tickCount)
    }

    override fun render(
        player: AbstractClientPlayer,
        renderer: PlayerRenderer,
        poseStack: PoseStack,
        partialTicks: Float,
        packedLight: Int,
        buffer: MultiBufferSource,
        gui: Boolean,
        fakeMovement: Boolean,
    ) {
        poseStack.pushPose()
        poseStack.scale(0.8f, 0.8f, 0.8f)
        super.render(player, renderer, poseStack, partialTicks, packedLight, buffer, gui, fakeMovement)
        poseStack.popPose()
    }

    override fun handleGuiRendering(player: Player) {
        super.handleGuiRendering(player)
        proxyGuiEntity.isResting = false
        proxyGuiEntity.tickCount = tick.toInt()
        proxyGuiEntity.flyAnimationState.startIfStopped(proxyGuiEntity.tickCount)
        tick += 0.3
    }

    override fun shouldRenderArm() = false
}

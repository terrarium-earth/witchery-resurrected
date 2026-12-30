package net.msrandom.witchery.dreams.client.renderer.entity

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.client.player.RemotePlayer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.player.PlayerRenderer
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite
import net.minecraft.client.resources.PlayerSkin
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.Pose
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.player.PlayerModelPart
import net.msrandom.witchery.dreams.entity.EntitySleepingBody
import java.util.WeakHashMap

class RenderSleepingBody(context: EntityRendererProvider.Context) : EntityRenderer<EntitySleepingBody>(context) {

    private val slim: PlayerRenderer = SleepingPlayerRenderer(context, true)
    private val classic: PlayerRenderer = SleepingPlayerRenderer(context, false)

    override fun render(
        entity: EntitySleepingBody,
        entityYaw: Float,
        partialTick: Float,
        poseStack: PoseStack,
        bufferSource: MultiBufferSource,
        packedLight: Int
    ) {
        val player = SleepingPlayerEntity.get(entity)
        val shakingPartialTick = if (entity.isHavingANightmare) partialTick else 0f

        poseStack.pushPose()
        poseStack.mulPose(Axis.YP.rotationDegrees(-90 - entity.yBodyRot))
        poseStack.translate(player.bbHeight / 2.0, 0.0, 0.0)

        if (player.skin.model == PlayerSkin.Model.SLIM) {
            slim.render(player, entityYaw, shakingPartialTick, poseStack, bufferSource, packedLight)
        } else {
            classic.render(player, entityYaw, shakingPartialTick, poseStack, bufferSource, packedLight)
        }

        poseStack.popPose()

        this.renderNameTag(entity, entity.name, poseStack, bufferSource, packedLight, partialTick)
    }

    override fun getTextureLocation(entity: EntitySleepingBody): ResourceLocation = MissingTextureAtlasSprite.getLocation()

    private class SleepingPlayerRenderer(context: EntityRendererProvider.Context, slim: Boolean) : PlayerRenderer(context, slim) {

        override fun shouldShowName(entity: AbstractClientPlayer): Boolean = false
    }

    private class SleepingPlayerEntity private constructor(body: EntitySleepingBody) : RemotePlayer(body.level() as ClientLevel, body.profile.gameProfile) {

        private val customization = body.skinCustomization.toInt()

        init {
            this.setItemSlot(EquipmentSlot.HEAD, body.helmet)
            this.setItemSlot(EquipmentSlot.CHEST, body.chestplate)
            this.setItemSlot(EquipmentSlot.LEGS, body.leggings)
            this.setItemSlot(EquipmentSlot.FEET, body.boots)
            this.setItemInHand(InteractionHand.MAIN_HAND, body.mainHand)
            this.setItemInHand(InteractionHand.OFF_HAND, body.offHand)
            this.mainArm = body.mainArm
            this.stingerCount = body.stingerCount
            this.arrowCount = body.arrowCount

            with(body) {
                this.attributes.getInstance(Attributes.SCALE).copyFrom(body.attributes.getInstance(Attributes.SCALE))
            }
        }

        override fun getForcedPose(): Pose = Pose.SLEEPING
        override fun getPose(): Pose = Pose.SLEEPING
        override fun isSleeping(): Boolean = true
        override fun getSkin(): PlayerSkin = Minecraft.getInstance().skinManager.lookupInsecure(gameProfile).get()
        override fun isModelPartShown(part: PlayerModelPart): Boolean = this.customization and part.mask == part.mask

        companion object {

            private val players = WeakHashMap<EntitySleepingBody, SleepingPlayerEntity>()

            fun get(body: EntitySleepingBody): SleepingPlayerEntity = players.getOrPut(body) { SleepingPlayerEntity(body) }.also {
                it.tickCount = body.tickCount
                it.setPosRaw(body.x, body.y, body.z)
            }
        }
    }
}
package net.msrandom.witchery.werewolves.client.renderer.entity

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.HumanoidMobRenderer
import net.minecraft.core.Holder
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.animal.WolfVariant
import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.msrandom.witchery.werewolves.client.WolfmanModel
import net.msrandom.witchery.werewolves.entity.EntityWolfman
import kotlin.math.acos
import kotlin.math.sign
import kotlin.math.sqrt

class RenderWolfman(context: EntityRendererProvider.Context) : HumanoidMobRenderer<EntityWolfman, WolfmanModel>(context, WolfmanModel(context.bakeLayer(WolfmanModel.LAYER_LOCATION)), 0.5f) {
    companion object {
        @JvmField
        val DEFAULT_TEXTURE: ResourceLocation = ResourceLocation.fromNamespaceAndPath(WitcheryWerewolves.MOD_ID, "textures/entity/wolfman/pale.png")

        fun getTexture(variant: Holder<WolfVariant>) = variant
            .getData(EntityWolfman.WerewolfVariant.DATA_MAP)
            ?.realTexture
            ?: DEFAULT_TEXTURE
    }

    override fun render(
        entity: EntityWolfman,
        entityYaw: Float,
        partialTicks: Float,
        poseStack: PoseStack,
        buffer: MultiBufferSource,
        packedLight: Int
    ) {
        model.crouching = entity.isShiftKeyDown
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight)
    }

    override fun getTextureLocation(entity: EntityWolfman) = getTexture(entity.variant)

    override fun setupRotations(
        entity: EntityWolfman,
        poseStack: PoseStack,
        bob: Float,
        yBodyRot: Float,
        partialTick: Float,
        scale: Float,
    ) {
        val swimAmount = entity.getSwimAmount(partialTick)
        val viewRotX = entity.getViewXRot(partialTick)

        if (entity.isFallFlying) {
            super.setupRotations(entity, poseStack, bob, yBodyRot, partialTick, scale)
            val fallFlyingTicks = entity.fallFlyingTicks.toFloat() + partialTick
            val flyingRotation = Mth.clamp(fallFlyingTicks * fallFlyingTicks / 100.0f, 0.0f, 1.0f)

            if (!entity.isAutoSpinAttack) {
                poseStack.mulPose(Axis.XP.rotationDegrees(flyingRotation * (-90.0f - viewRotX)))
            }

            val view = entity.getViewVector(partialTick)
            val movement = entity.deltaMovement
            val horizontalSpeed = movement.horizontalDistanceSqr()
            val viewHorizontalLength = view.horizontalDistanceSqr()

            if (horizontalSpeed > 0.0 && viewHorizontalLength > 0.0) {
                val headingCosine = (movement.x * view.x + movement.z * view.z) / sqrt(horizontalSpeed * viewHorizontalLength)
                val headingCrossProduct = movement.x * view.z - movement.z * view.x

                poseStack.mulPose(Axis.YP.rotation((sign(headingCrossProduct) * acos(headingCosine)).toFloat()))
            }
        } else if (swimAmount > 0.0f) {
            super.setupRotations(entity, poseStack, bob, yBodyRot, partialTick, scale)
            val swimAngle =
                if (!entity.isInWater && !entity.isInFluidType { fluidType, _ -> entity.canSwimInFluidType(fluidType) }) {
                    -90.0f
                } else {
                    -90.0f - entity.xRot
                }

            val lerpedSwimAmount = Mth.lerp(swimAmount, 0.0f, swimAngle)

            poseStack.mulPose(Axis.XP.rotationDegrees(lerpedSwimAmount))
            if (entity.isVisuallySwimming) {
                poseStack.translate(0.0f, -1.0f, 0.3f)
            }
        } else {
            super.setupRotations(entity, poseStack, bob, yBodyRot, partialTick, scale)
        }
    }
}

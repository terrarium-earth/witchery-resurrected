package net.msrandom.witchery.client.renderer.entity.model

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.model.PigModel
import net.minecraft.client.model.geom.ModelPart
import net.msrandom.witchery.entity.EntitySpectralFamiliar
import net.msrandom.witchery.util.asRadians
import java.util.function.Consumer

class ModelSpectralFamiliar(root: ModelPart) : PigModel<EntitySpectralFamiliar>(root) {
    var color: Int = -1

    override fun prepareMobModel(
        entity: EntitySpectralFamiliar,
        limbSwing: Float,
        limbSwingAmount: Float,
        partialTick: Float
    ) {
        if (entity.isInSittingPose) {
            body.xRot = 45f.asRadians()
            rightHindLeg.xRot = (-9f).asRadians()
            leftHindLeg.xRot = (-9f).asRadians()
            rightFrontLeg.xRot = (-90f).asRadians()
            leftFrontLeg.xRot = (-90f).asRadians()

            body.y = 14.5f
            head.y = 9f
            leftHindLeg.y = 15.8f
            leftHindLeg.z = -7.0f
            leftFrontLeg.y = 21.0f
            leftFrontLeg.z = 1.0f

            rightHindLeg.y = leftHindLeg.y
            rightHindLeg.z = leftHindLeg.z
            rightFrontLeg.y = leftFrontLeg.y
            rightFrontLeg.z = leftFrontLeg.z
        } else {
            body.xRot = 90f.asRadians()
            body.y = 11f
            head.y = 12f
            leftHindLeg.z = 7f
            leftFrontLeg.z = -5f
            leftFrontLeg.y = 18f

            rightHindLeg.z = leftHindLeg.z
            rightFrontLeg.z = leftFrontLeg.z
            rightFrontLeg.y = leftFrontLeg.y
            leftHindLeg.y = rightFrontLeg.y
            rightHindLeg.y = leftHindLeg.y
        }
    }

    override fun setupAnim(
        entity: EntitySpectralFamiliar,
        limbSwing: Float,
        limbSwingAmount: Float,
        ageInTicks: Float,
        netHeadYaw: Float,
        headPitch: Float
    ) {
        if (entity.isInSittingPose) {
            // Head movement is applied in the super which we're skipping
            head.xRot = headPitch.asRadians()
            head.yRot = netHeadYaw.asRadians()

            return
        }

        val factor = 0.71428573f
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch)
        rightHindLeg.xRot *= factor
        leftHindLeg.xRot *= factor
        rightFrontLeg.xRot *= factor
        leftFrontLeg.xRot *= factor
    }

    override fun renderToBuffer(
        poseStack: PoseStack,
        buffer: VertexConsumer,
        packedLight: Int,
        packedOverlay: Int,
        color: Int,
    ) {
        this.headParts().forEach { part ->
            part.render(
                poseStack,
                buffer,
                packedLight,
                packedOverlay,
                this.color,
            )
        }

        this.bodyParts().forEach { part ->
            part.render(
                poseStack,
                buffer,
                packedLight,
                packedOverlay,
                this.color,
            )
        }
    }
}

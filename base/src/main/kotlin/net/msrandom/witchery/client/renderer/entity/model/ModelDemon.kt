package net.msrandom.witchery.client.renderer.entity.model

import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeDeformation
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.client.model.geom.builders.PartDefinition
import net.minecraft.util.Mth
import net.msrandom.witchery.entity.EntityDemon
import net.msrandom.witchery.util.asRadians
import kotlin.math.abs

// Made by RebelT
class ModelDemon(root: ModelPart) : HumanoidModel<EntityDemon>(root) {
    private val leftWing = body.getChild("left_wing")
    private val rightWing = body.getChild("right_wing")

    override fun setupAnim(
        entity: EntityDemon,
        animationPosition: Float,
        animationSpeed: Float,
        ageInTicks: Float,
        netHeadYaw: Float,
        headPitch: Float
    ) {
        super.setupAnim(entity, animationPosition, animationSpeed, ageInTicks, netHeadYaw, headPitch)

        head.yRot = netHeadYaw.asRadians()
        head.xRot = headPitch.asRadians()

        rightWing.yRot = Mth.cos(animationPosition * 0.6f) * animationSpeed + 0.8f
        leftWing.yRot = Mth.cos(animationPosition * 0.6f + Math.PI.toFloat()) * animationSpeed - 0.8f

        if (attackTime > 0) {
            rightArm.xRot = -2.0f + 1.5f * triangleWave(attackTime * 10)
        }

        if (crouching) {
            head.y *= 3f
        }

        head.y -= 8f
        body.y -= 8f
        leftLeg.y -= 4f
        rightLeg.y -= 4f
        leftArm.y -= 8f
        rightArm.y -= 8f

        leftArm.x -= 1f
        rightArm.x += 1f
    }

    private fun triangleWave(angle: Float) = (abs((angle % 10.0.toFloat() - 5f).toDouble()) / 2.5f - 1.0f).toFloat()

    companion object {
        fun createLayer(deformation: CubeDeformation): LayerDefinition {
            val meshDefinition = MeshDefinition()
            val root = meshDefinition.root

            val head = root.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f, deformation),
                PartPose.ZERO,
            )

            root.addOrReplaceChild(
                "hat",
                CubeListBuilder.create(),
                PartPose.ZERO,
            )

            head.addOrReplaceChild(
                "under_bite",
                CubeListBuilder.create()
                    .texOffs(12, 36)
                    .addBox(-2.0f, -1.0f, -5.0f, 4.0f, 1.0f, 1.0f),
                PartPose.ZERO,
            )

            head.addOrReplaceChild(
                "left_tooth",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(1.0f, -2.0f, -5.0f, 1.0f, 1.0f, 1.0f),
                PartPose.ZERO,
            )

            head.addOrReplaceChild(
                "right_tooth",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-2.0f, -2.0f, -5.0f, 1.0f, 1.0f, 1.0f),
                PartPose.ZERO,
            )

            val leftHorn1 = head.addOrReplaceChild(
                "left_horn_1",
                CubeListBuilder.create()
                    .texOffs(70, 0)
                    .mirror()
                    .addBox(4.0f, -8.0f, -1.5f, 6.0f, 3.0f, 3.0f),
                PartPose.ZERO,
            )

            leftHorn1.addOrReplaceChild(
                "left_horn_2",
                CubeListBuilder.create()
                    .texOffs(24, 0)
                    .mirror()
                    .addBox(7.0f, -12.0f, -1.5f, 3.0f, 4.0f, 3.0f),
                PartPose.ZERO,
            )

            val rightHorn1 = head.addOrReplaceChild(
                "right_horn_1",
                CubeListBuilder.create()
                    .texOffs(70, 0)
                    .addBox(-10.0f, -8.0f, -1.5f, 6.0f, 3.0f, 3.0f),
                PartPose.ZERO,
            )

            rightHorn1.addOrReplaceChild(
                "right_horn_2",
                CubeListBuilder.create()
                    .texOffs(24, 0)
                    .addBox(-10.0f, -12.0f, -1.5f, 3.0f, 4.0f, 3.0f),
                PartPose.ZERO,
            )

            val body = root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                    .texOffs(0, 16)
                    .addBox(-4.0f, 0.0f, -2.0f, 8.0f, 16.0f, 4.0f),
                PartPose.offset(0.0f, -8.0f, 0.0f),
            )

            val leftLeg = root.addOrReplaceChild(
                "left_leg",
                CubeListBuilder.create()
                    .texOffs(0, 36)
                    .mirror()
                    .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 16.0f, 4.0f),
                PartPose.offset(2.0f, 16.0f, 0.0f),
            )

            val leftWing = body.addOrReplaceChild(
                "left_wing",
                CubeListBuilder.create()
                    .texOffs(40, 0)
                    .mirror()
                    .addBox(0.0f, -10.0f, 0.0f, 14.0f, 30.0f, 1.0f),
                PartPose.offsetAndRotation(2.0f, 4.0f, 2.0f, 0.0f, -0.4098033f, 0.0f),
            )

            val rightWing = body.addOrReplaceChild(
                "right_wing",
                CubeListBuilder.create()
                    .texOffs(40, 0)
                    .addBox(-14.0f, -10.0f, 0.0f, 14.0f, 30.0f, 1.0f),
                PartPose.offsetAndRotation(-2.0f, 4.0f, 2.0f, 0.0f, 0.4098033f, 0.0f),
            )

            val rightArm = root.addOrReplaceChild(
                "right_arm",
                CubeListBuilder.create()
                    .texOffs(24, 16)
                    .addBox(-4.0f, -2.0f, -2.0f, 4.0f, 16.0f, 4.0f),
                PartPose.offset(-4.0f, 2.0f, 0.0f),
            )

            val rightLeg = root.addOrReplaceChild(
                "right_leg",
                CubeListBuilder.create()
                    .texOffs(0, 36)
                    .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 16.0f, 4.0f),
                PartPose.offset(-2.0f, 16.0f, 0.0f),
            )

            val leftArm = root.addOrReplaceChild(
                "left_arm",
                CubeListBuilder.create()
                    .texOffs(24, 16)
                    .mirror()
                    .addBox(0.0f, -2.0f, -2.0f, 4.0f, 16.0f, 4.0f, CubeDeformation.NONE),
                PartPose.offset(4.0f, 2.0f, 0.0f),
            )

            return LayerDefinition.create(meshDefinition, 128, 64)
        }
    }
}

package net.msrandom.witchery.brewing.client.renderer.entity

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.model.geom.ModelLayerLocation
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.util.Mth
import net.msrandom.witchery.brewing.entity.EntityLeonard
import kotlin.math.abs

// Made by RebelT
class ModelLeonard(root: ModelPart) : HumanoidModel<EntityLeonard>(root) {
    override fun setupAnim(
        entity: EntityLeonard,
        limbSwing: Float,
        limbSwingAmount: Float,
        ageInTicks: Float,
        netHeadYaw: Float,
        headPitch: Float
    ) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch)
        this.leftLeg.xRot -= Mth.PI * 0.09375f
        this.rightLeg.xRot -= Mth.PI * 0.09375f
        this.leftArm.xRot -= this.body.xRot
        this.rightArm.xRot -= this.body.xRot
        if (attackTime > 0) {
            this.rightArm.xRot = -2.0f + 1.5f * (abs((attackTime * 10 - netHeadYaw) % 10.0f - 5f) - 2.5f) / 2.5f
        }
    }

    companion object {
        @JvmField
        val MODEL_LAYER = ModelLayerLocation(WitcheryBrewing.identifier("leonard"), "main")

        @JvmStatic
        fun createLayer(): LayerDefinition {
            val meshDefinition = MeshDefinition()
            val root = meshDefinition.root

            val body = root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                    .texOffs(16, 16)
                    .addBox(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f),
                PartPose.ZERO,
            )

            root.addOrReplaceChild(
                "hat",
                CubeListBuilder.create(),
                PartPose.ZERO,
            )

            val rightLeg = root.addOrReplaceChild(
                "right_leg",
                CubeListBuilder.create()
                    .texOffs(0, 16)
                    .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 8.0f, 4.0f),
                PartPose.offsetAndRotation(-2.0f, 12.0f, 0.0f, -0.31415927f, 0.0f, 0.0f),
            )

            val rightFoot = rightLeg.addOrReplaceChild(
                "right_foot",
                CubeListBuilder.create()
                    .texOffs(0, 28)
                    .addBox(-2.0f, 3.9f, 2.0f, 4.0f, 8.0f, 4.0f),
                PartPose.ZERO,
            )

            val leftLeg = root.addOrReplaceChild(
                "left_leg",
                CubeListBuilder.create()
                    .texOffs(0, 16)
                    .mirror()
                    .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 8.0f, 4.0f),
                PartPose.offsetAndRotation(2.0f, 12.0f, 0.0f, -0.31415927f, 0.0f, 0.0f),
            )

            val leftFoot = leftLeg.addOrReplaceChild(
                "left_foot",
                CubeListBuilder.create()
                    .texOffs(0, 28)
                    .mirror()
                    .addBox(-2.0f, 3.9f, 2.0f, 4.0f, 8.0f, 4.0f),
                PartPose.ZERO,
            )

            val head = root.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-3.0f, -6.0f, -8.0f, 6.0f, 6.0f, 10.0f),
                PartPose.rotation(0.7853982f, 0.0f, 0.0f),
            )

            val leftHorn = head.addOrReplaceChild(
                "left_horn",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .mirror()
                    .addBox(-2.0f, -12.0f, -4.0f, 2.0f, 8.0f, 2.0f),
                PartPose.rotation(-0.7853982f, 0.0f, 0.4886922f),
            )

            val rightEar = head.addOrReplaceChild(
                "right_ear",
                CubeListBuilder.create()
                    .texOffs(22, 0)
                    .addBox(-6.0f, -5.0f, 1.0f, 3.0f, 2.0f, 1.0f),
                PartPose.ZERO,
            )

            val leftEar = head.addOrReplaceChild(
                "left_ear",
                CubeListBuilder.create()
                    .texOffs(22, 0)
                    .addBox(3.0f, -5.0f, 1.0f, 3.0f, 2.0f, 1.0f),
                PartPose.ZERO,
            )

            val goatee = head.addOrReplaceChild(
                "goatee",
                CubeListBuilder.create()
                    .texOffs(22, 3)
                    .addBox(-1.5f, 4.0f, -5.0f, 3.0f, 4.0f, 1.0f),
                PartPose.rotation(-0.7853982f, 0.0f, 0.0f),
            )

            val backHorn = head.addOrReplaceChild(
                "back_horn",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-1.0f, -8.0f, -6.0f, 2.0f, 8.0f, 2.0f),
                PartPose.rotation(-1.775698f, 0.0f, 0.0f),
            )

            val rightHorn = head.addOrReplaceChild(
                "right_horn",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(0.0f, -12.0f, -4.0f, 2.0f, 8.0f, 2.0f),
                PartPose.rotation(-0.7853982f, 0.0f, -0.4886922f),
            )

            val leftArm = root.addOrReplaceChild(
                "left_arm",
                CubeListBuilder.create()
                    .texOffs(40, 16)
                    .mirror()
                    .addBox(-1.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f),
                PartPose.offset(5.0f, 2.0f, 0.0f),
            )

            val rightArm = root.addOrReplaceChild(
                "right_arm",
                CubeListBuilder.create()
                    .texOffs(40, 16)
                    .addBox(-3.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f),
                PartPose.offset(-5.0f, 2.0f, 0.0f),
            )

            return LayerDefinition.create(meshDefinition, 64, 64)
        }
    }
}

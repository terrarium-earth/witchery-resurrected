package net.msrandom.witchery.mutations.client.renderer.entity.model

import net.msrandom.witchery.mutations.WitcheryMutations
import net.minecraft.client.Minecraft
import net.minecraft.client.model.HierarchicalModel
import net.minecraft.client.model.geom.ModelLayerLocation
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeDeformation
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.util.Mth
import net.msrandom.witchery.mutations.entity.Owl
import net.msrandom.witchery.util.asRadians
import org.joml.Vector2d

// Made by Coda and Mnesikos
class ModelOwl(private val root: ModelPart) : HierarchicalModel<Owl>() {
    private val body = root.getChild("body")
    val head = body.getChild("head")
    private val leftLeg = body.getChild("left_leg")
    private val rightLeg = body.getChild("right_leg")
    private val leftWing = root.getChild("left_wing")
    private val rightWing = root.getChild("right_wing")

    override fun root(): ModelPart = root

    override fun setupAnim(
        entity: Owl,
        limbSwing: Float,
        limbSwingAmount: Float,
        ageInTicks: Float,
        netHeadYaw: Float,
        headPitch: Float,
    ) {
        head.yRot = netHeadYaw.asRadians()
        head.xRot = headPitch.asRadians()

        val flying = entity.isFlying

        if (!flying) {
            body.xRot = 0.0F;
            rightLeg.xRot = 0.0f
            leftLeg.xRot = 0.0f
            leftWing.zRot = Mth.cos((limbSwing + ageInTicks * 0.1f) * 0.55f + 0.4f) * (limbSwingAmount + 0.1f) * 0.3f - 0.075f
            rightWing.zRot = Mth.cos((limbSwing + ageInTicks * 0.1f) * 0.55f + 0.4f) * (limbSwingAmount + 0.1f) * -0.3f + 0.075f
            leftWing.y = 12f
            rightWing.y = 12f
            leftWing.z = 0f
            rightWing.z = 0f

            if (!entity.isInSittingPose) {
                rightLeg.yRot = Mth.cos(limbSwing * 2f) * 0.15f + 0.15f
                leftLeg.yRot = -rightLeg.yRot
            } else {
                rightLeg.yRot = -0.1f
                leftLeg.yRot = -rightLeg.yRot
            }
        } else {
            val partialTick = Minecraft.getInstance().timer.getGameTimeDeltaPartialTick(false)
            val yRot = Mth.lerp(partialTick, entity.yBodyRotO, entity.yBodyRot) - 270
            val deltaMovement = entity.getDeltaMovementLerped(partialTick)

            val x = Mth.cos(yRot.asRadians()).toDouble()
            val z = Mth.sin(yRot.asRadians()).toDouble()

            val horizontalLookDirection = Vector2d(x, z)
            val movement = Vector2d(deltaMovement.x(), deltaMovement.z())
            val horizontalSpeed = movement.length()

            val tilt = if (horizontalSpeed < 0.001) {
                0f
            } else {
                // Tilt based on the speed relative to the rotation of the body
                horizontalLookDirection.dot(movement / horizontalSpeed)
                    .toFloat()
                    .coerceAtLeast(0f) * horizontalSpeed.toFloat() * Mth.HALF_PI
            }

            rightLeg.yRot = 0f
            leftLeg.yRot = 0f
            body.xRot = (Mth.cos(limbSwing * 0.1f) * 0.15f + 0.8f) * tilt
            rightLeg.xRot = (Mth.cos(limbSwing * 0.1f) * 0.15f + 0.8f) * tilt
            leftLeg.xRot = (Mth.cos(limbSwing * 0.1f) * 0.15f + 0.8f) * tilt
            leftWing.zRot = Mth.cos(ageInTicks * 0.55f + 0.4f) * 0.75f - 0.8f
            rightWing.zRot = Mth.cos(ageInTicks * 0.55f + 0.4f) * -0.75f + 0.8f
            leftWing.y = 12f + Mth.sin(body.xRot) * Mth.HALF_PI
            rightWing.y = 12f + Mth.sin(body.xRot) * Mth.HALF_PI
            leftWing.z = Mth.sin(body.xRot) * -Mth.PI * 1.333333f
            rightWing.z = Mth.sin(body.xRot) * -Mth.PI * 1.333333f
        }
    }

    companion object {
        @JvmField
        val MODEL_LAYER = ModelLayerLocation(WitcheryMutations.identifier("owl"), "main")

        @JvmStatic
        fun createLayer(deformation: CubeDeformation): LayerDefinition {
            val meshDefinition = MeshDefinition()
            val root = meshDefinition.root

            val body = root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                    .texOffs(24, 0)
                    .addBox(-3.5f, -6.0f, -3.5f, 7.0f, 12.0f, 7.0f, deformation),
                PartPose.offset(0.0f, 17.0f, 0.0f),
            )

            val head = body.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-3.0f, -5.0f, -3.0f, 6.0f, 6.0f, 6.0f, deformation),
                PartPose.offset(0.0f, -6.0f, 0.0f),
            )

            val rightEar = head.addOrReplaceChild(
                "right_ear",
                CubeListBuilder.create()
                    .texOffs(18, 0)
                    .mirror()
                    .addBox(-2.0f, -3.0f, 0.0f, 2.0f, 3.0f, 0.0f, deformation),
                PartPose.offset(-2.0f, -4.0f, -1.0f),
            )

            val leftEar = head.addOrReplaceChild(
                "left_ear",
                CubeListBuilder.create()
                    .texOffs(18, 0)
                    .addBox(0.0f, -3.0f, 0.0f, 2.0f, 3.0f, 0.0f, deformation),
                PartPose.offset(2.0f, -4.0f, -1.0f),
            )

            val beak = head.addOrReplaceChild(
                "beak",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-0.5f, 0.0f, -2.0f, 1.0f, 2.0f, 2.0f, deformation),
                PartPose.offset(0.0f, -2.5f, -3.0f),
            )

            val rightLeg = body.addOrReplaceChild(
                "right_leg",
                CubeListBuilder.create()
                    .texOffs(0, 12)
                    .mirror()
                    .addBox(-1.5f, 0.0f, -4.0f, 3.0f, 1.0f, 5.0f, deformation),
                PartPose.offset(-2.0f, 6.0f, 0.0f),
            )

            val rightWing = root.addOrReplaceChild(
                "right_wing",
                CubeListBuilder.create()
                    .texOffs(10, 12)
                    .mirror()
                    .addBox(-0.5f, -1.0f, -3.0f, 1.0f, 12.0f, 6.0f, deformation),
                PartPose.offset(-4.0f, 17f-5.0f, 0.0f),
            )

            val leftLeg = body.addOrReplaceChild(
                "left_leg",
                CubeListBuilder.create()
                    .texOffs(0, 12)
                    .addBox(-1.5f, 0.0f, -4.0f, 3.0f, 1.0f, 5.0f, deformation),
                PartPose.offset(2.0f, 6.0f, 0.0f),
            )

            val leftWing = root.addOrReplaceChild(
                "left_wing",
                CubeListBuilder.create()
                    .texOffs(10, 12)
                    .addBox(-0.5f, -1.0f, -3.0f, 1.0f, 12.0f, 6.0f, deformation),
                PartPose.offset(4.0f, 17f-5.0f, 0.0f),
            )

            return LayerDefinition.create(meshDefinition, 64, 32)
        }
    }
}

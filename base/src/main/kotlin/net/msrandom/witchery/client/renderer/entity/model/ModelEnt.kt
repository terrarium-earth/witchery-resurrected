package net.msrandom.witchery.client.renderer.entity.model

import net.minecraft.client.model.HierarchicalModel
import net.minecraft.client.model.ListModel
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.util.Mth
import net.msrandom.witchery.entity.EntityEnt
import kotlin.math.abs

class ModelEnt(root: ModelPart) : HierarchicalModel<EntityEnt>() {
    val body: ModelPart = root.getChild("body")
    val leftArm: ModelPart = body.getChild("left_arm")
    val rightArm: ModelPart = body.getChild("right_arm")
    val leftLeg: ModelPart = body.getChild("left_leg")
    val rightLeg: ModelPart = body.getChild("right_leg")

    override fun root() = body

    override fun prepareMobModel(entity: EntityEnt, animationPosition: Float, animationSpeed: Float, partialTicks: Float) {
        if (attackTime > 0) {
            rightArm.xRot = triangleWave(attackTime * 10, 10.0f) * 1.2f
            leftArm.xRot = triangleWave(attackTime * 10, 10.0f) * 1.2f
        } else {
            rightArm.xRot = (-0.2f + 1.5f * triangleWave(animationPosition, 13.0f)) * animationSpeed * 0.1f
            leftArm.xRot = (-0.2f - 1.5f * triangleWave(animationPosition, 13.0f)) * animationSpeed * 0.1f
        }
    }

    private fun triangleWave(animationPosition: Float, interval: Float): Float {
        return ((abs((animationPosition % interval - interval * 0.5f).toDouble()) - interval * 0.25f) / (interval * 0.25f)).toFloat()
    }

    override fun setupAnim(entity: EntityEnt, animationPosition: Float, animationSpeed: Float, ageInTicks: Float, netHeadYaw: Float, headPitch: Float) {
        if (entity.isScreaming) {
            val legAngle = Mth.cos(animationPosition * 1.3324f) * 0.4f * animationSpeed
            leftLeg.xRot = -legAngle
            rightLeg.xRot = legAngle
            body.y = 24f
        } else {
            body.y = 33f
        }
    }

    companion object {
        fun createLayer(): LayerDefinition {
            val meshDefinition = MeshDefinition()
            val root = meshDefinition.root

            val body = root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-7.0f, -73.0f, -7.0f, 14.0f, 64.0f, 14.0f)
                    .texOffs(56, 41)
                    .addBox(-7.0f, -80.0f, -7.0f, 14.0f, 7.0f, 14.0f),
                PartPose.offset(0.0f, 24.0f, 0.0f),
            )

            val rightArm = body.addOrReplaceChild(
                "right_arm",
                CubeListBuilder.create()
                    .texOffs(56, 0)
                    .addBox(-9.0f, -4.0f, -4.5f, 9.0f, 32.0f, 9.0f),
                PartPose.offset(-7.0f, -28.0f, -1.0f),
            )

            val leftArm = body.addOrReplaceChild(
                "left_arm",
                CubeListBuilder.create()
                    .texOffs(56, 0)
                    .addBox(0.0f, -4.0f, -4.5f, 9.0f, 32.0f, 9.0f),
                PartPose.offset(7.0f, -28.0f, -1.0f),
            )

            val leftLeg = body.addOrReplaceChild(
                "left_leg",
                CubeListBuilder.create()
                    .texOffs(92, 0)
                    .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 9.0f, 4.0f),
                PartPose.offset(4.0f, -9.0f, 3.0f),
            )

            val rightLeg = body.addOrReplaceChild(
                "right_leg",
                CubeListBuilder.create()
                    .texOffs(92, 0)
                    .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 9.0f, 4.0f),
                PartPose.offset(-4.0f, -9.0f, 3.0f),
            )

            return LayerDefinition.create(meshDefinition, 128, 128)
        }
    }
}

package net.msrandom.witchery.client.renderer.entity.model

import net.minecraft.client.model.HierarchicalModel
import net.minecraft.client.model.ListModel
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.msrandom.witchery.entity.monster.EntityMandrake
import kotlin.math.abs

// Made by Coda and Izen
class ModelMandrake(root: ModelPart) : HierarchicalModel<EntityMandrake>() {
    val torso: ModelPart = root.getChild("torso")
    val head: ModelPart = torso.getChild("head")
    val leftArm: ModelPart = torso.getChild("left_arm")
    val rightArm: ModelPart = torso.getChild("right_arm")

    override fun setupAnim(entity: EntityMandrake, limbSwing: Float, limbSwingAmount: Float, ageInTicks: Float, netHeadYaw: Float, headPitch: Float) {}

    override fun root() = torso

    override fun prepareMobModel(entity: EntityMandrake, animationPosition: Float, animationSpeed: Float, partialTickTime: Float) {
        rightArm.xRot = (triangleWave(animationPosition) * 1.5f - 0.2f) * animationSpeed
        leftArm.xRot = (triangleWave(animationPosition) * -1.5f - 0.2f) * animationSpeed
    }

    private fun triangleWave(angle: Float) = (abs((angle % 13.0f - 6.5f).toDouble()) / 3.25f - 1.0f).toFloat()

    companion object {
        fun createLayer(): LayerDefinition {
            val meshDefinition = MeshDefinition()
            val root = meshDefinition.root

            val torso = root.addOrReplaceChild(
                "torso",
                CubeListBuilder.create()
                    .texOffs(44, 14)
                    .addBox(-2.5f, -3.5f, -2.5f, 5.0f, 6.0f, 5.0f),
                PartPose.offset(0.0f, 17.5f, 0.0f),
            )

            val rightLeg = torso.addOrReplaceChild(
                "right_leg",
                CubeListBuilder.create()
                    .texOffs(0, 10)
                    .addBox(0.0f, 0.0f, -1.0f, 2.0f, 4.0f, 2.0f),
                PartPose.offset(0.4f, 2.5f, 0.0f),
            )

            val rightArm = torso.addOrReplaceChild(
                "right_arm",
                CubeListBuilder.create()
                    .texOffs(14, 0)
                    .mirror()
                    .addBox(0.0f, 0.0f, -1.0f, 2.0f, 5.0f, 2.0f),
                PartPose.offsetAndRotation(1.0f, -2.0f, 0.0f, 0.0f, 0.0f, -0.5235988f),
            )

            val leftLeg = torso.addOrReplaceChild(
                "left_leg",
                CubeListBuilder.create()
                    .texOffs(0, 10)
                    .mirror()
                    .addBox(-2.0f, 0.0f, -1.0f, 2.0f, 4.0f, 2.0f),
                PartPose.offset(-0.4f, 2.5f, 0.0f),
            )

            val leftArm = torso.addOrReplaceChild(
                "left_arm",
                CubeListBuilder.create()
                    .texOffs(14, 0)
                    .addBox(-2.0f, 0.0f, -1.0f, 2.0f, 5.0f, 2.0f),
                PartPose.offsetAndRotation(-1.0f, -2.0f, 0.0f, 0.0f, 0.0f, 0.5235988f),
            )

            val head = torso.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                    .texOffs(48, 0)
                    .addBox(-2.0f, -4.0f, -2.0f, 4.0f, 4.0f, 4.0f),
                PartPose.offset(0.0f, -3.5f, 0.0f),
            )

            val leaves1 = head.addOrReplaceChild(
                "leaves_1",
                CubeListBuilder.create()
                    .texOffs(10, 20)
                    .addBox(0.0f, -2.0f, -2.5f, 0.0f, 3.0f, 5.0f),
                PartPose.offset(-1.5f, -5.0f, 0.0f),
            )

            val leaves4 = head.addOrReplaceChild(
                "leaves_4",
                CubeListBuilder.create()
                    .texOffs(0, 20)
                    .addBox(0.0f, -3.0f, -2.5f, 0.0f, 3.0f, 5.0f),
                PartPose.offsetAndRotation(0.0f, -4.0f, -1.5f, 0.0f, 1.5707964f, 0.0f),
            )

            val leaves2 = head.addOrReplaceChild(
                "leaves_2",
                CubeListBuilder.create()
                    .texOffs(10, 20)
                    .addBox(0.0f, -2.0f, -2.5f, 0.0f, 3.0f, 5.0f),
                PartPose.offset(1.5f, -5.0f, 0.0f),
            )

            val leaves3 = head.addOrReplaceChild(
                "leaves_3",
                CubeListBuilder.create()
                    .texOffs(0, 20)
                    .addBox(0.0f, -3.0f, -2.5f, 0.0f, 3.0f, 5.0f),
                PartPose.offsetAndRotation(0.0f, -4.0f, 1.5f, 0.0f, 1.5707964f, 0.0f),
            )

            return LayerDefinition.create(meshDefinition, 64, 32)
        }
    }
}

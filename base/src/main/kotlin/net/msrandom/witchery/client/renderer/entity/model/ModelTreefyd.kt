package net.msrandom.witchery.client.renderer.entity.model

import net.minecraft.client.model.HierarchicalModel
import net.minecraft.client.model.geom.ModelLayerLocation
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.util.Mth
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.entity.EntityTreefyd
import net.msrandom.witchery.util.asRadians

//Made by RebelT
class ModelTreefyd(root: ModelPart) : HierarchicalModel<EntityTreefyd>() {
    private val body = root.getChild("body")
    private val armLeft = body.getChild("arm_left")
    private val armRight = body.getChild("arm_right")
    private val legLeft = body.getChild("leg_left")
    private val legRight = body.getChild("leg_right")
    private val head = body.getChild("neck_base").getChild("neck").getChild("head")

    override fun root(): ModelPart = body

    override fun setupAnim(
        entity: EntityTreefyd,
        limbSwing: Float,
        limbSwingAmount: Float,
        ageInTicks: Float,
        netHeadYaw: Float,
        headPitch: Float
    ) {
        this.head.xRot = headPitch.asRadians()
        this.head.yRot = netHeadYaw.asRadians()
        this.legRight.xRot = Mth.cos(limbSwing * 0.6662f) * 1.4f * limbSwingAmount
        this.legLeft.xRot = Mth.cos(limbSwing * 0.6662f + Math.PI.toFloat()) * 1.4f * limbSwingAmount
        this.armRight.xRot = Mth.cos(limbSwing * 0.6662f + Math.PI.toFloat()) * 1.4f * limbSwingAmount
        this.armLeft.xRot = Mth.cos(limbSwing * 0.6662f) * 1.4f * limbSwingAmount
    }

    companion object {
        @JvmField
        val MODEL_LAYER = ModelLayerLocation(WitcheryResurrected.identifier("treefyd"), "main")

        @JvmStatic
        fun createLayer(): LayerDefinition {
            val meshDefinition = MeshDefinition()
            val root = meshDefinition.root

            val body = root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 20.0f, 4.0f),
                PartPose.offset(0.0f, -4.0f, 0.0f),
            )

            val neckBase = body.addOrReplaceChild(
                "neck_base",
                CubeListBuilder.create()
                    .texOffs(20, 0)
                    .addBox(-2.0f, -4.0f, -10.0f, 4.0f, 4.0f, 12.0f),
                PartPose.ZERO,
            )

            val neck = neckBase.addOrReplaceChild(
                "neck",
                CubeListBuilder.create()
                    .texOffs(16, 0)
                    .addBox(-2.0f, 0.0f, -10.0f, 4.0f, 8.0f, 4.0f),
                PartPose.ZERO,
            )

            val head = neck.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                    .texOffs(10, 22)
                    .addBox(-2.0f, -2.0f, -6.0f, 4.0f, 4.0f, 6.0f),
                PartPose.offset(0.0f, 6.0f, -10.0f),
            )

            val petals = head.addOrReplaceChild(
                "petals",
                CubeListBuilder.create()
                    .texOffs(24, 32)
                    .addBox(-10.0f, -10.0f, -0.5f, 20.0f, 20.0f, 0.0f),
                PartPose.ZERO,
            )

            val legLeft = body.addOrReplaceChild(
                "leg_left",
                CubeListBuilder.create()
                    .texOffs(24, 16)
                    .addBox(-2.0f, 0.0f, -0.0f, 4.0f, 8.0f, 4.0f),
                PartPose.offset(2.0f, 20.0f, 1.0f),
            )

            val armLeft = body.addOrReplaceChild(
                "arm_left",
                CubeListBuilder.create()
                    .texOffs(24, 16)
                    .addBox(-2.0f, 0.0f, -4.0f, 4.0f, 8.0f, 4.0f),
                PartPose.offset(2.0f, 20.0f, -1.0f),
            )

            val legRight = body.addOrReplaceChild(
                "leg_right",
                CubeListBuilder.create()
                    .texOffs(24, 16)
                    .addBox(-2.0f, 0.0f, -0.0f, 4.0f, 8.0f, 4.0f),
                PartPose.offset(-2.0f, 20.0f, 1.0f),
            )

            val weeds2 = body.addOrReplaceChild(
                "weeds2",
                CubeListBuilder.create()
                    .texOffs(0, 32)
                    .addBox(-6.0f, 0.0f, 0.0f, 12.0f, 20.0f, 0.0f),
                PartPose.rotation(0.0f, 1.5707964f, 0.0f),
            )

            val armRight = body.addOrReplaceChild(
                "arm_right",
                CubeListBuilder.create()
                    .texOffs(24, 16)
                    .addBox(-2.0f, 0.0f, -4.0f, 4.0f, 8.0f, 4.0f),
                PartPose.offset(-2.0f, 20.0f, -1.0f),
            )

            val weeds1 = body.addOrReplaceChild(
                "weeds1",
                CubeListBuilder.create()
                    .texOffs(0, 32)
                    .addBox(-6.0f, 0.0f, 0.0f, 12.0f, 20.0f, 0.0f),
                PartPose.ZERO,
            )

            return LayerDefinition.create(meshDefinition, 64, 64)
        }
    }
}

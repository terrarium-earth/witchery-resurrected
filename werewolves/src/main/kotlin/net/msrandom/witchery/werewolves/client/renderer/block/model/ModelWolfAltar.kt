package net.msrandom.witchery.werewolves.client.renderer.block.model

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.model.Model
import net.minecraft.client.model.geom.ModelLayerLocation
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.client.renderer.RenderType
import net.minecraft.resources.ResourceLocation
import java.util.function.Function

// Made by RebelT
class ModelWolfAltar(root: ModelPart) : Model(RenderType::entityCutoutNoCull) {
    private val body = root.getChild("body")

    override fun renderToBuffer(
        poseStack: PoseStack,
        buffer: VertexConsumer,
        packedLight: Int,
        packedOverlay: Int,
        color: Int
    ) = body.render(poseStack, buffer, packedLight, packedOverlay, color)

    companion object {
        @JvmField
        val LAYER_ID = ModelLayerLocation(WitcheryWerewolves.identifier("wolf_altar"), "main")

        @JvmStatic
        fun createLayer(): LayerDefinition {
            val meshDefinition = MeshDefinition()
            val root = meshDefinition.root

            val body = root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                    .texOffs(0, 12)
                    .addBox(-5.0f, 0.0f, -2.0f, 10.0f, 7.0f, 6.0f),
                PartPose.offsetAndRotation(0.0f, -5.0f, -1.0f, 0.34906584f, 0.0f, 0.0f),
            )

            val pedestal = body.addOrReplaceChild(
                "pedestal",
                CubeListBuilder.create()
                    .texOffs(61, 0)
                    .addBox(-8.0f, 24.0f, -7.0f, 16.0f, 5.0f, 16.0f),
                PartPose.rotation(-0.34906584f, 0.0f, 0.0f),
            )

            val armLeft = body.addOrReplaceChild(
                "arm_left",
                CubeListBuilder.create()
                    .texOffs(32, 12)
                    .mirror()
                    .addBox(-1.0f, -1.0f, -2.0f, 4.0f, 14.0f, 4.0f),
                PartPose.offsetAndRotation(5.0f, 2.0f, 1.0f, -1.0016445f, -0.22759093f, 0.0f),
            )

            val hip = body.addOrReplaceChild(
                "hip",
                CubeListBuilder.create()
                    .texOffs(0, 25)
                    .addBox(-4.0f, 0.0f, -2.0f, 8.0f, 7.0f, 5.0f),
                PartPose.offset(0.0f, 7.0f, 0.0f),
            )

            val legRight = hip.addOrReplaceChild(
                "leg_right",
                CubeListBuilder.create()
                    .texOffs(0, 46)
                    .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 9.0f, 4.0f),
                PartPose.offsetAndRotation(-2.0f, 6.0f, 0.0f, -0.8651597f, 0.27314404f, 0.0f),
            )

            val legRight2 = legRight.addOrReplaceChild(
                "leg_right2",
                CubeListBuilder.create()
                    .texOffs(16, 46)
                    .addBox(-2.0f, 5.0f, 2.0f, 4.0f, 9.0f, 4.0f),
                PartPose.ZERO,
            )

            val legLeft = hip.addOrReplaceChild(
                "leg_left",
                CubeListBuilder.create()
                    .texOffs(0, 46)
                    .mirror()
                    .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 9.0f, 4.0f),
                PartPose.offsetAndRotation(2.0f, 6.0f, 0.0f, -1.0927507f, -0.27314404f, 0.0f),
            )

            val legLeft2 = legLeft.addOrReplaceChild(
                "leg_left2",
                CubeListBuilder.create()
                    .texOffs(16, 46)
                    .mirror()
                    .addBox(-2.0f, 5.0f, 2.0f, 4.0f, 9.0f, 4.0f),
                PartPose.ZERO,
            )

            val tail = hip.addOrReplaceChild(
                "tail",
                CubeListBuilder.create()
                    .texOffs(48, 8)
                    .addBox(-1.5f, 0.0f, -1.5f, 3.0f, 8.0f, 3.0f),
                PartPose.offset(0.0f, 5.5f, 2.0f),
            )

            val joint = body.addOrReplaceChild(
                "joint",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f),
                PartPose.rotation(-0.34906584f, 0.0f, 0.0f),
            )

            val head = joint.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-3.5f, -4.0f, -4.5f, 7.0f, 6.0f, 6.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -1.0f, 0.31869712f, 0.0f, 0.0f),
            )

            val headBottomFluff = head.addOrReplaceChild(
                "head_bottom_fluff",
                CubeListBuilder.create()
                    .texOffs(36, 0)
                    .addBox(-3.5f, 2.0f, -4.5f, 7.0f, 2.0f, 6.0f),
                PartPose.ZERO,
            )

            val earRight = head.addOrReplaceChild(
                "ear_right",
                CubeListBuilder.create()
                    .texOffs(30, 0)
                    .addBox(-3.0f, -6.0f, -1.5f, 2.0f, 2.0f, 1.0f),
                PartPose.ZERO,
            )

            val headBackFluff = head.addOrReplaceChild(
                "head_back_fluff",
                CubeListBuilder.create()
                    .texOffs(26, 30)
                    .addBox(-3.5f, -4.0f, 1.5f, 7.0f, 6.0f, 3.0f),
                PartPose.ZERO,
            )

            val earLeft = head.addOrReplaceChild(
                "ear_left",
                CubeListBuilder.create()
                    .texOffs(30, 0)
                    .addBox(1.0f, -6.0f, -1.5f, 2.0f, 2.0f, 1.0f),
                PartPose.ZERO,
            )

            val snout = head.addOrReplaceChild(
                "snout",
                CubeListBuilder.create()
                    .texOffs(20, 0)
                    .addBox(-1.5f, -1.0f, -7.5f, 3.0f, 3.0f, 3.0f),
                PartPose.ZERO,
            )

            val armRight = body.addOrReplaceChild(
                "arm_right",
                CubeListBuilder.create()
                    .texOffs(32, 12)
                    .addBox(-3.0f, -1.0f, -2.0f, 4.0f, 14.0f, 4.0f),
                PartPose.offsetAndRotation(-5.0f, 2.0f, 1.0f, -2.5953045f, 0.27314404f, 0.0f),
            )

            val spear = armRight.addOrReplaceChild(
                "spear",
                CubeListBuilder.create()
                    .texOffs(48, 20)
                    .addBox(-1.5f, -15.0f, -12.0f, 1.0f, 30.0f, 1.0f),
                PartPose.rotation(1.5707964f, 0.0f, 0.0f),
            )

            val spearHead = armRight.addOrReplaceChild(
                "spear_head",
                CubeListBuilder.create()
                    .texOffs(48, 51)
                    .addBox(-1.0f, 13.0f, -13.0f, 0.0f, 6.0f, 3.0f),
                PartPose.rotation(1.5707964f, 0.0f, 0.0f),
            )

            val bodyFluff = body.addOrReplaceChild(
                "body_fluff",
                CubeListBuilder.create()
                    .texOffs(0, 37)
                    .addBox(-5.0f, 7.0f, -2.0f, 10.0f, 3.0f, 6.0f),
                PartPose.ZERO,
            )

            return LayerDefinition.create(meshDefinition, 128, 64)
        }
    }
}

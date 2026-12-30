package net.msrandom.witchery.client.renderer.block.model

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.model.Model
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeDeformation
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.client.renderer.RenderType
import net.minecraft.resources.ResourceLocation
import java.util.function.Function

class ModelGoddessStatue(root: ModelPart) : Model(RenderType::entityCutoutNoCull) {
    private val body = root.getChild("body")
    private val main = root.getChild("main")

    override fun renderToBuffer(poseStack: PoseStack, buffer: VertexConsumer, packedLight: Int, packedOverlay: Int, color: Int) {
        body.render(poseStack, buffer, packedLight, packedOverlay, color)
        main.render(poseStack, buffer, packedLight, packedOverlay, color)
    }

    companion object {
        fun createLayer(): LayerDefinition {
            val meshDefinition = MeshDefinition()
            val root = meshDefinition.root

            val body = root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                    .texOffs(16, 16)
                    .addBox(-4.0f, 0.0f, -1.5f, 8.0f, 12.0f, 4.0f)
                    .texOffs(16, 32)
                    .addBox(-4.0f, 0.0f, -1.5f, 8.0f, 12.0f, 4.0f, CubeDeformation(0.25f)),
                PartPose.offsetAndRotation(0.0f, -2.0f, -0.5f, 0.0436f, 0.0f, 0.0f),
            )

            val rightLeg = body.addOrReplaceChild(
                "right_leg",
                CubeListBuilder.create()
                    .texOffs(0, 16)
                    .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f)
                    .texOffs(0, 32)
                    .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, CubeDeformation(0.25f)),
                PartPose.offsetAndRotation(-1.9f, 12.0f, 0.5f, -0.1309f, 0.0f, 0.0f),
            )

            val leftLeg = body.addOrReplaceChild(
                "left_leg",
                CubeListBuilder.create()
                    .texOffs(16, 48)
                    .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f)
                    .texOffs(0, 48)
                    .addBox(-2.0f, -0.2f, -2.0f, 4.0f, 12.0f, 4.0f, CubeDeformation(0.25f)),
                PartPose.offsetAndRotation(1.9f, 12.0f, 0.5f, -0.1745f, 0.0f, 0.0f),
            )

            val rightArm = body.addOrReplaceChild(
                "right_arm",
                CubeListBuilder.create()
                    .texOffs(40, 16)
                    .addBox(-2.0f, -2.0f, -2.0f, 3.0f, 12.0f, 4.0f)
                    .texOffs(40, 32)
                    .addBox(-2.0f, -2.0f, -2.0f, 3.0f, 12.0f, 4.0f, CubeDeformation(0.25f)),
                PartPose.offsetAndRotation(-5.0f, 2.0f, 0.5f, 0.1745f, -1.0472f, 0.0f),
            )

            val leftArm = body.addOrReplaceChild(
                "left_arm",
                CubeListBuilder.create()
                    .texOffs(32, 48)
                    .addBox(-1.0f, -2.0f, -2.0f, 3.0f, 12.0f, 4.0f)
                    .texOffs(48, 48)
                    .addBox(-1.0f, -2.0f, -2.0f, 3.0f, 12.0f, 4.0f, CubeDeformation(0.25f)),
                PartPose.offsetAndRotation(5.0f, 2.0f, 0.5f, 0.1745f, 1.0472f, 0.0f),
            )

            val head = body.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f)
                    .texOffs(54, 0)
                    .addBox(-4.0f, -8.0f, -4.0f, 8.0f, 12.0f, 8.0f, CubeDeformation(0.5f)),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.5f, 0.3927f, 0.0f, 0.0f),
            )

            val main = root.addOrReplaceChild(
                "main",
                CubeListBuilder.create()
                    .texOffs(64, 45)
                    .addBox(-8.0f, -3.0f, -8.0f, 16.0f, 3.0f, 16.0f)
                    .texOffs(88, 29)
                    .addBox(-6.0f, -11.0f, 0.0f, 12.0f, 8.0f, 8.0f)
                    .texOffs(80, 15)
                    .addBox(-8.0f, -17.0f, 0.0f, 16.0f, 6.0f, 8.0f),
                PartPose.offset(0.0f, 24.0f, 0.0f),
            )

            return LayerDefinition.create(meshDefinition, 128, 64)
        }
    }
}

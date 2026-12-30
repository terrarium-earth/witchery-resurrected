package net.msrandom.witchery.client.renderer.entity.model

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.model.Model
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.client.renderer.RenderType
import net.minecraft.resources.ResourceLocation
import java.util.function.Function

class ModelBroom(root: ModelPart) :
    Model(RenderType::entityCutoutNoCull) {
    private val body = root.getChild("body")
    val brushWood = root.getChild("brush_wood")

    override fun renderToBuffer(
        poseStack: PoseStack,
        buffer: VertexConsumer,
        packedLight: Int,
        packedOverlay: Int,
        color: Int
    ) {
        body.render(poseStack, buffer, packedLight, packedOverlay, color)
    }

    companion object {
        fun createLayer(): LayerDefinition {
            val meshDefinition = MeshDefinition()
            val root = meshDefinition.root

            val body = root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                    .texOffs(1, 1)
                    .addBox(-1.0f, -6.0f, -8.0f, 2.0f, 2.0f, 23.0f)
                    .texOffs(28, 19)
                    .addBox(-1.5f, -6.5f, 13.9f, 3.0f, 3.0f, 2.0f),
                PartPose.offset(0.0f, 24.0f, -6.0f),
            )

            val brushWood = root.addOrReplaceChild(
                "brush_wood",
                CubeListBuilder.create(),
                PartPose.offset(0.0f, 24.0f, 0.0f),
            )

            val brushWood1 = brushWood.addOrReplaceChild(
                "brush_wood_1",
                CubeListBuilder.create()
                    .texOffs(12, 26)
                    .addBox(0.0f, -10.5f, 15.0f, 0.0f, 11.0f, 14.0f),
                PartPose.offset(0.0f, 0.0f, -6.0f),
            )

            val brushWood2 = brushWood.addOrReplaceChild(
                "brush_wood_2",
                CubeListBuilder.create()
                    .texOffs(12, 26)
                    .addBox(0.0f, -5.5f, -6.0f, 0.0f, 11.0f, 14.0f),
                PartPose.offsetAndRotation(0.0f, -5.0f, 15.0f, 0.0f, 0.0f, -0.7854f),
            )

            val brushWood3 = brushWood.addOrReplaceChild(
                "brush_wood_3",
                CubeListBuilder.create()
                    .texOffs(12, 26)
                    .addBox(0.0f, -5.5f, -6.0f, 0.0f, 11.0f, 14.0f),
                PartPose.offsetAndRotation(0.0f, -5.0f, 15.0f, 0.0f, 0.0f, 0.7854f),
            )

            val brushWood4 = brushWood.addOrReplaceChild(
                "brush_wood_4",
                CubeListBuilder.create()
                    .texOffs(12, 26)
                    .addBox(0.0f, -5.5f, -6.0f, 0.0f, 11.0f, 14.0f),
                PartPose.offsetAndRotation(0.0f, -5.0f, 15.0f, 0.0f, 0.0f, 1.5708f),
            )

            return LayerDefinition.create(meshDefinition, 64, 64)
        }
    }
}

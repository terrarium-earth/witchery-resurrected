package net.msrandom.witchery.dreams.client.renderer.block

import net.msrandom.witchery.dreams.WitcheryDreams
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

class ModelSpinningWheel(root: ModelPart) : Model(Function { location: ResourceLocation? -> RenderType.entityCutoutNoCull(location) }) {
    private val body = root.getChild("body")

    val wheel: ModelPart = body.getChild("wheel")
    val wool: ModelPart = body.getChild("wool")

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
        @JvmField
        val MODEL_LAYER = ModelLayerLocation(WitcheryDreams.identifier("spinning_wheel"), "main")

        @JvmStatic
        fun createLayer(): LayerDefinition {
            val meshDefinition = MeshDefinition()
            val root = meshDefinition.root

            val body = root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                    .texOffs(0, 5)
                    .addBox(-2.3f, -11.9f, -1.5f, 1.0f, 6.0f, 1.0f)
                    .texOffs(0, 5)
                    .addBox(-2.3f, -11.8f, 0.5f, 1.0f, 6.0f, 1.0f),
                PartPose.offset(0.0f, 24.0f, 0.0f),
            )

            val southBLeg = body.addOrReplaceChild(
                "south_b_leg",
                CubeListBuilder.create()
                    .texOffs(0, 5)
                    .addBox(-0.5f, -5.0f, -0.5f, 1.0f, 10.0f, 1.0f),
                PartPose.offsetAndRotation(5.25f, -4.4f, -2.3f, -0.3491f, 0.0f, 0.0f),
            )

            val table = body.addOrReplaceChild(
                "table",
                CubeListBuilder.create()
                    .texOffs(0, 5)
                    .addBox(-6.0f, -7.0f, -2.5f, 13.0f, 1.0f, 5.0f),
                PartPose.offsetAndRotation(3.0f, -1.0f, 0.0f, 0.0f, 0.0f, -0.4363f),
            )

            val woolHolder = body.addOrReplaceChild(
                "wool_holder",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-3.0f, -0.5f, -0.5f, 6.0f, 1.0f, 1.0f),
                PartPose.offsetAndRotation(4.5f, -11.6f, 0.0f, 0.0f, 0.0f, 1.5708f),
            )

            val northBLeg = body.addOrReplaceChild(
                "north_b_leg",
                CubeListBuilder.create()
                    .texOffs(0, 5)
                    .addBox(4.75f, -9.0f, 2.0f, 1.0f, 10.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, 0.2f, 1.3f, 0.3491f, 0.0f, 0.0f),
            )

            val northLeg = body.addOrReplaceChild(
                "north_leg",
                CubeListBuilder.create()
                    .texOffs(0, 9)
                    .addBox(-0.5f, -3.0f, -0.5f, 1.0f, 6.0f, 1.0f),
                PartPose.offsetAndRotation(-3.5f, -2.3f, -1.6f, -0.3491f, 0.0f, 0.0f),
            )

            val southLeg = body.addOrReplaceChild(
                "south_leg",
                CubeListBuilder.create()
                    .texOffs(0, 9)
                    .addBox(-0.5f, -3.0f, -0.5f, 1.0f, 6.0f, 1.0f),
                PartPose.offsetAndRotation(-3.5f, -2.3f, 1.6f, 0.3491f, 0.0f, 0.0f),
            )

            val wheel = body.addOrReplaceChild(
                "wheel",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-3.0414f, -2.0586f, -0.5f, 1.0f, 4.0f, 1.0f)
                    .texOffs(0, 0)
                    .addBox(-3.0414f, -3.0586f, -0.5f, 6.0f, 1.0f, 1.0f)
                    .texOffs(0, 0)
                    .addBox(-3.0414f, 1.9414f, -0.5f, 6.0f, 1.0f, 1.0f)
                    .texOffs(0, 0)
                    .addBox(1.9586f, -2.0586f, -0.5f, 1.0f, 4.0f, 1.0f),
                PartPose.offset(-1.8f, -11.3f, 0.0f),
            )

            val innerWheel1 = wheel.addOrReplaceChild(
                "inner_wheel1",
                CubeListBuilder.create()
                    .texOffs(0, 3)
                    .addBox(-3.0f, -0.5f, 0.0f, 6.0f, 1.0f, 0.0f),
                PartPose.rotation(0.0f, 0.0f, -0.7854f),
            )

            val innerWheel2 = wheel.addOrReplaceChild(
                "inner_wheel2",
                CubeListBuilder.create()
                    .texOffs(0, 3)
                    .addBox(-3.0f, -0.5f, 0.0f, 6.0f, 1.0f, 0.0f),
                PartPose.offsetAndRotation(0.2f, -0.1f, 0.1f, 0.0f, 0.0f, 0.7854f),
            )

            val wool = body.addOrReplaceChild(
                "wool",
                CubeListBuilder.create()
                    .texOffs(8, 11)
                    .addBox(-1.0f, -1.5f, -1.0f, 2.0f, 3.0f, 2.0f),
                PartPose.offset(4.5f, -12.45f, 0.0f),
            )

            return LayerDefinition.create(meshDefinition, 0, 16)
        }
    }
}

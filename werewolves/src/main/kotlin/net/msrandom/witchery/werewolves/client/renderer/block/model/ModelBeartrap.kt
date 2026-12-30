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

class ModelBeartrap(root: ModelPart) : Model(RenderType::entityTranslucent) {
    private val body = root.getChild("body")
    val southSide: ModelPart = body.getChild("south_side")
    val northSide: ModelPart = body.getChild("north_side")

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
        val LAYER_ID = ModelLayerLocation(WitcheryWerewolves.identifier("beartrap"), "main")

        @JvmStatic
        fun createLayer(): LayerDefinition {
            val meshDefinition = MeshDefinition()
            val root = meshDefinition.root

            val body = root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                    .texOffs(11, 4)
                    .addBox(3.0f, -2.0f, -1.0f, 2.0f, 2.0f, 2.0f)
                    .texOffs(11, 4)
                    .addBox(-5.0f, -2.0f, -1.0f, 2.0f, 2.0f, 2.0f)
                    .texOffs(1, 19)
                    .addBox(-2.0f, -2.0f, -2.0f, 4.0f, 1.0f, 4.0f)
                    .texOffs(4, 5)
                    .addBox(-3.0f, -1.0f, -0.5f, 6.0f, 1.0f, 1.0f),
                PartPose.offset(0.0f, 24.0f, 0.0f),
            )

            val northSide = body.addOrReplaceChild(
                "north_side",
                CubeListBuilder.create()
                    .texOffs(4, 13)
                    .addBox(-4.5f, -1.0f, -7.0f, 9.0f, 1.0f, 0.0f)
                    .texOffs(1, 6)
                    .addBox(-4.5f, 0.0f, -7.0f, 9.0f, 1.0f, 1.0f),
                PartPose.offset(0.0f, -1.0f, 0.0f),
            )

            val northCube1 = northSide.addOrReplaceChild(
                "north_cube1",
                CubeListBuilder.create()
                    .texOffs(1, 6)
                    .addBox(-0.5f, -0.5f, -0.5f, 5.0f, 1.0f, 1.0f),
                PartPose.offsetAndRotation(-4.0f, 0.5f, -5.5f, 0.0f, -1.5708f, 0.0f),
            )

            val northCube2 = northSide.addOrReplaceChild(
                "north_cube2",
                CubeListBuilder.create()
                    .texOffs(1, 6)
                    .addBox(-0.5f, -0.5f, -0.5f, 5.0f, 1.0f, 1.0f),
                PartPose.offsetAndRotation(4.0f, 0.5f, -5.5f, 0.0f, -1.5708f, 0.0f),
            )

            val southSide = body.addOrReplaceChild(
                "south_side",
                CubeListBuilder.create()
                    .texOffs(4, 13)
                    .addBox(-4.5f, -1.0f, 7.0f, 9.0f, 1.0f, 0.0f)
                    .texOffs(1, 6)
                    .addBox(-4.5f, 0.0f, 6.0f, 9.0f, 1.0f, 1.0f),
                PartPose.offset(0.0f, -1.0f, 0.0f),
            )

            val southCube1 = southSide.addOrReplaceChild(
                "south_cube1",
                CubeListBuilder.create()
                    .texOffs(3, 6)
                    .addBox(0.5f, -0.5f, -0.5f, 5.0f, 1.0f, 1.0f),
                PartPose.offsetAndRotation(-4.0f, 0.5f, 0.5f, 0.0f, -1.5708f, 0.0f),
            )

            val southCube2 = southSide.addOrReplaceChild(
                "south_cube2",
                CubeListBuilder.create()
                    .texOffs(4, 6)
                    .addBox(1.5f, -0.5f, -0.5f, 5.0f, 1.0f, 1.0f),
                PartPose.offsetAndRotation(4.0f, 0.5f, -0.5f, 0.0f, -1.5708f, 0.0f),
            )

            return LayerDefinition.create(meshDefinition, 32, 32)
        }
    }
}

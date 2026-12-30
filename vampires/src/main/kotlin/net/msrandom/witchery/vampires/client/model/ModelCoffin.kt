package net.msrandom.witchery.vampires.client.model

import net.msrandom.witchery.vampires.WitcheryVampires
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

// Made by RebelT & Shinigami
abstract class ModelCoffin(root: ModelPart) : Model(RenderType::entityCutoutNoCull) {
    var base: ModelPart = root.getChild("base")
    var lid: ModelPart = base.getChild("lid")

    override fun renderToBuffer(
        poseStack: PoseStack,
        buffer: VertexConsumer,
        packedLight: Int,
        packedOverlay: Int,
        color: Int
    ) {
        base.render(poseStack, buffer, packedLight, packedOverlay, color)
    }

    class Head(root: ModelPart) : ModelCoffin(root) {
        companion object {
            @JvmField
            val LAYER_LOCATION = ModelLayerLocation(WitcheryVampires.Companion.identifier("coffin"), "head")

            @JvmStatic
            fun createLayer(): LayerDefinition {
                val meshDefinition = MeshDefinition()
                val root = meshDefinition.root

                val base = root.addOrReplaceChild(
                    "base",
                    CubeListBuilder.create()
                        .texOffs(2, 22)
                        .addBox(-8.0f, 0.0f, 0.0f, 16.0f, 3.0f, 16.0f),
                    PartPose.offset(0.0f, 21.0f, -8.0f),
                )

                val wallRight = base.addOrReplaceChild(
                    "wall_right",
                    CubeListBuilder.create()
                        .texOffs(1, 44)
                        .addBox(-7.0f, -10.0f, 0.0f, 1.0f, 10.0f, 14.0f),
                    PartPose.ZERO,
                )

                val lid = base.addOrReplaceChild(
                    "lid",
                    CubeListBuilder.create()
                        .texOffs(4, 1)
                        .addBox(-1.0f, -1.0f, 0.0f, 16.0f, 2.0f, 16.0f),
                    PartPose.offset(-7.0f, -11.0f, 0.0f),
                )

                val wallLeft = base.addOrReplaceChild(
                    "wall_left",
                    CubeListBuilder.create()
                        .texOffs(62, 44)
                        .addBox(6.0f, -10.0f, 0.0f, 1.0f, 10.0f, 14.0f),
                    PartPose.ZERO,
                )

                val wallFront = base.addOrReplaceChild(
                    "wall_front",
                    CubeListBuilder.create()
                        .texOffs(36, 45)
                        .addBox(-7.0f, -10.0f, 14.0f, 14.0f, 10.0f, 1.0f),
                    PartPose.ZERO,
                )

                return LayerDefinition.create(meshDefinition, 128, 128)
            }
        }
    }

    class Foot(root: ModelPart) : ModelCoffin(root) {
        companion object {
            @JvmField
            val LAYER_LOCATION = ModelLayerLocation(WitcheryVampires.Companion.identifier("coffin"), "foot")

            @JvmStatic
            fun createLayer(): LayerDefinition {
                val meshDefinition = MeshDefinition()
                val root = meshDefinition.root

                val base = root.addOrReplaceChild(
                    "base",
                    CubeListBuilder.create()
                        .texOffs(2, 21)
                        .addBox(-8.0f, 0.0f, -16.0f, 16.0f, 3.0f, 16.0f),
                    PartPose.offset(0.0f, 21.0f, 8.0f),
                )

                val lid = base.addOrReplaceChild(
                    "lid",
                    CubeListBuilder.create()
                        .texOffs(4, 0)
                        .addBox(-1.0f, -1.0f, 0.0f, 16.0f, 2.0f, 16.0f),
                    PartPose.offset(-7.0f, -11.0f, -16.0f),
                )

                val wallFront = base.addOrReplaceChild(
                    "wall_front",
                    CubeListBuilder.create()
                        .texOffs(39, 45)
                        .addBox(-7.0f, -10.0f, -15.0f, 14.0f, 10.0f, 1.0f),
                    PartPose.ZERO,
                )

                val wallLeft = base.addOrReplaceChild(
                    "wall_left",
                    CubeListBuilder.create()
                        .texOffs(62, 44)
                        .addBox(6.0f, -10.0f, -14.0f, 1.0f, 10.0f, 14.0f),
                    PartPose.ZERO,
                )

                val wallRight = base.addOrReplaceChild(
                    "wall_right",
                    CubeListBuilder.create()
                        .texOffs(1, 44)
                        .addBox(-7.0f, -10.0f, -14.0f, 1.0f, 10.0f, 14.0f),
                    PartPose.ZERO,
                )

                return LayerDefinition.create(meshDefinition, 128, 128)
            }
        }
    }
}

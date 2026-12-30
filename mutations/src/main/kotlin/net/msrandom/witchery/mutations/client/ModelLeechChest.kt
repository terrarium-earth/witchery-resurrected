package net.msrandom.witchery.mutations.client

import net.msrandom.witchery.mutations.WitcheryMutations
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.model.Model
import net.minecraft.client.model.geom.ModelLayerLocation
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeDeformation
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.client.renderer.RenderType

class ModelLeechChest(root: ModelPart) : Model(RenderType::entityCutoutNoCull) {
    val lid: ModelPart = root.getChild("lid")
    private val main = root.getChild("main")

    override fun renderToBuffer(
        poseStack: PoseStack,
        buffer: VertexConsumer,
        packedLight: Int,
        packedOverlay: Int,
        color: Int
    ) {
        lid.render(poseStack, buffer, packedLight, packedOverlay, color)
        main.render(poseStack, buffer, packedLight, packedOverlay, color)
    }

    companion object {
        @JvmField
        val MODEL_LAYER = ModelLayerLocation(WitcheryMutations.identifier("leech_chest"), "main")

        @JvmStatic
        fun createLayer(): LayerDefinition {
            val mesh = MeshDefinition()
            val root = mesh.root

            root.addOrReplaceChild(
                "lid",
                CubeListBuilder.create().addBox(-5.5f, 0.0f, -12.0f, 11f, 4f, 12f, CubeDeformation(0.5f)),
                PartPose.offset(0.0f, 9.0f, 7.0f),
            )

            root.addOrReplaceChild(
                "main",
                CubeListBuilder.create()
                    .texOffs(0, 16).addBox(-5.5f, -15.0f, -4.0f, 11f, 7f, 11f)
                    .texOffs(0, 34).addBox(-6.5f, -8.0f, -6.0f, 13f, 8f, 13f),
                PartPose.offset(0.0f, 24.0f, 0.0f),
            )

            return LayerDefinition.create(mesh, 64, 64)
        }
    }
}

package net.msrandom.witchery.dreams.client.renderer.entity

import net.msrandom.witchery.dreams.WitcheryDreams
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.model.HierarchicalModel
import net.minecraft.client.model.geom.ModelLayerLocation
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.client.renderer.RenderType
import net.minecraft.util.FastColor
import net.msrandom.witchery.dreams.entity.EntityNightmare
import net.msrandom.witchery.util.asRadians

class ModelNightmare(root: ModelPart) : HierarchicalModel<EntityNightmare>(RenderType::entityTranslucentCull) {
    private val body = root.getChild("body")
    private val head = body.getChild("head")
    private val arm1 = body.getChild("arm")
    private val arm2 = body.getChild("arm2")

    var isDefended = false

    override fun root(): ModelPart = body

    override fun renderToBuffer(
        poseStack: PoseStack,
        buffer: VertexConsumer,
        packedLight: Int,
        packedOverlay: Int,
        color: Int
    ) {
        val alphaModifier = if (isDefended) {
            0.6f
        } else {
            0.9f
        }

        val newColor = FastColor.ARGB32.color((FastColor.ARGB32.alpha(color) * alphaModifier).toInt(), color)
        super.renderToBuffer(poseStack, buffer, packedLight, packedOverlay, newColor)
    }

    override fun setupAnim(
        entity: EntityNightmare,
        limbSwing: Float,
        limbSwingAmount: Float,
        ageInTicks: Float,
        netHeadYaw: Float,
        headPitch: Float
    ) {
        this.head.yRot = netHeadYaw.asRadians()
        this.head.xRot = headPitch.asRadians()

        if (entity.isTargeting) {
            this.arm1.xRot = limbSwingAmount * (-LEAN_ANGLE).asRadians()
            this.arm2.xRot = this.arm1.xRot
        }
    }

    companion object {
        @JvmField
        val MODEL_LAYER = ModelLayerLocation(WitcheryDreams.Companion.identifier("nightmare"), "main")

        const val LEAN_ANGLE = 25f

        @JvmStatic
        fun createLayer(): LayerDefinition {
            val meshDefinition = MeshDefinition()
            val root = meshDefinition.root

            val body = root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                    .texOffs(0, 20)
                    .addBox(-5.0f, -32.0f, -3.0f, 10.0f, 32.0f, 6.0f),
                PartPose.offset(0.0f, 24.0f, 0.0f),
            )

            val arm = body.addOrReplaceChild(
                "arm",
                CubeListBuilder.create()
                    .texOffs(32, 20)
                    .addBox(-3.0f, -2.0f, -2.0f, 3.0f, 18.0f, 4.0f),
                PartPose.offset(-5.0f, -27.0f, 0.0f),
            )

            val arm2 = body.addOrReplaceChild(
                "arm2",
                CubeListBuilder.create()
                    .texOffs(32, 20)
                    .addBox(0.0f, -2.0f, -2.0f, 3.0f, 18.0f, 4.0f),
                PartPose.offset(5.0f, -27.0f, 0.0f),
            )

            val head = body.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-9.0f, -10.0f, -5.0f, 18.0f, 10.0f, 10.0f)
                    .texOffs(46, 1)
                    .addBox(-4.0f, -8.0f, -7.0f, 8.0f, 7.0f, 2.0f),
                PartPose.offset(0.0f, -32.0f, 0.0f),
            )

            return LayerDefinition.create(meshDefinition, 128, 64)
        }
    }
}

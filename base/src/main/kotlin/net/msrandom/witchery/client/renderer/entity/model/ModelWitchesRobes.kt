package net.msrandom.witchery.client.renderer.entity.model

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeDeformation
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.client.renderer.RenderType
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.LivingEntity
import java.util.function.Function

open class ModelWitchesRobes<T : LivingEntity> : HumanoidModel<T> {
    private var invisible = false

    constructor(root: ModelPart) : super(root)
    constructor(root: ModelPart, renderType: Function<ResourceLocation, RenderType>) : super(root, renderType)

    override fun prepareMobModel(entity: T, limbSwing: Float, limbSwingAmount: Float, partialTick: Float) {
        super.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick)
        invisible = entity.isInvisible
    }

    override fun renderToBuffer(
        poseStack: PoseStack,
        buffer: VertexConsumer,
        packedLight: Int,
        packedOverlay: Int,
        color: Int,
    ) {
        if (!invisible) {
            super.renderToBuffer(poseStack, buffer, packedLight, packedOverlay, color)
        }
    }

    companion object {
        fun createLayer(): LayerDefinition {
            val meshDefinition = MeshDefinition()
            val root = meshDefinition.root

            root.addOrReplaceChild(
                "hat",
                CubeListBuilder.create(),
                PartPose.ZERO,
            );

            val head = root.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-7.5f, -6.0f, -7.5f, 15.0f, 2.0f, 15.0f)
                    .texOffs(51, 0)
                    .addBox(-4.5f, -11.0f, -4.5f, 9.0f, 6.0f, 9.0f, CubeDeformation(0.05f))
                    .texOffs(87, 0)
                    .addBox(-2.5f, -14.0f, -1.0f, 5.0f, 3.0f, 9.0f, CubeDeformation(0.05f))
                    .texOffs(60, 44)
                    .addBox(-8.5f, -5.0f, -8.5f, 17.0f, 3.0f, 17.0f),
                PartPose.ZERO,
            )

            val body = root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                    .texOffs(0, 19)
                    .addBox(-4.5f, -0.5f, -2.5f, 9.0f, 13.0f, 5.0f, CubeDeformation(0.05f)),
                PartPose.ZERO,
            )

            val robeFlap = body.addOrReplaceChild(
                "robe_flap",
                CubeListBuilder.create()
                    .texOffs(0, 37)
                    .addBox(-4.5f, 0.1f, 0.05f, 9.0f, 9.0f, 5.0f, CubeDeformation(0.04f)),
                PartPose.offsetAndRotation(0.0f, 12.5f, -2.5f, 0.2182f, 0.0f, 0.0f),
            )

            val rightArm = root.addOrReplaceChild(
                "right_arm",
                CubeListBuilder.create()
                    .texOffs(28, 20)
                    .addBox(-3.5f, -2.5f, -2.5f, 5.0f, 12.0f, 5.0f, CubeDeformation(0.01f)),
                PartPose.offset(-5.0f, 2.0f, 0.0f),
            )

            val rightCuff = rightArm.addOrReplaceChild(
                "right_cuff",
                CubeListBuilder.create()
                    .texOffs(48, 28)
                    .addBox(-2.5f, -4.65f, -0.35f, 5.0f, 5.0f, 4.0f),
                PartPose.offsetAndRotation(-1.0f, 9.0f, 2.5f, 0.7418f, 0.0f, 0.0f),
            )

            val leftArm = root.addOrReplaceChild(
                "left_arm",
                CubeListBuilder.create()
                    .texOffs(28, 20)
                    .mirror()
                    .addBox(-1.5f, -2.5f, -2.5f, 5.0f, 12.0f, 5.0f, CubeDeformation(0.01f)),
                PartPose.offset(5.0f, 2.0f, 0.0f),
            )

            val leftCuff = leftArm.addOrReplaceChild(
                "left_cuff",
                CubeListBuilder.create()
                    .texOffs(48, 28)
                    .mirror()
                    .addBox(-2.5f, -4.65f, -0.35f, 5.0f, 5.0f, 4.0f),
                PartPose.offsetAndRotation(1.0f, 9.0f, 2.5f, 0.7418f, 0.0f, 0.0f),
            )

            val rightLeg = root.addOrReplaceChild(
                "right_leg",
                CubeListBuilder.create()
                    .texOffs(28, 37)
                    .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, CubeDeformation(0.4f)),
                PartPose.offset(-1.9f, 12.0f, 0.0f),
            )

            val leftLeg = root.addOrReplaceChild(
                "left_leg",
                CubeListBuilder.create()
                    .texOffs(28, 37)
                    .mirror()
                    .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, CubeDeformation(0.4f)),
                PartPose.offset(1.9f, 12.0f, 0.0f),
            )

            return LayerDefinition.create(meshDefinition, 128, 64)
        }
    }
}

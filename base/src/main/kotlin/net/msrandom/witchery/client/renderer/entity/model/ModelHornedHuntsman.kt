package net.msrandom.witchery.client.renderer.entity.model

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.blaze3d.vertex.VertexMultiConsumer
import com.mojang.math.Axis
import net.minecraft.client.Minecraft
import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.client.renderer.RenderType
import net.minecraft.util.Mth
import net.minecraft.world.entity.HumanoidArm
import net.msrandom.witchery.entity.monster.EntityHornedHuntsman
import net.msrandom.witchery.util.asRadians
import kotlin.math.abs

// Made by RebelT
class ModelHornedHuntsman(root: ModelPart) : HumanoidModel<EntityHornedHuntsman>(root) {
    private val neck = body.getChild("neck")

    override fun renderToBuffer(
        poseStack: PoseStack,
        buffer: VertexConsumer,
        packedLight: Int,
        packedOverlay: Int,
        color: Int,
    ) {
        // TODO Getting buffer directly from Minecraft could be problematic
        val glint = Minecraft.getInstance().renderBuffers().bufferSource().getBuffer(RenderType.entityGlint())
        super.renderToBuffer(poseStack, VertexMultiConsumer.create(glint, buffer), packedLight, packedOverlay, color)
    }

    override fun setupAnim(
        entity: EntityHornedHuntsman,
        animationPosition: Float,
        animationSpeed: Float,
        ageInTicks: Float,
        netHeadYaw: Float,
        headPitch: Float
    ) {
        super.setupAnim(entity, animationPosition, animationSpeed, ageInTicks, netHeadYaw, headPitch)

        head.xRot = headPitch.asRadians() + 0.4365f
        head.yRot = netHeadYaw.asRadians()
        neck.xRot = -0.26f
        neck.yRot = 0f

        leftLeg.xRot = triangleWave(animationPosition, 13.0f) * animationSpeed * -1.3f - 0.35f
        rightLeg.xRot = triangleWave(animationPosition, 13.0f) * animationSpeed * 1.3f - 0.35f

        val armPart = getArm(entity.mainArm)
        val offArm = getArm(if (entity.mainArm == HumanoidArm.LEFT) HumanoidArm.RIGHT else HumanoidArm.LEFT)

        offArm.xRot = triangleWave(animationPosition, 13.0f) * animationSpeed * -0.3f

        if (attackTime > 0) {
            rightArm.xRot = attackTime * -Mth.PI
        } else {
            armPart.xRot = -offArm.xRot
        }

        head.y -= 12f
        body.y -= 12f
        leftLeg.y -= 8f
        rightLeg.y -= 8f
        leftArm.y -= 12f
        rightArm.y -= 12f

        leftArm.x += 1f
        rightArm.x -= 1f
    }

    override fun translateToHand(side: HumanoidArm, poseStack: PoseStack) {
        val arm = getArm(side)
        arm.translateAndRotate(poseStack)

        poseStack.mulPose(Axis.YP.rotationDegrees(180f))
        poseStack.translate(arm.x * -0.0333, 0.55, 0.0)
    }

    private fun triangleWave(angle: Float, limit: Float) =
        ((abs((angle % limit - limit * 0.5f).toDouble()) - limit * 0.25f) / (limit * 0.25f)).toFloat()

    companion object {
        fun createLayer(): LayerDefinition {
            val meshDefinition = MeshDefinition()
            val root = meshDefinition.root

            val body = root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                    .texOffs(0, 22)
                    .addBox(-6.0f, 0.0f, -2.5f, 12.0f, 16.0f, 5.0f),
                PartPose.offset(0.0f, -11.0f, 0.0f),
            )

            val neck = body.addOrReplaceChild(
                "neck",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, -0.2617994f, 0.0f, 0.0f),
            )

            val head = root.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-4.0f, -7.0f, -10.0f, 8.0f, 8.0f, 14.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.87266463f, 0.0f, 0.0f),
            )

            root.addOrReplaceChild(
                "hat",
                CubeListBuilder.create(),
                PartPose.ZERO,
            )

            val rightAntler = head.addOrReplaceChild(
                "right_antler",
                CubeListBuilder.create()
                    .texOffs(45, 0)
                    .addBox(-12.0f, -18.0f, 0.0f, 11.0f, 13.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, -0.5009095f, 0.0f, 0.0f),
            )

            val leftAntler = head.addOrReplaceChild(
                "left_antler",
                CubeListBuilder.create()
                    .texOffs(45, 0)
                    .mirror()
                    .addBox(1.0f, -18.0f, 0.0f, 11.0f, 13.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, -0.5009095f, 0.0f, 0.0f),
            )

            val leftLeg = root.addOrReplaceChild(
                "left_leg",
                CubeListBuilder.create()
                    .texOffs(34, 46)
                    .addBox(-2.5f, 0.0f, -2.5f, 5.0f, 10.0f, 5.0f),
                PartPose.offsetAndRotation(3.0f, 16.0f, 0.0f, -0.34906584f, 0.0f, 0.0f),
            )

            val leftLeg2 = leftLeg.addOrReplaceChild(
                "left_leg_2",
                CubeListBuilder.create()
                    .texOffs(54, 41)
                    .addBox(-2.5f, 7.0f, 2.5f, 5.0f, 12.0f, 5.0f),
                PartPose.ZERO,
            )

            val rightLeg = root.addOrReplaceChild(
                "right_leg",
                CubeListBuilder.create()
                    .texOffs(34, 46)
                    .mirror()
                    .addBox(-2.5f, 0.0f, -2.5f, 5.0f, 10.0f, 5.0f),
                PartPose.offset(-3.0f, 16.0f, 0.0f),
            )

            val rightLeg2 = rightLeg.addOrReplaceChild(
                "right_leg_2",
                CubeListBuilder.create()
                    .texOffs(54, 41)
                    .mirror()
                    .addBox(-2.5f, 7.0f, 2.5f, 5.0f, 12.0f, 5.0f),
                PartPose.ZERO,
            )

            val moss = body.addOrReplaceChild(
                "moss",
                CubeListBuilder.create()
                    .texOffs(0, 43)
                    .addBox(-6.0f, 16.0f, -2.5f, 12.0f, 5.0f, 5.0f),
                PartPose.ZERO,
            )

            val leftArm = root.addOrReplaceChild(
                "left_arm",
                CubeListBuilder.create()
                    .texOffs(34, 22)
                    .mirror()
                    .addBox(0.0f, -2.0f, -2.5f, 5.0f, 19.0f, 5.0f),
                PartPose.offset(6.0f, 2.0f, 0.0f),
            )

            val leftClaws = leftArm.addOrReplaceChild(
                "left_claws",
                CubeListBuilder.create()
                    .texOffs(54, 22)
                    .mirror()
                    .addBox(0.0f, 17.0f, -2.5f, 5.0f, 4.0f, 5.0f),
                PartPose.ZERO,
            )

            val rightArm = root.addOrReplaceChild(
                "right_arm",
                CubeListBuilder.create()
                    .texOffs(34, 22)
                    .addBox(-5.0f, -2.0f, -2.5f, 5.0f, 19.0f, 5.0f),
                PartPose.offset(-6.0f, 2.0f, 0.0f),
            )

            val rightClaws = rightArm.addOrReplaceChild(
                "right_claws",
                CubeListBuilder.create()
                    .texOffs(54, 22)
                    .addBox(-5.0f, 17.0f, -2.5f, 5.0f, 4.0f, 5.0f),
                PartPose.ZERO,
            )

            return LayerDefinition.create(meshDefinition, 128, 64)
        }
    }
}

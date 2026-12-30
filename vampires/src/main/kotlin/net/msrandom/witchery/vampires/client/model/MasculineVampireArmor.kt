package net.msrandom.witchery.vampires.client.model

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeDeformation
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.world.entity.LivingEntity
import net.msrandom.witchery.client.ArmorModelRenderType
import net.msrandom.witchery.client.renderer.entity.model.ArmorModelSet
import net.msrandom.witchery.client.renderer.entity.model.ModelWitchesRobes
import net.msrandom.witchery.vampires.client.getArmorRenderType

// Made by RebelT
class MasculineVampireArmor(root: ModelPart) : ModelWitchesRobes<LivingEntity>(root, ::getArmorRenderType), ArmorModelRenderType {
    override fun setupAnim(
        entity: LivingEntity,
        limbSwing: Float,
        limbSwingAmount: Float,
        ageInTicks: Float,
        netHeadYaw: Float,
        headPitch: Float
    ) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch)
        hat.visible = false
        rightArm.x += 1f
        leftArm.x -= 1f
        body.y = 0f
    }

    companion object {
        @JvmField
        val SET = ArmorModelSet(
            WitcheryVampires.identifier("masculine_vampire_clothes"),
            ::MasculineVampireArmor,
            MasculineVampireArmor::setupLayer,
        )

        private fun setupLayer(slim: Boolean): LayerDefinition {
            val meshDefinition = MeshDefinition()
            val root = meshDefinition.root

            val body = root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                    .texOffs(16, 16)
                    .addBox(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            if (slim) {
                val rightArm = root.addOrReplaceChild(
                    "right_arm",
                    CubeListBuilder.create()
                        .texOffs(40, 16)
                        .addBox(-3.0f, -2.0f, -2.0f, 3.0f, 9.0f, 4.0f, CubeDeformation(0.5f)),
                    PartPose.offset(-4.0f, 2.0f, 0.0f),
                )

                val cuffRight = rightArm.addOrReplaceChild(
                    "cuff_right",
                    CubeListBuilder.create()
                        .texOffs(0, 48)
                        .addBox(-3.5f, 6.5f, -2.5f, 4.0f, 3.0f, 5.0f, CubeDeformation(0.5f)),
                    PartPose.ZERO,
                )

                val leftArm = root.addOrReplaceChild(
                    "left_arm",
                    CubeListBuilder.create()
                        .texOffs(40, 29)
                        .addBox(0.0f, -2.0f, -2.0f, 3.0f, 9.0f, 4.0f, CubeDeformation(0.5f)),
                    PartPose.offset(4.0f, 2.0f, 0.0f),
                )

                val cuffLeft = leftArm.addOrReplaceChild(
                    "cuff_left",
                    CubeListBuilder.create()
                        .texOffs(0, 48)
                        .addBox(-0.5f, 6.5f, -2.5f, 4.0f, 3.0f, 5.0f, CubeDeformation(0.5f)),
                    PartPose.ZERO,
                )
            } else {
                val rightArm = root.addOrReplaceChild(
                    "right_arm",
                    CubeListBuilder.create()
                        .texOffs(40, 16)
                        .addBox(-4.0f, -2.0f, -2.0f, 4.0f, 9.0f, 4.0f, CubeDeformation(0.5f)),
                    PartPose.offset(-4.0f, 2.0f, 0.0f),
                )

                val cuffRight = rightArm.addOrReplaceChild(
                    "cuff_right",
                    CubeListBuilder.create()
                        .texOffs(0, 48)
                        .addBox(-4.5f, 6.5f, -2.5f, 5.0f, 3.0f, 5.0f, CubeDeformation(0.5f)),
                    PartPose.ZERO,
                )

                val leftArm = root.addOrReplaceChild(
                    "left_arm",
                    CubeListBuilder.create()
                        .texOffs(40, 29)
                        .addBox(0.0f, -2.0f, -2.0f, 4.0f, 9.0f, 4.0f, CubeDeformation(0.5f)),
                    PartPose.offset(4.0f, 2.0f, 0.0f),
                )

                val cuffLeft = leftArm.addOrReplaceChild(
                    "cuff_left",
                    CubeListBuilder.create()
                        .texOffs(0, 48)
                        .addBox(-0.5f, 6.5f, -2.5f, 5.0f, 3.0f, 5.0f, CubeDeformation(0.5f)),
                    PartPose.ZERO,
                )
            }

            val rightLeg = root.addOrReplaceChild(
                "right_leg",
                CubeListBuilder.create()
                    .texOffs(0, 16)
                    .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, CubeDeformation(0.5f)),
                PartPose.offset(-2.0f, 12.0f, 0.0f),
            )

            val collar = body.addOrReplaceChild(
                "collar",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-5.0f, -4.0f, -4.5f, 10.0f, 4.0f, 9.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val head = root.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                    .texOffs(56, 13)
                    .addBox(-4.5f, -8.0f, -4.5f, 9.0f, 1.0f, 9.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            root.addOrReplaceChild(
                "hat",
                CubeListBuilder.create(),
                PartPose.ZERO,
            )

            val topHat = head.addOrReplaceChild(
                "top_hat",
                CubeListBuilder.create()
                    .texOffs(38, 0)
                    .addBox(-4.0f, -13.0f, -4.0f, 8.0f, 5.0f, 8.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val cloak = body.addOrReplaceChild(
                "cloak",
                CubeListBuilder.create()
                    .texOffs(20, 42)
                    .addBox(-7.0f, 0.0f, 0.0f, 14.0f, 21.0f, 1.0f, CubeDeformation(0.5f)),
                PartPose.offset(0.0f, 0.0f, 2.0f),
            )
            val carf = body.addOrReplaceChild(
                "carf",
                CubeListBuilder.create()
                    .texOffs(29, 0)
                    .addBox(-1.5f, 2.0f, -1.5f, 3.0f, 4.0f, 2.0f),
                PartPose.rotation(-0.2617994f, 0.0f, 0.0f),
            )

            val scarf2 = carf.addOrReplaceChild(
                "scarf2",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-1.0f, 2.5f, -0.5f, 2.0f, 3.0f, 2.0f),
                PartPose.rotation(-0.34906584f, 0.0f, 0.0f),
            )

            val leftLeg = root.addOrReplaceChild(
                "left_leg",
                CubeListBuilder.create()
                    .texOffs(0, 32)
                    .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, CubeDeformation(0.5f)),
                PartPose.offset(2.0f, 12.0f, 0.0f),
            )

            return LayerDefinition.create(meshDefinition, 128, 64)
        }
    }
}

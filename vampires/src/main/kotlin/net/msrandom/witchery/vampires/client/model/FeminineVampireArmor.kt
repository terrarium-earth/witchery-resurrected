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
class FeminineVampireArmor(root: ModelPart) : ModelWitchesRobes<LivingEntity>(root, ::getArmorRenderType), ArmorModelRenderType {
    override fun setupAnim(
        entity: LivingEntity,
        limbSwing: Float,
        limbSwingAmount: Float,
        ageInTicks: Float,
        netHeadYaw: Float,
        headPitch: Float,
    ) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch)
        rightArm.x += 1f
        leftArm.x -= 1f
        body.y = 0f
    }

    companion object {
        @JvmField
        val SET = ArmorModelSet(
            WitcheryVampires.identifier("feminine_vampire_clothes"),
            ::FeminineVampireArmor,
            ::createLayer,
        )

        private fun createLayer(slim: Boolean): LayerDefinition {
            val meshDefinition = MeshDefinition()
            val root = meshDefinition.root

            if (slim) {
                root.addOrReplaceChild(
                    "left_arm",
                    CubeListBuilder.create()
                        .texOffs(48, 32)
                        .addBox(0.0f, -2.0f, -2.0f, 3.0f, 12.0f, 4.0f, CubeDeformation(0.5f)),
                    PartPose.offsetAndRotation(4.0f, 2.0f, 0.0f, 0.0f, 0.0f, -0.045553092f),
                )

                root.addOrReplaceChild(
                    "right_arm",
                    CubeListBuilder.create()
                        .texOffs(40, 16)
                        .addBox(-3.0f, -2.0f, -2.0f, 3.0f, 12.0f, 4.0f, CubeDeformation(0.5f)),
                    PartPose.offsetAndRotation(-4.0f, 2.0f, 0.0f, 0.0f, 0.0f, 0.045553092f),
                )
            } else {
                root.addOrReplaceChild(
                    "left_arm",
                    CubeListBuilder.create()
                        .texOffs(48, 32)
                        .addBox(0.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f, CubeDeformation(0.5f)),
                    PartPose.offsetAndRotation(4.0f, 2.0f, 0.0f, 0.0f, 0.0f, -0.045553092f),
                )

                root.addOrReplaceChild(
                    "right_arm",
                    CubeListBuilder.create()
                        .texOffs(40, 16)
                        .addBox(-4.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f, CubeDeformation(0.5f)),
                    PartPose.offsetAndRotation(-4.0f, 2.0f, 0.0f, 0.0f, 0.0f, 0.045553092f),
                )
            }

            val body = root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                    .texOffs(16, 16)
                    .addBox(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f, CubeDeformation(0.5f)),
                PartPose.offset(0.0f, -2.0f, 0.0f),
            )

            val skirtBack = body.addOrReplaceChild(
                "skirt_back",
                CubeListBuilder.create()
                    .texOffs(0, 32)
                    .addBox(-5.0f, 0.0f, -2.0f, 10.0f, 11.0f, 2.0f, CubeDeformation(0.5f)),
                PartPose.offsetAndRotation(0.0f, 12.0f, 2.0f, 0.12217305f, 0.0f, 0.0f),
            )

            val skirtBMiddleLeft1 = skirtBack.addOrReplaceChild(
                "skirt_b_middle_left_1",
                CubeListBuilder.create()
                    .texOffs(14, 45)
                    .mirror()
                    .addBox(3.92f, 0.0f, -2.0f, 1.0f, 11.0f, 2.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val skirtBMiddleLeft2 = skirtBack.addOrReplaceChild(
                "skirt_b_middle_left2",
                CubeListBuilder.create()
                    .texOffs(14, 45)
                    .mirror()
                    .addBox(3.91f, 0.0f, -2.0f, 1.0f, 11.0f, 2.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val skirtBMiddle1 = skirtBack.addOrReplaceChild(
                "skirt_b_middle_1",
                CubeListBuilder.create()
                    .texOffs(14, 45)
                    .addBox(-4.92f, 0.0f, -2.0f, 1.0f, 11.0f, 2.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val skirtBMiddle2 = skirtBack.addOrReplaceChild(
                "skirt_b_middle_2",
                CubeListBuilder.create()
                    .texOffs(14, 45)
                    .addBox(-4.91f, 0.0f, -2.0f, 1.0f, 11.0f, 2.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val skirtBMiddle3 = skirtBack.addOrReplaceChild(
                "skirt_b_middle_3",
                CubeListBuilder.create()
                    .texOffs(14, 45)
                    .addBox(-4.9f, 0.0f, -2.0f, 1.0f, 11.0f, 2.0f, CubeDeformation(0.5f)),
                PartPose.rotation(-0.12217305f, 0.0f, 0.0f),
            )

            val skirtBMiddleLeft3 = skirtBack.addOrReplaceChild(
                "skirt_b_middle_left_3",
                CubeListBuilder.create()
                    .texOffs(14, 45)
                    .mirror()
                    .addBox(3.9f, 0.0f, -2.0f, 1.0f, 11.0f, 2.0f, CubeDeformation(0.5f)),
                PartPose.rotation(-0.12217305f, 0.0f, 0.0f),
            )

            val skirtFront = body.addOrReplaceChild(
                "skirt_front",
                CubeListBuilder.create()
                    .texOffs(24, 32)
                    .addBox(-5.0f, 0.0f, 0.0f, 10.0f, 11.0f, 2.0f, CubeDeformation(0.5f)),
                PartPose.offsetAndRotation(0.0f, 12.0f, -2.0f, -0.12217305f, 0.0f, 0.0f),
            )

            val skirtFMiddleLeft1 = skirtFront.addOrReplaceChild(
                "skirt_f_middle_left_1",
                CubeListBuilder.create()
                    .texOffs(14, 45)
                    .mirror()
                    .addBox(3.92f, 0.0f, 0.0f, 1.0f, 11.0f, 2.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val skirtFMiddleLeft2 = skirtFront.addOrReplaceChild(
                "skirt_f_middle_left_2",
                CubeListBuilder.create()
                    .texOffs(14, 45)
                    .mirror()
                    .addBox(3.91f, 0.0f, 0.0f, 1.0f, 11.0f, 2.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val skirtFMiddle3 = skirtFront.addOrReplaceChild(
                "skirt_f_middle_3",
                CubeListBuilder.create()
                    .texOffs(14, 45)
                    .addBox(-4.9f, 0.0f, 0.0f, 1.0f, 11.0f, 2.0f, CubeDeformation(0.5f)),
                PartPose.rotation(0.12217305f, 0.0f, 0.0f),
            )

            val skirtFMiddle2 = skirtFront.addOrReplaceChild(
                "skirt_f_middle_2",
                CubeListBuilder.create()
                    .texOffs(14, 45)
                    .addBox(-4.91f, 0.0f, 0.0f, 1.0f, 11.0f, 2.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val skirtFMiddle1 = skirtFront.addOrReplaceChild(
                "skirt_f_middle_1",
                CubeListBuilder.create()
                    .texOffs(14, 45)
                    .addBox(-4.92f, 0.0f, 0.0f, 1.0f, 11.0f, 2.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val skirtFMiddleLeft3 = skirtFront.addOrReplaceChild(
                "skirt_f_middle_left3",
                CubeListBuilder.create()
                    .texOffs(14, 45)
                    .mirror()
                    .addBox(3.9f, 0.0f, 0.0f, 1.0f, 11.0f, 2.0f, CubeDeformation(0.5f)),
                PartPose.rotation(0.12217305f, 0.0f, 0.0f),
            )

            val chest = body.addOrReplaceChild(
                "chest",
                CubeListBuilder.create()
                    .texOffs(20, 45)
                    .addBox(-3.5f, -0.8f, -6.5f, 7.0f, 4.0f, 4.0f, CubeDeformation(0.5f)),
                PartPose.rotation(1.0471976f, 0.0f, 0.0f),
            )

            val leftLeg = root.addOrReplaceChild(
                "left_leg",
                CubeListBuilder.create()
                    .texOffs(0, 20)
                    .addBox(-2.0f, 10.0f, -2.0f, 4.0f, 2.0f, 4.0f, CubeDeformation(0.5f)),
                PartPose.offset(2.0f, 12.0f, 0.0f),
            )

            val heels1 = leftLeg.addOrReplaceChild(
                "heels_1",
                CubeListBuilder.create()
                    .texOffs(13, 16)
                    .addBox(-1.0f, 12.0f, 1.0f, 2.0f, 2.0f, 1.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val toes1 = leftLeg.addOrReplaceChild(
                "toes_1",
                CubeListBuilder.create()
                    .texOffs(0, 26)
                    .addBox(-2.0f, 12.0f, -3.0f, 4.0f, 2.0f, 3.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val rightLeg = root.addOrReplaceChild(
                "right_leg",
                CubeListBuilder.create()
                    .texOffs(0, 20)
                    .addBox(-2.0f, 10.0f, -2.0f, 4.0f, 2.0f, 4.0f, CubeDeformation(0.5f)),
                PartPose.offset(-2.0f, 12.0f, 0.0f),
            )

            val heels = rightLeg.addOrReplaceChild(
                "heels",
                CubeListBuilder.create()
                    .texOffs(13, 16)
                    .addBox(-1.0f, 12.0f, 1.0f, 2.0f, 2.0f, 1.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val toes = rightLeg.addOrReplaceChild(
                "toes",
                CubeListBuilder.create()
                    .texOffs(0, 26)
                    .addBox(-2.0f, 12.0f, -3.0f, 4.0f, 2.0f, 3.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val head = root.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                    .texOffs(32, 6)
                    .addBox(-2.0f, -9.0f, -3.0f, 6.0f, 1.0f, 6.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            root.addOrReplaceChild(
                "hat",
                CubeListBuilder.create(),
                PartPose.ZERO,
            )

            val veil = head.addOrReplaceChild(
                "veil",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-2.5f, -8.0f, -4.5f, 7.0f, 8.0f, 6.0f),
                PartPose.ZERO,
            )

            val feather = head.addOrReplaceChild(
                "feather",
                CubeListBuilder.create()
                    .texOffs(20, 0)
                    .addBox(3.0f, -12.0f, 0.0f, 3.0f, 3.0f, 1.0f),
                PartPose.rotation(0.0f, -0.13665928f, 0.0f),
            )

            val topHat = head.addOrReplaceChild(
                "top_hat",
                CubeListBuilder.create()
                    .texOffs(38, 0)
                    .addBox(-1.0f, -11.0f, -2.0f, 4.0f, 2.0f, 4.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            return LayerDefinition.create(meshDefinition, 128, 64)
        }
    }
}

package net.msrandom.witchery.vampires.client.model

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.model.geom.ModelLayerLocation
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.util.Mth
import net.msrandom.witchery.vampires.entity.EntityLilith

// Made by RebelT
abstract class ModelLilith(root: ModelPart) : HumanoidModel<EntityLilith>(root) {
    override fun setupAnim(
        entity: EntityLilith,
        limbSwing: Float,
        limbSwingAmount: Float,
        ageInTicks: Float,
        netHeadYaw: Float,
        headPitch: Float
    ) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch)
        this.rightArm.xRot = Mth.cos(limbSwing * 0.6662f + Math.PI.toFloat()) * 2.0f * limbSwingAmount * 0.5f
        this.leftArm.xRot = Mth.cos(limbSwing * 0.6662f) * 2.0f * limbSwingAmount * 0.5f
        this.rightArm.zRot = Mth.cos(ageInTicks * 0.09f) * 0.05f + 0.05f
        this.leftArm.zRot = Mth.cos(ageInTicks * 0.09f) * -0.05f - 0.05f
        this.rightArm.xRot += Mth.sin(ageInTicks * 0.067f) * 0.05f
        this.leftArm.xRot -= Mth.sin(ageInTicks * 0.067f) * 0.05f
    }

    class Naga(root: ModelPart) : ModelLilith(root) {
        override fun setupAnim(
            entity: EntityLilith,
            limbSwing: Float,
            limbSwingAmount: Float,
            ageInTicks: Float,
            netHeadYaw: Float,
            headPitch: Float
        ) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch)

            this.rightLeg.xRot = Mth.cos(limbSwing * 0.6662f) * 1.4f * limbSwingAmount - 0.3490658503988659f
            this.leftLeg.xRot =
                Mth.cos(limbSwing * 0.6662f + Math.PI.toFloat()) * 1.4f * limbSwingAmount - 0.3490658503988659f

            body.y -= 100
            head.y -= 100
            leftArm.y -= 90
            rightArm.y -= 90
            leftArm.x += 12
            rightArm.x -= 12
            leftLeg.y -= 50
            rightLeg.y -= 50
        }

        companion object {
            @JvmField
            val LAYER_LOCATION = ModelLayerLocation(WitcheryVampires.identifier("lilith"), "naga")

            @JvmStatic
            fun createLayer(): LayerDefinition {
                val meshDefinition = MeshDefinition()
                val root = meshDefinition.root

                val body = root.addOrReplaceChild(
                    "body",
                    CubeListBuilder.create()
                        .texOffs(0, 52)
                        .addBox(-18.0f, 0.0f, -10.0f, 36.0f, 30.0f, 20.0f),
                    PartPose.offset(0.0f, -90.0f, 0.0f),
                )

                val armRight = root.addOrReplaceChild(
                    "right_arm",
                    CubeListBuilder.create()
                        .texOffs(228, 80)
                        .addBox(-12.0f, -9.0f, -8.0f, 12.0f, 68.0f, 18.0f),
                    PartPose.offset(-18.0f, 11.0f, -1.0f),
                )

                val armBladeRight = armRight.addOrReplaceChild(
                    "arm_blade_right",
                    CubeListBuilder.create()
                        .texOffs(220, 122)
                        .addBox(-6.0f, -9.0f, 10.0f, 0.0f, 68.0f, 56.0f),
                    PartPose.ZERO,
                )

                val hip = body.addOrReplaceChild(
                    "hip",
                    CubeListBuilder.create()
                        .texOffs(0, 102)
                        .addBox(-15.0f, 0.0f, -10.0f, 30.0f, 30.0f, 18.0f),
                    PartPose.offset(0.0f, 30.0f, 0.0f),
                )

                val skirt = hip.addOrReplaceChild(
                    "skirt",
                    CubeListBuilder.create()
                        .texOffs(101, 102)
                        .addBox(-19.0f, 22.0f, -5.5f, 38.0f, 26.0f, 22.0f),
                    PartPose.rotation(-0.2617994f, 0.0f, 0.0f),
                )

                val legRight = root.addOrReplaceChild(
                    "right_leg",
                    CubeListBuilder.create()
                        .texOffs(0, 154)
                        .addBox(-9.0f, 0.0f, -9.0f, 18.0f, 36.0f, 18.0f),
                    PartPose.offsetAndRotation(-9.0f, 25.0f, 1.0f, -0.34906584f, 0.0f, 0.0f),
                )

                val legRight2 = legRight.addOrReplaceChild(
                    "right_leg2",
                    CubeListBuilder.create()
                        .texOffs(72, 154)
                        .addBox(-9.0f, 22.0f, 9.0f, 18.0f, 36.0f, 18.0f),
                    PartPose.ZERO,
                )

                val legLeft = root.addOrReplaceChild(
                    "left_leg",
                    CubeListBuilder.create()
                        .texOffs(0, 154)
                        .mirror()
                        .addBox(-9.0f, 0.0f, -9.0f, 18.0f, 36.0f, 18.0f),
                    PartPose.offsetAndRotation(9.0f, 25.0f, 1.0f, -0.34906584f, 0.0f, 0.0f),
                )

                val legLeft2 = legLeft.addOrReplaceChild(
                    "left_leg2",
                    CubeListBuilder.create()
                        .texOffs(72, 154)
                        .mirror()
                        .addBox(-9.0f, 22.0f, 9.0f, 18.0f, 36.0f, 18.0f),
                    PartPose.ZERO,
                )

                val armLeft = root.addOrReplaceChild(
                    "left_arm",
                    CubeListBuilder.create()
                        .texOffs(228, 80)
                        .mirror()
                        .addBox(0.0f, -9.0f, -8.0f, 12.0f, 68.0f, 18.0f),
                    PartPose.offset(18.0f, 11.0f, -1.0f),
                )

                val armBladeLeft = armLeft.addOrReplaceChild(
                    "arm_blade_left",
                    CubeListBuilder.create()
                        .texOffs(220, 122)
                        .mirror()
                        .addBox(6.0f, -9.0f, 10.0f, 0.0f, 68.0f, 56.0f),
                    PartPose.ZERO,
                )

                val head = root.addOrReplaceChild(
                    "head",
                    CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-13.0f, -26.0f, -13.0f, 26.0f, 26.0f, 26.0f),
                    PartPose.ZERO,
                )

                root.addOrReplaceChild(
                    "hat",
                    CubeListBuilder.create(),
                    PartPose.ZERO,
                )

                val mouthClaws = head.addOrReplaceChild(
                    "mouth_claws",
                    CubeListBuilder.create()
                        .texOffs(84, 0)
                        .addBox(-9.0f, -12.0f, -21.0f, 18.0f, 12.0f, 8.0f),
                    PartPose.ZERO,
                )

                val hornRight = head.addOrReplaceChild(
                    "horn_right",
                    CubeListBuilder.create()
                        .texOffs(330, 0)
                        .addBox(-23.0f, -46.0f, -4.0f, 46.0f, 40.0f, 0.0f),
                    PartPose.ZERO,
                )

                val hair = head.addOrReplaceChild(
                    "hair",
                    CubeListBuilder.create()
                        .texOffs(212, 0)
                        .addBox(-14.0f, -28.0f, -14.0f, 28.0f, 50.0f, 28.0f),
                    PartPose.ZERO,
                )

                val chest = body.addOrReplaceChild(
                    "chest",
                    CubeListBuilder.create()
                        .texOffs(114, 50)
                        .addBox(-15.0f, -7.0f, -25.0f, 30.0f, 16.0f, 18.0f),
                    PartPose.rotation(1.0471976f, 0.0f, 0.0f),
                )

                return LayerDefinition.create(meshDefinition, 512, 256)
            }
        }
    }

    class Human(root: ModelPart) : ModelLilith(root) {
        override fun setupAnim(
            entity: EntityLilith,
            limbSwing: Float,
            limbSwingAmount: Float,
            ageInTicks: Float,
            netHeadYaw: Float,
            headPitch: Float
        ) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch)
            this.rightLeg.xRot = Mth.cos(limbSwing * 0.6662f) * 1.4f * limbSwingAmount - 0.4363323129985824f
            this.leftLeg.xRot =
                Mth.cos(limbSwing * 0.6662f + Math.PI.toFloat()) * 1.4f * limbSwingAmount - 0.4363323129985824f
        }

        companion object {
            @JvmField
            val LAYER_LOCATION = ModelLayerLocation(WitcheryVampires.identifier("lilith"), "human")

            @JvmStatic
            fun createLayer(): LayerDefinition {
                val meshDefinition = MeshDefinition()
                val root = meshDefinition.root

                val body = root.addOrReplaceChild(
                    "body",
                    CubeListBuilder.create()
                        .texOffs(16, 16)
                        .addBox(-4.0f, 0.0f, -2.0f, 8.0f, 6.0f, 4.0f),
                    PartPose.ZERO,
                )

                val chest = body.addOrReplaceChild(
                    "chest",
                    CubeListBuilder.create()
                        .texOffs(0, 51)
                        .addBox(-3.5f, -1.5f, -5.5f, 7.0f, 4.0f, 4.0f),
                    PartPose.rotation(1.0471976f, 0.0f, 0.0f),
                )

                val wingLeft = body.addOrReplaceChild(
                    "wing_left",
                    CubeListBuilder.create()
                        .texOffs(54, 0)
                        .mirror()
                        .addBox(0.0f, -7.7f, 0.0f, 20.0f, 30.0f, 0.0f),
                    PartPose.offsetAndRotation(0.0f, 0.0f, 2.0f, 0.0f, -0.31869712f, 0.0f),
                )

                val hip = body.addOrReplaceChild(
                    "hip",
                    CubeListBuilder.create()
                        .texOffs(16, 26)
                        .addBox(-3.5f, 0.0f, -2.0f, 7.0f, 6.0f, 4.0f),
                    PartPose.offset(0.0f, 6.0f, 0.0f),
                )

                val legLeft = root.addOrReplaceChild(
                    "left_leg",
                    CubeListBuilder.create()
                        .texOffs(0, 16)
                        .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 8.0f, 4.0f),
                    PartPose.offsetAndRotation(2.0f, 6.0f, 0.0f, -0.43633232f, 0.0f, 0.0f),
                )

                val legLeft2 = legLeft.addOrReplaceChild(
                    "left_leg2",
                    CubeListBuilder.create()
                        .texOffs(0, 28)
                        .addBox(-2.0f, 3.9f, 2.0f, 4.0f, 8.0f, 4.0f),
                    PartPose.ZERO,
                )

                val skirt = hip.addOrReplaceChild(
                    "skirt",
                    CubeListBuilder.create()
                        .texOffs(0, 40)
                        .addBox(-4.5f, 4.2f, -1.0f, 9.0f, 6.0f, 5.0f),
                    PartPose.rotation(-0.31869712f, 0.0f, 0.0f),
                )

                val legRight = root.addOrReplaceChild(
                    "right_leg",
                    CubeListBuilder.create()
                        .texOffs(0, 16)
                        .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 8.0f, 4.0f),
                    PartPose.offsetAndRotation(-2.0f, 6.0f, 0.0f, -0.43633232f, 0.0f, 0.0f),
                )

                val legRight2 = legRight.addOrReplaceChild(
                    "right_leg2",
                    CubeListBuilder.create()
                        .texOffs(0, 28)
                        .addBox(-2.0f, 3.9f, 2.0f, 4.0f, 8.0f, 4.0f),
                    PartPose.ZERO,
                )

                val armRight = root.addOrReplaceChild(
                    "right_arm",
                    CubeListBuilder.create()
                        .texOffs(40, 16)
                        .addBox(-2.0f, -2.0f, -2.0f, 3.0f, 12.0f, 4.0f),
                    PartPose.offset(-5.0f, 2.5f, 0.0f),
                )

                val wingRight = body.addOrReplaceChild(
                    "wing_right",
                    CubeListBuilder.create()
                        .texOffs(54, 0)
                        .addBox(-20.0f, -7.7f, 0.0f, 20.0f, 30.0f, 0.0f),
                    PartPose.offsetAndRotation(0.0f, 0.0f, 2.0f, 0.0f, 0.31869712f, 0.0f),
                )

                val head = root.addOrReplaceChild(
                    "head",
                    CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f),
                    PartPose.ZERO,
                )

                root.addOrReplaceChild(
                    "hat",
                    CubeListBuilder.create(),
                    PartPose.ZERO,
                )

                val hair = head.addOrReplaceChild(
                    "hair",
                    CubeListBuilder.create()
                        .texOffs(22, 42)
                        .addBox(-4.5f, -8.5f, -4.5f, 9.0f, 13.0f, 9.0f),
                    PartPose.ZERO,
                )

                val horns = head.addOrReplaceChild(
                    "horns",
                    CubeListBuilder.create()
                        .texOffs(54, 30)
                        .addBox(-6.0f, -13.0f, 0.0f, 12.0f, 10.0f, 0.0f),
                    PartPose.ZERO,
                )

                val armLeft = root.addOrReplaceChild(
                    "left_arm",
                    CubeListBuilder.create()
                        .texOffs(40, 16)
                        .mirror()
                        .addBox(-1.0f, -2.0f, -2.0f, 3.0f, 12.0f, 4.0f),
                    PartPose.offset(5.0f, 2.5f, 0.0f),
                )

                return LayerDefinition.create(meshDefinition, 96, 64)
            }
        }
    }
}

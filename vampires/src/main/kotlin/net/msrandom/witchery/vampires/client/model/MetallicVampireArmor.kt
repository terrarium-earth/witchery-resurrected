package net.msrandom.witchery.vampires.client.model

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.client.model.geom.ModelLayerLocation
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeDeformation
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.world.entity.LivingEntity
import net.msrandom.witchery.client.ArmorModelRenderType
import net.msrandom.witchery.client.renderer.entity.model.ModelWitchesRobes
import net.msrandom.witchery.vampires.client.getArmorRenderType

// Made by RebelT
class MetallicVampireArmor(root: ModelPart) : ModelWitchesRobes<LivingEntity>(root, ::getArmorRenderType), ArmorModelRenderType {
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
        val LAYER = ModelLayerLocation(WitcheryVampires.identifier("vampire_armor"), "main")

        @JvmStatic
        fun createLayer(): LayerDefinition {
            val meshDefinition = MeshDefinition()
            val root = meshDefinition.root

            val body = root.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                    .texOffs(16, 16)
                    .addBox(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val leftLeg = root.addOrReplaceChild(
                "left_leg",
                CubeListBuilder.create()
                    .texOffs(0, 16)
                    .mirror()
                    .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 10.0f, 4.0f, CubeDeformation(0.5f)),
                PartPose.offset(2.0f, 12.0f, 0.0f),
            )

            val bootSoleLeft = leftLeg.addOrReplaceChild(
                "boot_sole_left",
                CubeListBuilder.create()
                    .texOffs(0, 54)
                    .mirror()
                    .addBox(-2.0f, 10.0f, -4.0f, 4.0f, 2.0f, 6.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val bootPlateLeft = bootSoleLeft.addOrReplaceChild(
                "boot_plate_left",
                CubeListBuilder.create()
                    .texOffs(0, 44)
                    .mirror()
                    .addBox(-1.99f, 2.0f, -2.99f, 4.0f, 8.0f, 1.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val bootSleeveLeft = bootSoleLeft.addOrReplaceChild(
                "boot_sleeve_left",
                CubeListBuilder.create()
                    .texOffs(0, 32)
                    .mirror()
                    .addBox(-1.99f, 3.0f, -1.99f, 4.0f, 7.0f, 4.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val chestPlateFront = body.addOrReplaceChild(
                "chest_plate_front",
                CubeListBuilder.create()
                    .texOffs(20, 44)
                    .addBox(-4.0f, 0.0f, -3.0f, 8.0f, 5.0f, 1.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val rightLeg = root.addOrReplaceChild(
                "right_leg",
                CubeListBuilder.create()
                    .texOffs(0, 16)
                    .addBox(-2.0f, 0.0f, -2.0f, 4.0f, 10.0f, 4.0f, CubeDeformation(0.5f)),
                PartPose.offset(-2.0f, 12.0f, 0.0f),
            )

            val bootSoleRight = rightLeg.addOrReplaceChild(
                "boot_sole_right",
                CubeListBuilder.create()
                    .texOffs(0, 54)
                    .addBox(-2.0f, 10.0f, -4.0f, 4.0f, 2.0f, 6.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val bootSleeveRight = bootSoleRight.addOrReplaceChild(
                "boot_sleeve_right",
                CubeListBuilder.create()
                    .texOffs(0, 32)
                    .mirror()
                    .addBox(-2.01f, 3.0f, -1.99f, 4.0f, 7.0f, 4.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val bootPlateRight = bootSoleRight.addOrReplaceChild(
                "boot_plate_right",
                CubeListBuilder.create()
                    .texOffs(0, 44)
                    .addBox(-2.01f, 2.0f, -2.99f, 4.0f, 8.0f, 1.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val chestPlateBack2 = body.addOrReplaceChild(
                "chest_plate_back2",
                CubeListBuilder.create()
                    .texOffs(20, 50)
                    .addBox(-3.0f, 5.0f, 1.5f, 6.0f, 1.0f, 1.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val cloak = body.addOrReplaceChild(
                "cloak",
                CubeListBuilder.create()
                    .texOffs(64, 0)
                    .addBox(-7.0f, 0.0f, 0.0f, 14.0f, 21.0f, 1.0f, CubeDeformation(0.5f)),
                PartPose.offset(0.0f, 0.0f, 2.0f),
            )

            val chestPlateFront2 = body.addOrReplaceChild(
                "chest_plate_front2",
                CubeListBuilder.create()
                    .texOffs(20, 50)
                    .addBox(-3.0f, 5.0f, -3.0f, 6.0f, 1.0f, 1.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val leftArm = root.addOrReplaceChild(
                "left_arm",
                CubeListBuilder.create()
                    .texOffs(40, 16)
                    .mirror()
                    .addBox(0.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f, CubeDeformation(0.5f)),
                PartPose.offset(4.0f, 2.0f, 0.0f),
            )

            val gauntletLeft = leftArm.addOrReplaceChild(
                "gauntlet_left",
                CubeListBuilder.create()
                    .texOffs(46, 43)
                    .mirror()
                    .addBox(1.5f, 4.0f, -2.5f, 3.0f, 5.0f, 5.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val gauntletSpikesLeft = gauntletLeft.addOrReplaceChild(
                "gauntlet_spikes_left",
                CubeListBuilder.create()
                    .texOffs(34, 39)
                    .mirror()
                    .addBox(4.5f, 5.0f, 0.0f, 2.0f, 3.0f, 1.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val rightArm = root.addOrReplaceChild(
                "right_arm",
                CubeListBuilder.create()
                    .texOffs(40, 16)
                    .addBox(-4.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f, CubeDeformation(0.5f)),
                PartPose.offset(-4.0f, 2.0f, 0.0f),
            )

            val gauntletRight = rightArm.addOrReplaceChild(
                "gauntlet_right",
                CubeListBuilder.create()
                    .texOffs(46, 43)
                    .addBox(-4.5f, 4.0f, -2.5f, 3.0f, 5.0f, 5.0f),
                PartPose.ZERO,
            )

            val gauntletSpikesRight = gauntletRight.addOrReplaceChild(
                "gauntlet_spikes_right",
                CubeListBuilder.create()
                    .texOffs(34, 39)
                    .addBox(-6.5f, 5.0f, 0.0f, 2.0f, 3.0f, 1.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val pauldronRight = rightArm.addOrReplaceChild(
                "pauldron_right",
                CubeListBuilder.create()
                    .texOffs(44, 32)
                    .addBox(-5.01f, -3.0f, -2.5f, 5.0f, 6.0f, 5.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val pauldronSpikes = pauldronRight.addOrReplaceChild(
                "pauldron_spikes",
                CubeListBuilder.create()
                    .texOffs(20, 36)
                    .addBox(-5.01f, -6.0f, 0.0f, 3.0f, 3.0f, 1.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val head = root.addOrReplaceChild(
                "head",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            root.addOrReplaceChild(
                "hat",
                CubeListBuilder.create(),
                PartPose.ZERO,
            )

            val collar = head.addOrReplaceChild(
                "collar",
                CubeListBuilder.create()
                    .texOffs(64, 22)
                    .addBox(-5.0f, -4.0f, -4.5f, 10.0f, 4.0f, 9.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val helmetSpikes = head.addOrReplaceChild(
                "helmet_spikes",
                CubeListBuilder.create()
                    .texOffs(32, 0)
                    .addBox(-4.0f, -11.0f, -4.0f, 8.0f, 3.0f, 8.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            val chestPlateBack = body.addOrReplaceChild(
                "chest_plate_back",
                CubeListBuilder.create()
                    .texOffs(20, 44)
                    .addBox(-4.0f, 0.0f, 1.5f, 8.0f, 5.0f, 1.0f, CubeDeformation(0.5f)),
                PartPose.ZERO,
            )

            return LayerDefinition.create(meshDefinition, 128, 64)
        }
    }
}

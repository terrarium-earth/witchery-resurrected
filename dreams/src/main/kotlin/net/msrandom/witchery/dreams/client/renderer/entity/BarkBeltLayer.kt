package net.msrandom.witchery.dreams.client.renderer.entity

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.model.HumanoidArmorModel
import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.model.geom.ModelLayerLocation
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeDeformation
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.RenderLayerParent
import net.minecraft.client.renderer.entity.layers.RenderLayer
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.msrandom.witchery.dreams.WitcheryDreams
import net.msrandom.witchery.dreams.WitcheryDreams.Companion.identifier
import net.msrandom.witchery.dreams.item.BarkBelt
import net.msrandom.witchery.dreams.item.DreamItems

object BarkBeltModelDefinition {
    val LAYER_LOCATION: ModelLayerLocation = ModelLayerLocation(identifier("bark_belt"), "main")
    val TEXTURE_HAWTHORN = identifier("textures/entity/bark_belt_hawthorn.png")
    val TEXTURE_ROWAN = identifier("textures/entity/bark_belt_rowan.png")
    val TEXTURE_ALDER = identifier("textures/entity/bark_belt_alder.png")

    fun createBodyLayer(): LayerDefinition {
        val definition = MeshDefinition()
        val root = definition.root

        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0.0f, 0.0f, 0.0f))

        val head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0f, 0.0f, 0.0f))

        head.addOrReplaceChild(
            "L7", CubeListBuilder.create().texOffs(33, 65).mirror().addBox(3.0f, -7.0f, 0.0f, 6.0f, 5.0f, 0.0f, CubeDeformation(0.1f)).mirror(false)
                .texOffs(33, 65).addBox(-9.0f, -7.0f, 0.0f, 6.0f, 5.0f, 0.0f, CubeDeformation(0.1f)), PartPose.offset(0.0f, 0.0f, 0.0f)
        )

        head.addOrReplaceChild(
            "L8", CubeListBuilder.create().texOffs(26, 16).addBox(-5.0f, -1.0f, -5.0f, 10.0f, 2.0f, 7.0f, CubeDeformation(0.1f))
                .texOffs(26, 0).addBox(-5.0f, -10.0f, -5.0f, 10.0f, 9.0f, 7.0f, CubeDeformation(0.1f)), PartPose.offset(0.0f, 0.0f, 0.0f)
        )

        val body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0f, 0.0f, 0.0f))

        body.addOrReplaceChild(
            "L0", CubeListBuilder.create().texOffs(28, 56).addBox(-5.0f, -3.0f, -1.0f, 10.0f, 3.0f, 6.0f, CubeDeformation(0.12f)),
            PartPose.offset(0.0f, 12.0f, -2.0f)
        )

        val L1 = body.addOrReplaceChild(
            "L1", CubeListBuilder.create().texOffs(38, 46).addBox(-5.0f, -12.0f, 4.0f, 10.0f, 9.0f, 1.0f, CubeDeformation(0.09f)),
            PartPose.offset(0.0f, 12.0f, -2.0f)
        )

        L1.addOrReplaceChild(
            "",
            CubeListBuilder.create()
                .texOffs(32, 40).addBox(-5.0f, -13.0f, 0.0f, 10.0f, 2.0f, 4.0f, CubeDeformation(0.11f))
                .texOffs(32, 25).addBox(-5.0f, -11.0f, 0.0f, 10.0f, 11.0f, 4.0f, CubeDeformation(0.11f)),
            PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.3491f, 0.0f, 0.0f)
        )

        val L2 = body.addOrReplaceChild(
            "L2",
            CubeListBuilder.create().texOffs(38, 82).addBox(-5.0f, -6.0f, 0.0f, 10.0f, 9.0f, 1.0f, CubeDeformation(0.09f)),
            PartPose.offset(0.0f, 6.0f, 3.0f)
        )

        L2.addOrReplaceChild(
            "",
            CubeListBuilder.create().texOffs(27, 43).addBox(-3.0f, -9.0f, -3.0f, 1.0f, 9.0f, 3.0f, CubeDeformation(0.1f))
                .texOffs(27, 43).mirror().addBox(2.0f, -9.0f, -3.0f, 1.0f, 9.0f, 3.0f, CubeDeformation(0.1f)).mirror(false),
            PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, -0.6109f, 0.0f, 0.0f)
        )

        val rightarm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-4.0f, 2.0f, 0.0f))

        rightarm.addOrReplaceChild(
            "L6", CubeListBuilder.create()
                .texOffs(6, 48).addBox(-4.5f, -2.0f, -2.5f, 5.0f, 10.0f, 5.0f, CubeDeformation(0.1f))
                .texOffs(3, 36).addBox(-4.75f, -3.5f, -3.0f, 6.0f, 7.0f, 6.0f, CubeDeformation(0.1f))
                .texOffs(0, 48).addBox(-7.5f, -2.0f, 0.0f, 3.0f, 10.0f, 0.0f, CubeDeformation(0.1f)), PartPose.offset(0.0f, 0.0f, 0.0f)
        )

        val leftarm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(4.0f, 2.0f, 0.0f))

        leftarm.addOrReplaceChild(
            "L5",
            CubeListBuilder.create()
                .texOffs(11, 22).mirror().addBox(-0.5f, -2.0f, -2.5f, 5.0f, 10.0f, 5.0f, CubeDeformation(0.1f)).mirror(false)
                .texOffs(8, 10).mirror().addBox(-1.25f, -3.5f, -3.0f, 6.0f, 7.0f, 6.0f, CubeDeformation(0.1f)).mirror(false)
                .texOffs(5, 22).mirror().addBox(4.5f, -2.0f, 0.0f, 3.0f, 10.0f, 0.0f, CubeDeformation(0.1f)).mirror(false),
            PartPose.offset(0.0f, 0.0f, 0.0f)
        )

        val leftleg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(-2.0f, 12.0f, 0.0f))

        leftleg.addOrReplaceChild(
            "L4",
            CubeListBuilder.create().texOffs(18, 65).addBox(-2.5f, 0.0f, -2.5f, 5.0f, 12.0f, 5.0f, CubeDeformation(0.1f)),
            PartPose.offset(0.0f, 0.0f, 0.0f)
        )

        val rightleg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(2.0f, 12.0f, 0.0f))

        rightleg.addOrReplaceChild(
            "L3",
            CubeListBuilder.create().texOffs(40, 65).mirror().addBox(-2.5f, 0.0f, -2.5f, 5.0f, 12.0f, 5.0f, CubeDeformation(0.1f)).mirror(false),
            PartPose.offset(0.0f, 0.0f, 0.0f)
        )

        return LayerDefinition.create(definition, 96, 96)
    }
}

class BarkBeltModel<T : LivingEntity>(private val root: ModelPart) : HumanoidArmorModel<T>(root) {

    private val stages: List<ModelPart> = buildList {
        this.add(root.getChild("body").getChild("L0"))
        this.add(root.getChild("body").getChild("L1"))
        this.add(root.getChild("body").getChild("L2"))
        this.add(root.getChild("left_leg").getChild("L4"))
        this.add(root.getChild("right_leg").getChild("L3"))
        this.add(root.getChild("left_arm").getChild("L5"))
        this.add(root.getChild("right_arm").getChild("L6"))
        this.add(root.getChild("head").getChild("L7"))
        this.add(root.getChild("head").getChild("L8"))
    }

    fun getStage(stage: Int): ModelPart? = this.stages.getOrNull(stage)
}

class BarkBeltLayer<T : LivingEntity, M : HumanoidModel<T>>(
    renderer: RenderLayerParent<T, M>,
    private val model: BarkBeltModel<T>,
) : RenderLayer<T, M>(renderer) {

    override fun render(
        stack: PoseStack,
        source: MultiBufferSource,
        packedLight: Int,
        entity: T,
        limbSwing: Float,
        limbSwingAmount: Float,
        partialTick: Float,
        ageInTicks: Float,
        netHeadYaw: Float,
        headPitch: Float
    ) {
        val item = entity.getItemBySlot(EquipmentSlot.LEGS)
        val charges = item.get(WitcheryDreams.barkCharges)?.coerceAtMost(BarkBelt.getMaxChargeLevel(entity)) ?: return

        this.parentModel.copyPropertiesTo(this.model)
        for (stage in 0..8) {
            this.model.getStage(stage)?.visible = stage <= charges
        }

        this.model.renderToBuffer(
            stack,
            source.getBuffer(RenderType.armorCutoutNoCull(when (item.item) {
                DreamItems.rowanBarkBelt -> BarkBeltModelDefinition.TEXTURE_ROWAN
                DreamItems.alderBarkBelt -> BarkBeltModelDefinition.TEXTURE_ALDER
                else -> BarkBeltModelDefinition.TEXTURE_HAWTHORN
            })),
            packedLight,
            OverlayTexture.NO_OVERLAY,
            -1
        )
    }
}
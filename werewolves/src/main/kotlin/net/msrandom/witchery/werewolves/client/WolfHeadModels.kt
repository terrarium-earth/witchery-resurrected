package net.msrandom.witchery.werewolves.client

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.minecraft.client.Minecraft
import net.minecraft.client.model.geom.ModelLayerLocation
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.component.ResolvableProfile
import net.msrandom.witchery.werewolves.block.ApplyWolfHeadProperties

object WolfHeadModels {
    private val WOLF_HEAD_MODEL = WitcheryWerewolves.identifier("wolf_head")

    @JvmField
    val WOLF = ModelLayerLocation(WOLF_HEAD_MODEL, "wolf")

    @JvmField
    val HELLHOUND = ModelLayerLocation(WOLF_HEAD_MODEL, "hellhound")

    @JvmField
    val FOX = ModelLayerLocation(WOLF_HEAD_MODEL, "fox")

    @JvmStatic
    fun createWolfHeadLayer(): LayerDefinition {
        val meshDefinition = MeshDefinition()
        val root = meshDefinition.root

        root.addOrReplaceChild(
            "head",
            CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0f, -3.0f, 0f, 6.0f, 6.0f, 4.0f)
                .texOffs(16, 14).addBox(-3.0f, -5.0f, 2f, 2.0f, 2.0f, 1.0f)
                .texOffs(16, 14).addBox(1.0f, -5.0f, 2f, 2.0f, 2.0f, 1.0f)
                .texOffs(0, 10).addBox(-1.5f, -0.001f, -3f, 3.0f, 3.0f, 4.0f),
            PartPose.offset(0.0f, -3f, 0.0f),
        )

        return LayerDefinition.create(meshDefinition, 64, 32)
    }

    @JvmStatic
    fun createHellhoundHeadLayer(): LayerDefinition {
        val meshDefinition = MeshDefinition()
        val root = meshDefinition.root

        HellhoundModel.createHead("head", root, 1f, 0f, 0.5f, PartPose.offset(0f, -4.625f, 0f))

        return LayerDefinition.create(meshDefinition, 64, 64)
    }

    @JvmStatic
    fun createFoxHeadLayer(): LayerDefinition {
        val meshDefinition = MeshDefinition()
        val root = meshDefinition.root

        val head = root.addOrReplaceChild(
            "head",
            CubeListBuilder.create().texOffs(1, 5).addBox(-4.0f, -2.0f, -2.0f, 8.0f, 6.0f, 6.0f),
            PartPose.offset(0.0f, -4f, 0.0f),
        )

        head.addOrReplaceChild(
            "right_ear",
            CubeListBuilder.create().texOffs(8, 1).addBox(-4.0f, -4.0f, -1.0f, 2.0f, 2.0f, 1.0f),
            PartPose.ZERO,
        )

        head.addOrReplaceChild(
            "left_ear",
            CubeListBuilder.create().texOffs(15, 1).addBox(2.0f, -4.0f, -1.0f, 2.0f, 2.0f, 1.0f),
            PartPose.ZERO,
        )

        head.addOrReplaceChild(
            "nose",
            CubeListBuilder.create().texOffs(6, 18).addBox(-2.0f, 2.01f, -5.0f, 4.0f, 2.0f, 3.0f),
            PartPose.ZERO,
        )

        return LayerDefinition.create(meshDefinition, 48, 32)
    }

    fun getWolfHeadTexture(profile: ResolvableProfile?): ResourceLocation {
        val registryAccess = Minecraft.getInstance().level!!.registryAccess()

        return ApplyWolfHeadProperties.selectTexture(registryAccess, profile)
    }
}

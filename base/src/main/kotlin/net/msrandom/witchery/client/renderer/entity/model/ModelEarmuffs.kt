package net.msrandom.witchery.client.renderer.entity.model

import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeDeformation
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.world.entity.LivingEntity

object ModelEarmuffs {
    fun createLayer(): LayerDefinition {
        val meshDefinition = HumanoidModel.createMesh(CubeDeformation.NONE, 0f)
        val root = meshDefinition.root

        root.addOrReplaceChild(
            "head",
            CubeListBuilder.create()
                .texOffs(0, 0)
                .addBox(4.0f, -8.0f, -3.0f, 2.0f, 6.0f, 6.0f)
                .texOffs(10, 0)
                .addBox(-5.0f, -10.0f, -1.0f, 10.0f, 2.0f, 2.0f)
                .texOffs(10, 0)
                .addBox(-6.0f, -8.0f, -3.0f, 2.0f, 6.0f, 6.0f),
            PartPose.ZERO,
        )

        return LayerDefinition.create(meshDefinition, 64, 64)
    }
}

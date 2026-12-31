package net.msrandom.witchery.vampires.client.renderer.entity

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.model.PlayerModel
import net.minecraft.client.model.geom.ModelLayerLocation
import net.minecraft.client.model.geom.builders.CubeDeformation
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.renderer.entity.HumanoidMobRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.vampires.entity.Elle

class RenderElle(context: EntityRendererProvider.Context) :
    HumanoidMobRenderer<Elle, HumanoidModel<Elle>>(context, HumanoidModel(context.bakeLayer(MODEL_LAYER)), 0.5f) {
    override fun getTextureLocation(entity: Elle) = TEXTURE

    companion object {
        @JvmField
        val MODEL_LAYER = ModelLayerLocation(WitcheryVampires.identifier("elle"), "main")

        private val TEXTURE = WitcheryVampires.identifier("textures/entity/elle.png")

        @JvmStatic
        fun createLayer(): LayerDefinition =
            LayerDefinition.create(PlayerModel.createMesh(CubeDeformation.NONE, true), 64, 64)
    }
}

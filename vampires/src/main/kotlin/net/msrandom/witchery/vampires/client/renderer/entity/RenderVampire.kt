package net.msrandom.witchery.vampires.client.renderer.entity

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.HumanoidMobRenderer
import net.minecraft.resources.ResourceLocation
import net.msrandom.witchery.vampires.client.model.ModelVampire
import net.msrandom.witchery.vampires.entity.EntityVampire

class RenderVampire(context: EntityRendererProvider.Context) : HumanoidMobRenderer<EntityVampire, ModelVampire>(
    context,
    ModelVampire(context.bakeLayer(ModelVampire.LAYER)),
    0.5f,
) {
    override fun getTextureLocation(entity: EntityVampire): ResourceLocation = TEXTURE

    companion object {
        private val TEXTURE =
            ResourceLocation.fromNamespaceAndPath(WitcheryVampires.MOD_ID, "textures/entity/vampire.png")
    }
}

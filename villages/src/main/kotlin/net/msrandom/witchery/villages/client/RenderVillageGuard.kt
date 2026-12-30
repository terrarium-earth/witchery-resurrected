package net.msrandom.witchery.villages.client

import net.msrandom.witchery.villages.WitcheryVillages
import net.minecraft.client.renderer.entity.HumanoidMobRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer
import net.minecraft.resources.ResourceLocation
import net.msrandom.witchery.villages.entity.EntityVillageGuard

class RenderVillageGuard(context: EntityRendererProvider.Context) : HumanoidMobRenderer<EntityVillageGuard, ModelVillageGuard>(context, ModelVillageGuard(context.bakeLayer(ModelVillageGuard.LAYER_LOCATION)), 0.5f) {
    init {
        val innerModel = ModelVillageGuard(context.bakeLayer(ModelVillageGuard.INNER_ARMOR))
        val outerModel = ModelVillageGuard(context.bakeLayer(ModelVillageGuard.OUTER_ARMOR))

        addLayer(HumanoidArmorLayer(this, innerModel, outerModel, context.modelManager))
    }

    override fun getTextureLocation(entity: EntityVillageGuard) = TEXTURE

    companion object {
        private val TEXTURE: ResourceLocation =
            ResourceLocation.fromNamespaceAndPath(WitcheryVillages.MOD_ID, "textures/entity/village_guard/plain.png")
    }
}

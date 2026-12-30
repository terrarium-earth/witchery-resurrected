package net.msrandom.witchery.brewing.client.renderer.entity

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.client.renderer.entity.MobRenderer
import net.minecraft.client.renderer.entity.EntityRenderDispatcher
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.resources.ResourceLocation
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.brewing.client.renderer.entity.ModelLeonard
import net.msrandom.witchery.brewing.entity.EntityLeonard

class RenderLeonard(context: EntityRendererProvider.Context) : MobRenderer<EntityLeonard, ModelLeonard>(context, ModelLeonard(context.bakeLayer(ModelLeonard.MODEL_LAYER)), 0.5f) {
    override fun getTextureLocation(entity: EntityLeonard) = TEXTURE

    companion object {
        private val TEXTURE = WitcheryBrewing.identifier("textures/entity/leonard.png")
    }
}

package net.msrandom.witchery.mutations.client.renderer

import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.MobRenderer
import net.minecraft.resources.ResourceLocation
import net.msrandom.witchery.mutations.WitcheryMutations
import net.msrandom.witchery.mutations.client.ParasyticLouseModel
import net.msrandom.witchery.mutations.entity.EntityParasyticLouse

class RenderParasyticLouse(context: EntityRendererProvider.Context) : MobRenderer<EntityParasyticLouse, ParasyticLouseModel>(
    context,
    ParasyticLouseModel(context.bakeLayer(ParasyticLouseModel.LAYER_LOCATION)),
    0.3f,
) {
    override fun getFlipDegrees(entity: EntityParasyticLouse): Float {
        return 180.0f
    }

    override fun getTextureLocation(entity: EntityParasyticLouse): ResourceLocation {
        return TEXTURE
    }

    companion object {
        private val TEXTURE = WitcheryMutations.identifier("textures/entity/parasytic_louse.png")
    }
}

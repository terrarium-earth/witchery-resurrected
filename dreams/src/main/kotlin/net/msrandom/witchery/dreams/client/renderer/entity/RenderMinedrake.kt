package net.msrandom.witchery.dreams.client.renderer.entity

import net.msrandom.witchery.dreams.WitcheryDreams
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.MobRenderer
import net.minecraft.resources.ResourceLocation
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.dreams.client.MinedrakeModel
import net.msrandom.witchery.dreams.entity.EntityMinedrake

class RenderMinedrake(context: EntityRendererProvider.Context) : MobRenderer<EntityMinedrake, MinedrakeModel>(
    context,
    MinedrakeModel(context.bakeLayer(MinedrakeModel.LAYER_LOCATION)),
    0.25f,
) {
    override fun getTextureLocation(entity: EntityMinedrake) = TEXTURE

    companion object {
        private val TEXTURE: ResourceLocation =
            WitcheryDreams.identifier("textures/entity/minedrake.png")
    }
}

package net.msrandom.witchery.covens.client.renderer.entity

import net.msrandom.witchery.covens.WitcheryCovens
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.model.WitchModel
import net.minecraft.client.model.geom.ModelLayerLocation
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.MobRenderer
import net.minecraft.client.renderer.entity.layers.WitchItemLayer
import net.minecraft.resources.ResourceLocation
import net.msrandom.witchery.covens.entity.EntityCovenWitch

class RenderCovenWitch(context: EntityRendererProvider.Context) : MobRenderer<EntityCovenWitch, WitchModel<EntityCovenWitch>>(
    context,
    WitchModel(context.bakeLayer(LAYER)),
    0.5f,
) {
    private val models = hashMapOf<ResourceLocation, WitchModel<EntityCovenWitch>>()

    init {
        this.addLayer(WitchItemLayer(this, context.itemInHandRenderer))

        registerModel(LAYER, model)
        registerModel(
            CovenWitchAugurModel.LAYER_LOCATION,
            WitchModel<EntityCovenWitch>(context.bakeLayer(CovenWitchAugurModel.LAYER_LOCATION)),
        )
    }

    fun registerModel(layerLocation: ModelLayerLocation, model: WitchModel<EntityCovenWitch>) {
        registerModel(layerLocation.model, model)
    }

    fun registerModel(id: ResourceLocation, model: WitchModel<EntityCovenWitch>) {
        models[id] = model
    }

    override fun render(
        entity: EntityCovenWitch,
        entityYaw: Float,
        partialTicks: Float,
        poseStack: PoseStack,
        buffer: MultiBufferSource,
        packedLight: Int
    ) {
        val modelId = entity.getVariant().value().model.orElse(LAYER.getModel())

        model = models.get(modelId)

        poseStack.pushPose()

        // TODO Do this in the model?
        val scale = 0.9375f
        poseStack.scale(scale, scale, scale)
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight)

        poseStack.popPose()
    }

    override fun getTextureLocation(entity: EntityCovenWitch): ResourceLocation {
        return entity.getVariant().value().texture
    }

    companion object {
        val LAYER: ModelLayerLocation = ModelLayerLocation(WitcheryCovens.identifier("witch"), "main")
    }
}

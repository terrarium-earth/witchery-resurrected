package net.msrandom.witchery.client.renderer.entity.model

import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.model.geom.EntityModelSet
import net.minecraft.client.model.geom.ModelLayerLocation
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.resources.PlayerSkin
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ArmorMaterial
import net.neoforged.neoforge.client.event.EntityRenderersEvent

class ArmorModelSet<T : HumanoidModel<*>>(
    id: ResourceLocation,
    private val modelConstructor: (ModelPart) -> T,
    private val bake: (Boolean) -> LayerDefinition,
) {
    val defaultLayer = ModelLayerLocation(id, "default")
    val slimLayer = ModelLayerLocation(id, "slim")

    private lateinit var defaultModel: T
    private lateinit var slimModel: T

    fun getTexture(layer: ArmorMaterial.Layer, innerModel: Boolean, entity: Entity): ResourceLocation = if (innerModel) {
        layer.texture(true)
    } else {
        layer.texture(false).withPath {
            val beforeExtension = it.substringBeforeLast(".png")

            val suffix = if (entity is AbstractClientPlayer) {
                entity.skin.model().id()
            } else {
                "default"
            }

            "${beforeExtension}_${suffix}.png"
        }
    }

    fun registerLayers(event: EntityRenderersEvent.RegisterLayerDefinitions) {
        event.registerLayerDefinition(defaultLayer) { bake(false) }
        event.registerLayerDefinition(slimLayer) { bake(true) }
    }

    fun bakeModels(models: EntityModelSet) {
        defaultModel = modelConstructor(models.bakeLayer(defaultLayer))
        slimModel = modelConstructor(models.bakeLayer(slimLayer))
    }

    fun getModel(entity: LivingEntity) =
        if (entity is AbstractClientPlayer && entity.skin.model() == PlayerSkin.Model.SLIM) {
            slimModel
        } else {
            defaultModel
        }
}

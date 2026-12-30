package net.msrandom.witchery.villages.client

import net.msrandom.witchery.villages.WitcheryVillages
import net.minecraft.client.model.HumanoidArmorModel
import net.minecraft.client.model.geom.LayerDefinitions
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.renderer.entity.EntityRenderers
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.client.event.EntityRenderersEvent

@EventBusSubscriber(value = [Dist.CLIENT], modid = WitcheryVillages.MOD_ID)
object VillagesClient {
    @SubscribeEvent
    fun setup(event: FMLClientSetupEvent) {
        event.enqueueWork {
            EntityRenderers.register(WitcheryVillages.villageGuard, ::RenderVillageGuard)
        }
    }

    @SubscribeEvent
    fun registerModelLayers(event: EntityRenderersEvent.RegisterLayerDefinitions) {
        event.registerLayerDefinition(ModelVillageGuard.LAYER_LOCATION, ModelVillageGuard::createLayer)

        event.registerLayerDefinition(ModelVillageGuard.INNER_ARMOR) {
            LayerDefinition.create(HumanoidArmorModel.createBodyLayer(LayerDefinitions.INNER_ARMOR_DEFORMATION), 64, 32)
        }

        event.registerLayerDefinition(ModelVillageGuard.OUTER_ARMOR) {
            LayerDefinition.create(HumanoidArmorModel.createBodyLayer(LayerDefinitions.OUTER_ARMOR_DEFORMATION), 64, 32)
        }
    }
}

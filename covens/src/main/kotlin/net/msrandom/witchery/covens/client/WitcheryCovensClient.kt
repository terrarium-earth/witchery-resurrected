package net.msrandom.witchery.covens.client

import net.msrandom.witchery.covens.WitcheryCovens
import net.minecraft.client.model.WitchModel
import net.msrandom.witchery.client.setRenderer
import net.msrandom.witchery.covens.client.renderer.entity.CovenWitchAugurModel
import net.msrandom.witchery.covens.client.renderer.entity.CovenWitchHermitModel
import net.msrandom.witchery.covens.client.renderer.entity.RenderCovenWitch
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.client.event.EntityRenderersEvent

@Suppress("unused")
@EventBusSubscriber(modid = WitcheryCovens.MOD_ID, value = [Dist.CLIENT], bus = EventBusSubscriber.Bus.MOD)
object WitcheryCovensClient {
    @SubscribeEvent
    fun load(event: FMLClientSetupEvent) {
        event.enqueueWork {
            WitcheryCovens.covenWitch.setRenderer(::RenderCovenWitch)
        }
    }

    @SubscribeEvent
    fun registerModelLayers(event: EntityRenderersEvent.RegisterLayerDefinitions) {
        event.registerLayerDefinition(RenderCovenWitch.DEFAULT_LAYER, WitchModel<*>::createBodyLayer)
        event.registerLayerDefinition(CovenWitchAugurModel.LAYER_LOCATION, CovenWitchAugurModel::createBodyLayer)
        event.registerLayerDefinition(CovenWitchHermitModel.LAYER_LOCATION, CovenWitchHermitModel::createBodyLayer)
    }
}

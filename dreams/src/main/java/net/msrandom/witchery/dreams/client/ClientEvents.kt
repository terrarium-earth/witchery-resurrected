package net.msrandom.witchery.dreams.client

import net.msrandom.witchery.dreams.WitcheryDreams
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent
import net.neoforged.neoforge.client.gui.VanillaGuiLayers

@EventBusSubscriber(modid = WitcheryDreams.MOD_ID, value = [Dist.CLIENT])
object ClientEvents {
    @SubscribeEvent
    fun addGuiLayers(event: RegisterGuiLayersEvent) {
        event.registerAbove(
            VanillaGuiLayers.PLAYER_HEALTH,
            BarkBeltGuiRenderer.LAYER_ID,
            BarkBeltGuiRenderer::render,
        )
    }
}

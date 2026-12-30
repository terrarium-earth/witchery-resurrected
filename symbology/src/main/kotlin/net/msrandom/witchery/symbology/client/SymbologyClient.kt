package net.msrandom.witchery.symbology.client

import net.msrandom.witchery.symbology.WitcherySymbology
import net.minecraft.client.renderer.item.ItemProperties
import net.msrandom.witchery.client.WitcheryResurrectedClient
import net.msrandom.witchery.symbology.item.SymbologyItems
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent
import net.neoforged.neoforge.client.gui.VanillaGuiLayers

@EventBusSubscriber(value = [Dist.CLIENT], modid = WitcherySymbology.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
object SymbologyClient {
    @SubscribeEvent
    fun initialize(event: FMLClientSetupEvent) {
        WitcherySymbology.mysticBranchHandler = MysticBranchClientHandler

        event.enqueueWork {
            WitcheryResurrectedClient.registerBookItemScreen(SymbologyItems.symbologyBook, ::GuiSymbologyBook)

            ItemProperties.register(
                SymbologyItems.mysticBranch,
                WitcherySymbology.identifier("using")
            ) { stack, _, entity, _ ->
                if (entity != null && entity.isUsingItem && entity.useItem == stack) {
                    1f
                } else {
                    0f
                }
            }
        }
    }

    @SubscribeEvent
    fun registerGuiLayers(event: RegisterGuiLayersEvent) {
        event.registerAbove(VanillaGuiLayers.FOOD_LEVEL, MysticBranchClientHandler.LAYER_ID, MysticBranchClientHandler::render)
    }
}

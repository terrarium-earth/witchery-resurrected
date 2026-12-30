package net.msrandom.witchery.infusions.client

import net.msrandom.witchery.infusions.WitcheryInfusions
import net.msrandom.witchery.infusions.item.InfusionItems
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions

@EventBusSubscriber(value = [Dist.CLIENT], modid = WitcheryInfusions.MOD_ID)
object ClientEvents {
    @SubscribeEvent
    fun onItemColorsInit(event: RegisterColorHandlersEvent.Item) {
        event.register(
            { stack, tintIndex ->
                if (tintIndex == 0) {
                    IClientItemExtensions.of(stack).getDefaultDyeColor(stack)
                } else {
                    -1
                }
            },
            InfusionItems.rubySlippers,
            InfusionItems.seepingShoes,
        )
    }
}

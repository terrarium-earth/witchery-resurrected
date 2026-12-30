package net.msrandom.witchery.init.data.rites

import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.rite.sacrifice.CopyDataSacrificedItemReturn
import net.msrandom.witchery.rite.sacrifice.SacrificedItemReturnSerializer
import net.msrandom.witchery.rite.sacrifice.SelfSacrificeItemReturn

object WitcheryItemReturnSerializers : ContentRegistrar<SacrificedItemReturnSerializer<*>>(SacrificedItemReturnSerializer.REGISTRY, WitcheryResurrected.MOD_ID) {
    init {
        register("self") { SelfSacrificeItemReturn.Serializer }
        register("copy_data") { CopyDataSacrificedItemReturn.Serializer }
    }
}

package net.msrandom.witchery.werewolves.integration

/*
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.resources.ResourceLocation
import net.neoforged.fml.common.Loader
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.hunters.WitcheryHunters
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.integration.WitcheryIntegration
import net.minecraft.core.Registry
import net.minecraft.core.registries.Registries
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.werewolves.item.ItemSilveredHunterClothes

class HuntersIntegration : WitcheryIntegration(WitcheryHunters.MOD_ID) {
    init {
        if (Loader.isModLoaded(modId)) {
            Registrar.load()
        }
    }

    object Registrar {
        private val itemsInitializer = ContentRegistrar(Registries.ITEM)

        @JvmStatic
        val silveredHunterHat by create("silvered_hunter_hat", EquipmentSlot.HEAD)

        @JvmStatic
        val silveredHunterCoat by create("silvered_hunter_coat", EquipmentSlot.CHEST)

        @JvmStatic
        val silveredHunterLeggings by create("silvered_hunter_leggings", EquipmentSlot.LEGS)

        @JvmStatic
        val silveredHunterBoots by create("silvered_hunter_boots", EquipmentSlot.FEET)

        fun load() {
            itemsInitializer.initialize()
        }

        private fun create(name: String, slot: EquipmentSlot) =
            WitcheryGeneralItems.register(name, { ItemSilveredHunterClothes(slot) }, itemsInitializer)
    }
}
*/

package net.msrandom.witchery.infusions

import net.minecraft.resources.ResourceLocation
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.kotlinutils.registry.RegistryRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.common.Chant
import net.msrandom.witchery.extensions.ExtendedDataType
import net.msrandom.witchery.infusions.creature.CreaturePower
import net.msrandom.witchery.infusions.creature.InfusionsCreatureAbilitySerializers
import net.msrandom.witchery.infusions.entity.InfusionEntities
import net.msrandom.witchery.infusions.entity.InfusionsDataExtensions
import net.msrandom.witchery.infusions.infusion.Infusions
import net.msrandom.witchery.infusions.item.InfusionItems
import net.msrandom.witchery.infusions.rite.InfusionsRiteEffectSerializers
import net.msrandom.witchery.init.items.CREATIVE_MODE_TAB
import net.msrandom.witchery.integration.IntegrationManager
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent

@Mod(WitcheryInfusions.MOD_ID)
class WitcheryInfusions(private val bus: IEventBus) {
    init {
        REGISTRIES.initialize(bus)

        NeoForge.EVENT_BUS.register(CommonEvents)

        arrayOf(
            Infusions,
            InfusionsCreatureAbilitySerializers,
            InfusionsRiteEffectSerializers,
            InfusionsDataExtensions,
            InfusionItems,
            InfusionEntities,
            chantRegistrar
        ).forEach { it.initialize(bus) }

        IntegrationManager.register(null, ::InfusionsWitcheryIntegration)

        bus.addListener(RegisterDataMapTypesEvent::class.java) {
            it.register(CreaturePower.DATA_MAP)
        }

        bus.addListener(BuildCreativeModeTabContentsEvent::class.java) {
            if (it.tab == CREATIVE_MODE_TAB) {
                for (item in InfusionItems.entries) {
                    it.accept(item)
                }
            }
        }
    }

    companion object {
        const val MODULE_ID = "infusions"
        const val MOD_ID = WitcheryResurrected.MOD_ID + "_" + MODULE_ID

        private val chantRegistrar = ContentRegistrar(Chant.REGISTRY, MOD_ID)

        @JvmField
        val REGISTRIES = RegistryRegistrar()

        @JvmStatic
        val noPlaceLikeHome by chantRegistrar.register("no_place_like_home") { Chant(NoPlaceLikeHome::canChant, NoPlaceLikeHome::execute) }

        @JvmStatic
        fun identifier(name: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(MOD_ID, name)
    }
}

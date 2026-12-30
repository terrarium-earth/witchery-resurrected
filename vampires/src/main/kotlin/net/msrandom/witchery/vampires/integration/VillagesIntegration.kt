package net.msrandom.witchery.vampires.integration

import net.msrandom.witchery.villages.WitcheryVillages
import net.msrandom.witchery.integration.WitcheryIntegration
import net.msrandom.witchery.vampires.VillageGuardBloodContainer
import net.msrandom.witchery.vampires.entity.BloodContainer
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent
import thedarkcolour.kotlinforforge.neoforge.forge.MOD_BUS

class VillagesIntegration : WitcheryIntegration(WitcheryVillages.MOD_ID) {
    override fun init() {
        MOD_BUS.addListener(EventHandler::attachCapabilities)
    }

    private object EventHandler {
        fun attachCapabilities(event: RegisterCapabilitiesEvent) {
            event.registerEntity(BloodContainer.CAPABILITY, WitcheryVillages.villageGuard) { entity, _ ->
                VillageGuardBloodContainer(entity)
            }
        }
    }
}

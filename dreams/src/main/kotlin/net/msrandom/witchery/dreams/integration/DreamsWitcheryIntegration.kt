package net.msrandom.witchery.dreams.integration

import net.msrandom.witchery.dreams.WitcheryDreams
import net.msrandom.witchery.integration.WitcheryIntegration

class DreamsWitcheryIntegration : WitcheryIntegration(WitcheryDreams.MOD_ID) {
    override fun getRestrictedTeleportDimensions() = listOf(WitcheryDreams.SPIRIT_WORLD)
}

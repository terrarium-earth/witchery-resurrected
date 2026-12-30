package net.msrandom.witchery.infusions.creature.ability

import net.msrandom.witchery.infusions.creature.CreatureAbility
import net.msrandom.witchery.infusions.creature.InfusionsCreatureAbilitySerializers

class SubmergedMiningCreatureAbility : CreatureAbility() {
    override val type
        get() = InfusionsCreatureAbilitySerializers.submergedMining
}

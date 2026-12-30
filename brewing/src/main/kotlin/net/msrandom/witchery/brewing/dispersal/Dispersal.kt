package net.msrandom.witchery.brewing.dispersal

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.world.entity.projectile.ThrowableItemProjectile
import net.minecraft.world.level.Level
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.brewing.actions.BrewDataBuilder
import net.msrandom.witchery.brewing.actions.SplashBrewData
import net.msrandom.witchery.brewing.actions.TriggerRitualBrewAction
import net.msrandom.witchery.cauldron.CauldronRitualStatus

interface Dispersal {
    fun durationScale(brewData: BrewDataBuilder, linger: Int, capacityUsed: Int): Double {
        return 1.0
    }

    fun impact(
        world: Level,
        hit: HitResult,
        brewData: SplashBrewData,
        potionEntity: ThrowableItemProjectile,
        playerThrown: Boolean,
    )

    fun updateRitual(cauldron: AbstractTileEntityWitchCauldron, ritualData: TriggerRitualBrewAction.Ritual.Data, covenSize: Int): CauldronRitualStatus

    companion object {
        @JvmField
        val REGISTRY = WitcheryBrewing.REGISTRIES.builtIn<Dispersal>(WitcheryBrewing.identifier("dispersal"))
    }
}

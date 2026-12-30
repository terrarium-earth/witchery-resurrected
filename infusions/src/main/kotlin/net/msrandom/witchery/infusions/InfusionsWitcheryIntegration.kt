package net.msrandom.witchery.infusions

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.entity.familiar.hasFamiliarPower
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.infusions.entity.InfusionsDataExtensions
import net.msrandom.witchery.infusions.infusion.Infusion
import net.msrandom.witchery.integration.WitcheryIntegration
import kotlin.jvm.optionals.getOrNull

class InfusionsWitcheryIntegration : WitcheryIntegration(WitcheryInfusions.MOD_ID) {
    override fun reduceMagicPower(entity: LivingEntity, factor: Float) {
        if (entity.level().isClientSide || entity !is Player) {
            return
        }

        val charges = InfusionsDataExtensions.INFUSION_CHARGES[entity]

        if (charges <= 0) {
            return
        }

        val costFactor = if (entity.hasFamiliarPower(InfusionsTags.FAMILIAR_INCREASES_INFUSION_CAPACITY)) {
            Infusion.FAMILIAR_COST_FACTOR / Infusion.NON_FAMILIAR_COST_FACTOR.toDouble()
        } else {
            1.0
        }

        val reduction = (factor * costFactor * Infusion.MAX_CHARGES).toInt().coerceAtLeast(1)
        InfusionsDataExtensions.INFUSION_CHARGES[entity] = (charges - reduction).coerceAtLeast(0)
    }
}

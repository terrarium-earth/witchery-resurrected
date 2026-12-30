package net.msrandom.witchery.infusions.creature.ability

import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.infusions.creature.CreatureAbility
import net.msrandom.witchery.infusions.creature.InfusionsCreatureAbilitySerializers

class FallFlyBoostCreatureAbility : CreatureAbility() {
    override val type: Type<*>
        get() = InfusionsCreatureAbilitySerializers.fallFlyingBoost

    override fun tick(player: Player) {
        if (!player.isFallFlying || player.isShiftKeyDown || player.isInWater) {
            return
        }

        val angle = player.lookAngle
        val deltaMovement = player.deltaMovement

        player.deltaMovement = deltaMovement.add(
            angle.x * 0.1 + (angle.x * 1.5 - deltaMovement.x) * 0.5,
            angle.y * 0.1 + (angle.y * 1.5 - deltaMovement.y) * 0.5,
            angle.z * 0.1 + (angle.z * 1.5 - deltaMovement.z) * 0.5
        )
    }
}

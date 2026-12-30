package net.msrandom.witchery.infusions.creature.ability

import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.infusions.creature.CreatureAbility
import net.msrandom.witchery.infusions.creature.InfusionsCreatureAbilitySerializers.climb
import net.msrandom.witchery.util.times

class ClimbCreatureAbility : CreatureAbility() {
    override val type: Type<*>
        get() = climb

    override fun tick(player: Player) {
        if (player.level().getBlockState(player.blockPosition().above()).isSolid) {
            player.deltaMovement *= Vec3(1.0, 0.6, 1.0)
        }

        if (player.horizontalCollision) {
            player.setDeltaMovement(player.deltaMovement.x, 0.3, player.deltaMovement.z)
        }

        if (player.isShiftKeyDown && player.horizontalCollision) {
            player.setDeltaMovement(player.deltaMovement.x, 0.0, player.deltaMovement.z)
        }
    }
}

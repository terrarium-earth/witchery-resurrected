package net.msrandom.witchery.infusions.creature.ability

import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.infusions.creature.CreatureAbility
import net.msrandom.witchery.infusions.creature.InfusionsCreatureAbilitySerializers.jump
import net.msrandom.witchery.util.plus

object JumpCreatureAbility : CreatureAbility() {
    override val type
        get() = jump

    override fun tick(player: Player) {
        if (player.jumping && player.deltaMovement.y > 0.0) {
            player.deltaMovement += Vec3(0.0, 0.06, 0.0)
        }
    }
}

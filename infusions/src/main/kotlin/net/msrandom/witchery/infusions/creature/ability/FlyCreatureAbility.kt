package net.msrandom.witchery.infusions.creature.ability

import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.infusions.creature.CreatureAbility
import net.msrandom.witchery.infusions.creature.InfusionsCreatureAbilitySerializers.fly
import net.msrandom.witchery.util.plus
import net.neoforged.neoforge.event.entity.living.LivingFallEvent

object FlyCreatureAbility : CreatureAbility() {
    override val type
        get() = fly

    override fun tick(player: Player) {
        if (player.jumping && player.deltaMovement.y > 0.0) {
            player.fallDistance = 0f
            player.deltaMovement += Vec3(0.0, 0.067, 0.0)
        }

        if (!player.onGround() && player.jumping) {
            player.fallDistance = 0f
            player.setDeltaMovement(player.deltaMovement.x, 0.42, player.deltaMovement.z)
        }
    }
}

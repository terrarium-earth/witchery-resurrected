package net.msrandom.witchery.infusions.creature.ability

import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.windcharge.WindCharge
import net.minecraft.world.level.Level
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.infusions.creature.CreatureAbility
import net.msrandom.witchery.infusions.creature.InfusionsCreatureAbilitySerializers

class WindChargeCreatureAbility : CreatureAbility() {
    override val type get() = InfusionsCreatureAbilitySerializers.windCharge

    override fun onActivate(level: Level, player: Player, elapsedTicks: Int, hit: HitResult?) {
        val charge = WindCharge(
            player,
            level,
            player.position().x(),
            player.eyePosition.y(),
            player.position().z()
        )

        charge.shootFromRotation(player, player.xRot, player.yRot, 0.0f, 1.5f, 1.0f)
        level.addFreshEntity(charge)
    }
}

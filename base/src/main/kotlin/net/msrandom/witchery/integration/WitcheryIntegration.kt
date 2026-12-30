package net.msrandom.witchery.integration

import net.minecraft.resources.ResourceKey
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level

abstract class WitcheryIntegration(val modId: String) {
    open val shouldUnload
        get() = false

    open fun init() {}
    open fun reduceMagicPower(entity: LivingEntity, factor: Float) {}
    open fun boostBloodPowers(player: Player, health: Float) {}
    open fun dropPlayerBackpack(player: Player) {}
    open fun canVampireBeKilled(player: Player) = false
    open fun isMorphed(player: Player) = false
    open fun getRestrictedTeleportDimensions() = listOf<ResourceKey<Level>>()
    open fun isWitchHunterTarget(player: Player) = false
    open fun cancelDamageCap(player: Player, source: DamageSource) = false
}

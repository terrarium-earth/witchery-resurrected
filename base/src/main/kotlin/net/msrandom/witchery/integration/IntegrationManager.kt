package net.msrandom.witchery.integration

import net.minecraft.resources.ResourceKey
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.msrandom.witchery.config.ConfigManager
import net.msrandom.witchery.isModLoaded
import java.util.*
import java.util.concurrent.ConcurrentHashMap

object IntegrationManager {
    private val HOOKS = Collections.newSetFromMap(ConcurrentHashMap<WitcheryIntegration, Boolean>())

    @SafeVarargs
    @JvmStatic
    fun register(module: ConfigManager.ModuleBuilder?, vararg hooks: () -> WitcheryIntegration) {
        val config = module?.let { it["integrations"]() }
        return hooks.forEach {
            it().let {
                if (isModLoaded(it.modId) && config?.get(it.modId, !it.shouldUnload)?.get() != false)
                    HOOKS.add(it)
            }
        }
    }

    @JvmStatic
    fun init() = HOOKS.forEach(WitcheryIntegration::init)

    @JvmStatic
    fun reduceMagicPower(entity: LivingEntity, factor: Float) =
        HOOKS.forEach { it.reduceMagicPower(entity, factor) }

    @JvmStatic
    fun boostBloodPowers(player: Player, health: Float) = HOOKS.forEach { it.boostBloodPowers(player, health) }

    @JvmStatic
    fun dropPlayerBackpack(player: Player) = HOOKS.forEach { it.dropPlayerBackpack(player) }

    @JvmStatic
    fun canVampireBeKilled(player: Player) = HOOKS.any { it.canVampireBeKilled(player) }

    @JvmStatic
    fun isMorphed(player: Player) = HOOKS.any { it.isMorphed(player) }

    @JvmStatic
    fun getRestrictedTeleportDimensions(): Set<ResourceKey<Level>> = HOOKS.flatMapTo(hashSetOf(), WitcheryIntegration::getRestrictedTeleportDimensions)

    @JvmStatic
    fun shouldHuntersTarget(player: Player) = HOOKS.any { it.isWitchHunterTarget(player) }

    @JvmStatic
    fun cancelDamageCap(player: Player, source: DamageSource) = HOOKS.any { it.cancelDamageCap(player, source) }
}

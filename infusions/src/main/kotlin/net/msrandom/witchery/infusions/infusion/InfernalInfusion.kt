package net.msrandom.witchery.infusions.infusion

import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.monster.Creeper
import net.minecraft.world.entity.monster.Spider
import net.minecraft.world.entity.monster.Zombie
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.infusions.creature.CreaturePower
import net.msrandom.witchery.infusions.creature.CreaturePowerData
import net.msrandom.witchery.infusions.entity.InfusionsDataExtensions
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.potion.PotionEnslaved
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.getBlockHitResult
import net.msrandom.witchery.util.playSoundAt
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.removeTarget
import java.util.Optional
import kotlin.jvm.optionals.getOrNull

class InfernalInfusion : Infusion() {
    override val iconSpriteLocation get() = ICON

    override fun onLeftClickEntity(level: Level, player: Player, otherEntity: Entity) {
        if (level.isClientSide || otherEntity !is LivingEntity || !otherEntity.isAlive) {
            return
        }

        if (player.isShiftKeyDown) {
            if (!PotionEnslaved.canCreatureBeEnslaved(otherEntity)) {
                player.playSoundAt(WitcherySounds.GENERIC_FAILURE)
                return
            }

            val mob = otherEntity as Mob
            if (PotionEnslaved.isMobEnslavedBy(mob, player)) {
                if (consumeCharges(level, player, 1)) {
                    trySacrificeCreature(player, mob)
                }
            } else if (consumeCharges(level, player, 5)) {
                PotionEnslaved.setEnslaverForMob(mob, player)
                otherEntity.removeTarget()
                mob.level().playSound(
                    null,
                    mob.x,
                    mob.y,
                    mob.z,
                    SoundEvents.ZOMBIE_INFECT,
                    player.soundSource,
                    0.5f,
                    mob.randomPitch,
                )

                level.addNewParticles(ParticleTypes.EFFECT, mob.x, mob.y, mob.z, 0.0, 20, 1.0, 2.0)
            }
        } else {
            if (!consumeCharges(level, player, 1)) {
                return
            }

            val r = 50
            var minionCount = 0
            val bounds = AABB(player.x - r, player.y - 15.0, player.z - r, player.x + r, player.y + 15.0, player.z + r)
            for (nearbyLivingEntity in level.getEntitiesOfClass(Mob::class.java, bounds)) {
                if (PotionEnslaved.isMobEnslavedBy(nearbyLivingEntity, player)) {
                    ++minionCount
                    nearbyLivingEntity.target = otherEntity
                    if (nearbyLivingEntity !is PathfinderMob) {
                        continue
                    }
                    nearbyLivingEntity.lastHurtByMob = otherEntity
                    if (nearbyLivingEntity !is Zombie && nearbyLivingEntity !is Creeper) {
                        continue
                    }
                    nearbyLivingEntity.goalSelector.addGoal(2, NearestAttackableTargetGoal(nearbyLivingEntity, otherEntity.javaClass, false))
                }
            }

            if (minionCount > 0) {
                level.playSound(null, otherEntity.x, otherEntity.y, otherEntity.z, SoundEvents.PLAYER_BREATH, SoundSource.PLAYERS, 0.5f, otherEntity.randomPitch)
                level.addNewParticles(ParticleTypes.CRIT, otherEntity.x, otherEntity.y, otherEntity.z, 0.0, 20, 0.5, 2.0)
            }
        }
    }

    private fun trySacrificeCreature(player: Player, creature: Mob) {
        val power = creature.type.builtInRegistryHolder().getData(CreaturePower.DATA_MAP)
        if (power != null) {
            val creaturePower = InfusionsDataExtensions.CREATURE_POWER[player].getOrNull()
            if (creaturePower?.power == power) {
                InfusionsDataExtensions.CREATURE_POWER[player] = Optional.of(CreaturePowerData(creaturePower.entityType, (creaturePower.charges + power.sacrificeCharges).coerceAtMost(20)))
            } else {
                InfusionsDataExtensions.CREATURE_POWER[player] = Optional.of(CreaturePowerData(creature.type, power.sacrificeCharges))
            }
            creature.hurt(player.damageSources().indirectMagic(player, null), creature.health + 1.0f)
        } else {
            playFailSound(player)
        }
    }

    override fun onUsingItemTick(stack: ItemStack, level: Level, player: Player, remainingUseDuration: Int) {}

    override fun releaseUsing(stack: ItemStack, level: Level, player: Player, countdown: Int) {
        if (level.isClientSide) {
            return
        }

        val elapsedTicks = stack.getUseDuration(player) - countdown
        val hit = player.getBlockHitResult(15.0)

        if (!player.isShiftKeyDown) {
            InfusionsDataExtensions.CREATURE_POWER[player].getOrNull()?.let { power ->
                val cost = (power.power?.abilities?.sumOf { it.extraActivationCost(level, player, elapsedTicks, hit) } ?: 0) + 1

                if (power.charges - cost >= 0 && consumeCharges(level, player, 1)) {
                    for (ability in power.power?.abilities ?: emptyList()) {
                        ability.onActivate(level, player, elapsedTicks, hit)
                    }

                    if (!player.abilities.instabuild) {
                        val charges = power.charges - cost

                        val newPower = if (charges <= 0) {
                            Optional.empty()
                        } else {
                            Optional.of(CreaturePowerData(power.entityType, charges))
                        }

                        InfusionsDataExtensions.CREATURE_POWER[player] = newPower
                    }
                } else {
                    playFailSound(player)
                }
            } ?: playFailSound(player)
            return
        }

        if (hit == null) {
            playFailSound(player)
            return
        }

        if (hit.direction != Direction.UP) {
            return
        }

        var minionCount = 0
        val r = 50
        val bounds = AABB(player.x - r, player.y - 15, player.z - r, player.x + r, player.y + 15, player.z + r)

        for (creature in level.getEntitiesOfClass(Mob::class.java, bounds)) {
            val pathfinder = creature as? PathfinderMob
            if (PotionEnslaved.isMobEnslavedBy(creature, player)) {
                ++minionCount
                creature.target = null
                creature.lastHurtByMob = null
                if (creature !is Spider && creature.navigation.moveTo(hit.blockPos.x.toDouble(), hit.blockPos.y + 1.0, hit.blockPos.z.toDouble(), 1.0) || pathfinder == null) {
                    continue
                }

                pathfinder.navigation.createPath(hit.blockPos, 0)
            }
        }

        if (minionCount > 0) {
            level.playSound(
                null,
                hit.blockPos.x.toDouble(),
                hit.blockPos.y + 1.0,
                hit.blockPos.z.toDouble(),
                SoundEvents.ITEM_PICKUP,
                player.soundSource,
                0.5f,
                level.randomPitch
            )
            level.addNewParticles(ParticleTypes.INSTANT_EFFECT, hit.blockPos.x.toDouble(), hit.blockPos.y + 1.0, hit.blockPos.z.toDouble(), 0.0, 20, 0.5, 2.0)
        }
    }

    companion object {
        private val ICON: ResourceLocation = ResourceLocation.withDefaultNamespace("block/netherrack")
    }
}

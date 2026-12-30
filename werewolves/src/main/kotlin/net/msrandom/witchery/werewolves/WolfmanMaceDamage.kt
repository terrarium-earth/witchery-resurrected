package net.msrandom.witchery.werewolves

import net.minecraft.core.Direction
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.TamableAnimal
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.decoration.ArmorStand
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.MaceItem.canSmashAttack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.LevelEvent
import net.minecraft.world.phys.Vec3
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.common.damagesource.DamageContainer
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent
import java.util.function.Consumer
import java.util.function.Predicate
import kotlin.math.pow

object WolfmanMaceDamage {
     private fun getAttackDamageBonus(attacker: LivingEntity, damagePerFallDistance: Float): Float {
        val fallHeightThreshold1 = 3.0f
        val fallHeightThreshold2 = 8.0f
        val fallDistance = attacker.fallDistance

        val damage = if (fallDistance <= fallHeightThreshold1) {
            fallDistance * 4.0f
        } else if (fallDistance <= fallHeightThreshold2) {
            (fallDistance - fallHeightThreshold1) * 2.0f + 12.0f
        } else {
            fallDistance - fallHeightThreshold2 + 22.0f
        }

        return damage + damagePerFallDistance * fallDistance
    }

    @SubscribeEvent
    fun handleDamage(event: LivingDamageEvent.Pre) {
        val attacker = event.container.source.directEntity

        if (attacker !is LivingEntity) {
            return
        }

        val perBlock = attacker.getAttribute(WerewolvesAttributes.SMASH_DAMAGE_PER_FALLEN_BLOCK)
        val armorEffectivenessReduction = attacker.getAttribute(WerewolvesAttributes.SMASH_DAMAGE_PER_FALLEN_BLOCK)

        if (perBlock != null && perBlock.value >= 0.0 && canSmashAttack(attacker)) {
            event.newDamage += getAttackDamageBonus(attacker, perBlock.value.toFloat())
        }

        if (armorEffectivenessReduction != null && armorEffectivenessReduction.value > 0.0) {
            event.container.addModifier(DamageContainer.Reduction.ARMOR) { container, amount ->
                val damage = container.newDamage

                val damageAbsorbed = damage - amount
                val absorption = (1f - damageAbsorbed / damage)

                val newAbsorption = 1f - (absorption - armorEffectivenessReduction.value.toFloat())

                damage * newAbsorption
            }
        }
    }

    @SubscribeEvent
    fun postDamage(event: LivingDamageEvent.Post) {
        val attacker = event.source.directEntity
        val target = event.entity

        if (attacker !is LivingEntity) {
            return
        }

        val armorEffectivenessReduction = attacker.getAttribute(WerewolvesAttributes.SMASH_DAMAGE_PER_FALLEN_BLOCK)

        if (armorEffectivenessReduction == null || armorEffectivenessReduction.value < 0 || !canSmashAttack(attacker)) {
            return
        }

        if (attacker !is ServerPlayer) {
            attacker.resetFallDistance()
            return
        }

        val level = attacker.level() as ServerLevel
        if (attacker.isIgnoringFallDamageFromCurrentImpulse && attacker.currentImpulseImpactPos != null) {
            if (attacker.currentImpulseImpactPos!!.y > attacker.position().y) {
                attacker.currentImpulseImpactPos = attacker.position()
            }
        } else {
            attacker.currentImpulseImpactPos = attacker.position()
        }

        attacker.setIgnoreFallDamageFromCurrentImpulse(true)
        attacker.deltaMovement = attacker.deltaMovement.with(Direction.Axis.Y, 0.01)
        attacker.connection.send(ClientboundSetEntityMotionPacket(attacker))

        knockback(level, attacker, target)
        attacker.resetFallDistance()
    }

    private fun knockback(level: Level, player: Player, entity: Entity) {
        level.levelEvent(LevelEvent.PARTICLES_SMASH_ATTACK, entity.onPos, 750)

        level.getEntitiesOfClass(
            LivingEntity::class.java,
            entity.boundingBox.inflate(3.5),
            knockbackPredicate(player, entity)
        ).forEach(
            Consumer { entity ->
                val diff = entity.position().subtract(entity.position())
                val knockbackPower = getKnockbackPower(player, entity, diff)
                val knockback = diff.normalize().scale(knockbackPower)

                if (knockbackPower > 0.0) {
                    entity.push(knockback.x, 0.7, knockback.z)
                    if (entity is ServerPlayer) {
                        entity.connection.send(ClientboundSetEntityMotionPacket(entity))
                    }
                }
            })
    }

    private fun knockbackPredicate(attacker: Entity, entity: Entity): Predicate<LivingEntity> {
        return Predicate { nearby ->
            val notSpectator = !nearby.isSpectator
            val notPlayer = nearby !== attacker && nearby !== entity
            val notAlliedToPlayer = !attacker.isAlliedTo(nearby)
            val notTamedByPlayer = !(nearby is TamableAnimal && entity is LivingEntity && nearby.isTame && nearby.isOwnedBy(entity))
            val notArmorStand = !(nearby is ArmorStand && nearby.isMarker)
            val withinRange = entity.distanceToSqr(nearby) <= 3.5.pow(2.0)
            val notFlyingInCreative = !(nearby is Player && nearby.isCreative && nearby.abilities.flying)
            notSpectator && notPlayer && notAlliedToPlayer && notTamedByPlayer && notArmorStand && withinRange && notFlyingInCreative
        }
    }

    private fun getKnockbackPower(player: Player, entity: LivingEntity, diff: Vec3): Double {
        val fallDistanceModifier = if (player.fallDistance > 5.0f) {
            2.0
        } else {
            1.0
        }

        val knockback = 1.0 - entity.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)

        val distance = diff.length()
        val distanceModifier = 3.5 - distance

        return distanceModifier * fallDistanceModifier * knockback * 0.7
    }
}

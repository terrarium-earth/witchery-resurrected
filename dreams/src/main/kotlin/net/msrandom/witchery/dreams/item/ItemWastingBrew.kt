package net.msrandom.witchery.dreams.item

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.core.BlockPos
import net.minecraft.tags.BlockTags
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.HitResult
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.msrandom.witchery.block.BlockCircleGlyph
import net.msrandom.witchery.block.BlockHeartGlyph
import net.msrandom.witchery.entity.KettleBrewProjectile
import net.msrandom.witchery.item.brews.ItemKettleBrew
import net.msrandom.witchery.util.checkPermissions
import net.msrandom.witchery.util.findSourceOwner
import java.util.UUID
import kotlin.math.sqrt

class ItemWastingBrew(properties: Properties) : ItemKettleBrew(properties) {
    override fun impact(level: Level, projectile: KettleBrewProjectile, hit: HitResult): Boolean {
        val entity = (hit as? EntityHitResult)?.entity

        val pos = entity?.blockPosition() ?: (hit as BlockHitResult).blockPos

        val caster = projectile.owner
        val brewMastery = caster.brewMastery

        val radius = if (brewMastery) {
            5
        } else {
            4
        }

        val targets = level.getEntitiesOfClass(LivingEntity::class.java, projectile.boundingBox.inflate(radius.toDouble(), 2.0, radius.toDouble()))
            for (victim in targets) {
                val distance = pos.distToCenterSqr(victim.position())
                if (distance < radius * radius) {
                    var power = 1.0 - sqrt(distance) / radius
                    if (victim === entity) {
                        power = 1.0
                    }

                    val baseDuration = (power * 400.0 + 0.5).toInt()
                    affectEntity(victim, baseDuration, caster, brewMastery)
                }
            }

        val blockRadius = radius - 1
        val blockRadiusSq = blockRadius * blockRadius
        for (position in BlockPos.betweenClosed(pos.offset(-blockRadius, -blockRadius, -blockRadius), pos.offset(blockRadius, blockRadius, blockRadius))) {
            if (pos.distSqr(position) <= blockRadiusSq) {
                val state = level.getBlockState(position)
                // TODO Unique tag
                if (state.`is`(BlockTags.REPLACEABLE_BY_TREES) && level.checkPermissions(projectile.findSourceOwner(), position, projectile.playerInitiated)) {
                    val block = state.block
                    if (block !is BlockHeartGlyph && block !is BlockCircleGlyph) {
                        Block.dropResources(state, level, position, null, caster, ItemStack.EMPTY)
                        level.removeBlock(position, false)
                    }
                }
            }
        }

        return true
    }

    override fun triggerTrap(level: Level, pos: BlockPos, entity: Entity, ownerId: UUID?, stack: ItemStack): Boolean {
        if (entity is LivingEntity) {
            affectEntity(entity, 400, null, false)
            return true
        }

        return false
    }

    private fun affectEntity(victim: LivingEntity, baseDuration: Int, caster: Entity?, brewMastery: Boolean) {
        if (victim is Player) {
            val minLevel = if (brewMastery) {
                6
            } else {
                10
            }

            val amplifier = if (brewMastery) {
                2
            } else {
                1
            }

            if (victim.foodData.foodLevel > minLevel) {
                victim.foodData.eat(-minLevel, 0.0f)
            }

            victim.addEffect(MobEffectInstance(MobEffects.HUNGER, baseDuration * 2, amplifier), caster)
            victim.addEffect(MobEffectInstance(MobEffects.POISON, (baseDuration / 3).coerceAtLeast(40), 0), caster)
        } else {
            val amplifier = if (brewMastery) {
                1
            } else {
                0
            }

            victim.addEffect(MobEffectInstance(MobEffects.WITHER, baseDuration * 2, amplifier), caster)
            victim.addEffect(MobEffectInstance(MobEffects.POISON, (baseDuration / 3).coerceAtLeast(40), 0), caster)
        }
    }
}

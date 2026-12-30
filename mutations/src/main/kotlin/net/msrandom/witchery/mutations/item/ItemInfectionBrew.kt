package net.msrandom.witchery.mutations.item

import net.minecraft.core.BlockPos
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.InfestedBlock
import net.minecraft.world.level.block.LevelEvent
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.entity.KettleBrewProjectile
import net.msrandom.witchery.item.brews.ItemKettleBrew
import net.msrandom.witchery.util.allowedToSet
import net.msrandom.witchery.util.findSourceOwner
import java.util.UUID

class ItemInfectionBrew(properties: Item.Properties) : ItemKettleBrew(properties) {
    override fun impact(level: Level, projectile: KettleBrewProjectile, hit: HitResult): Boolean {
        if (hit.type == HitResult.Type.BLOCK) {
            hit as BlockHitResult

            val state = level.getBlockState(hit.blockPos)
            if (level.allowedToSet(projectile.findSourceOwner(), projectile.playerInitiated, hit.blockPos, state)) {
                if (InfestedBlock.isCompatibleHostBlock(state)) {
                    level.setBlock(hit.blockPos, InfestedBlock.infestedStateByHost(state), Block.UPDATE_ALL)
                    return true
                }
            }

            return false
        } else if (hit.type == HitResult.Type.ENTITY) {
            hit as EntityHitResult

            if (hit.entity !is LivingEntity) {
                return spawnAtLocation(level, hit)
            }

            val entity = hit.entity as LivingEntity

            val caster = projectile.owner as? LivingEntity
            infectEntity(entity, caster, caster.brewMastery)

            return true
        }

        return spawnAtLocation(level, hit)
    }

    override fun triggerTrap(
        level: Level,
        pos: BlockPos,
        entity: Entity,
        ownerId: UUID?,
        stack: ItemStack
    ): Boolean {
        return entity is LivingEntity && infectEntity(entity, null, false)
    }

    private fun infectEntity(entity: LivingEntity, caster: LivingEntity?, brewMastery: Boolean): Boolean {
        val level = entity.level()

        if (entity !is Villager) {
            val damage = if (brewMastery) {
                4.0f
            } else {
                1.0f
            }

            entity.hurt(level.damageSources().thrown(entity, caster), damage)
            entity.addEffect(MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 8))
            return true
        }

        val zombieVillager = entity.convertTo(EntityType.ZOMBIE_VILLAGER, true) ?: return false

        zombieVillager.finalizeSpawn(level as ServerLevelAccessor, level.getCurrentDifficultyAt(entity.blockPosition()), MobSpawnType.CONVERSION, null)
        zombieVillager.villagerData = entity.villagerData
        if (entity.isBaby) {
            zombieVillager.isBaby = true
        }

        level.addFreshEntity(zombieVillager)
        level.levelEvent(LevelEvent.SOUND_GHAST_FIREBALL, zombieVillager.blockPosition(), 0)
        return true
    }
}

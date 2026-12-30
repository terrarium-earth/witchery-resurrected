package net.msrandom.witchery.item.brews

import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.entity.KettleBrewProjectile
import net.msrandom.witchery.util.*
import net.neoforged.neoforge.common.Tags
import java.util.UUID

class ItemErosionBrew(properties: Properties) : ItemKettleBrew(properties) {
    override fun impact(level: Level, projectile: KettleBrewProjectile, hit: HitResult): Boolean {
        val permissionOwner = projectile.findSourceOwner()

        if (hit !is BlockHitResult) {
            if (hit !is EntityHitResult) {
                return true
            }

            val entity = hit.entity
            if (entity !is LivingEntity) {
                spawnAtLocation(level, hit)
                return false
            }

            val caster = projectile.owner

            val damage = if (permissionOwner.brewMastery) {
                10.0f
            } else {
                8.0f
            }

            erodeEntity(level, entity, caster as? LivingEntity, damage)

            return true
        }

        if (!level.isBlockBreakable(permissionOwner, projectile.playerInitiated, hit.blockPos)) {
            return true
        }

        val counts = Reference2IntOpenHashMap<Block>()

        for (i in 2 downTo 0) {
            val height = 2 - i
            CircleUtils.filled(i) { x, y ->
                val position = hit.blockPos.offset(x, height, y)
                val state = level.getBlockState(position)
                if (state.`is`(Tags.Blocks.OBSIDIANS)) {
                    counts.addTo(state.block, 1)
                }

                // TODO replace this isFullBlock check with a check that ensures it's not water, lava, fire or air
                if (state.isSolidRender(level, position) && level.allowedToSet(permissionOwner, projectile.playerInitiated, position, state)) {
                    level.removeBlock(position, false)
                    level.addNewParticles(ParticleTypes.SPLASH, projectile.x, projectile.y, projectile.z)
                }
            }

            if (height != 0) {
                CircleUtils.filled(i) { x, y ->
                    val position = hit.blockPos.offset(x, -height, y)
                    val state = level.getBlockState(position)
                    if (state.`is`(Tags.Blocks.OBSIDIANS)) {
                        counts.addTo(state.block, 1)
                    }

                    if (state.isSolidRender(level, position) && level.allowedToSet(permissionOwner, projectile.playerInitiated, position, state)) {
                        level.removeBlock(position, false)
                        level.addNewParticles(ParticleTypes.SPLASH, projectile.x, projectile.y, projectile.z)
                    }
                }
            }
        }

        for ((type, quantity) in counts) {
            level.addFreshEntity(ItemEntity(level, hit.blockPos.x + 0.5, hit.blockPos.y + 0.5, hit.blockPos.z + 0.5, ItemStack(type, quantity)))
        }

        return true
    }

    override fun triggerTrap(level: Level, pos: BlockPos, entity: Entity, ownerId: UUID?, stack: ItemStack): Boolean {
        if (entity !is LivingEntity) {
            return false
        }

        erodeEntity(level, entity, null, 8f)
        return true
    }

    private fun erodeEntity(level: Level, entity: LivingEntity, caster: LivingEntity?, damage: Float) {
        entity.hurt(level.damageSources().thrown(entity, caster), damage)

        for (slot in EquipmentSlot.entries) {
            this.damageEquipment(entity.getItemBySlot(slot), level, caster, slot)
        }
    }

    private fun damageEquipment(stack: ItemStack, level: Level, caster: LivingEntity?, slot: EquipmentSlot) {
        if (stack.isDamageableItem && MetalHandler.isOreBasedGear(stack)) {
            caster?.let {
                stack.hurtAndBreak(100, it, slot)
            } ?: run {
                stack.hurtAndBreak(100, level as ServerLevel, null) {}
            }
        }
    }
}

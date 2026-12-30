package net.msrandom.witchery.item.brews

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.entity.KettleBrewProjectile
import net.msrandom.witchery.tags.WitcheryTags
import net.msrandom.witchery.util.allowedToSet
import net.msrandom.witchery.util.checkPermissions
import net.msrandom.witchery.util.findEntity
import net.msrandom.witchery.util.findSourceOwner
import java.util.UUID

class ItemThornsBrew(properties: Properties) : ItemKettleBrew(properties) {
    override fun impact(
        level: Level,
        projectile: KettleBrewProjectile,
        hit: HitResult
    ): Boolean {
        val permissionOwner = projectile.findSourceOwner()
        val brewMastery = projectile.owner.brewMastery

        when (hit) {
            is BlockHitResult -> {
                if (hit.direction == Direction.UP || level.getBlockState(hit.blockPos).block === Blocks.CACTUS) {
                    val height = if (brewMastery) {
                        4
                    } else {
                        3
                    }

                    if (plantCactus(level, hit.blockPos, height, permissionOwner, projectile.playerInitiated)) {
                        return true
                    }
                }
                val pos = hit.blockPos.relative(hit.direction)
                level.addFreshEntity(ItemEntity(level, pos.x + 0.5, pos.y + 0.5, pos.z + 0.5, ItemStack(this)))
                return false
            }

            is EntityHitResult -> {
                val height = if (brewMastery) {
                    2
                } else {
                    1
                }

                val pos = hit.entity.blockPosition()

                var success = true

                for (direction in Direction.Plane.HORIZONTAL) {
                    if (!plantCactus(level, pos.relative(direction), height, permissionOwner, projectile.playerInitiated)) {
                        success = false
                        break
                    }
                }

                if (!success) {
                    level.addFreshEntity(ItemEntity(level, hit.entity.x, hit.entity.y, hit.entity.z, ItemStack(this)))
                    return false
                }

                return true
            }

            else -> return false
        }
    }

    override fun triggerTrap(level: Level, pos: BlockPos, entity: Entity, ownerId: UUID?, stack: ItemStack): Boolean {
        plantCactus(level, pos, 4, ownerId?.let(level::findEntity), true)
        return true
    }

    private fun plantCactus(world: Level, pos: BlockPos, height: Int, caster: Entity?, playerInitiated: Boolean): Boolean {
        var pos = pos
        if (!world.getBlockState(pos).isSolid) {
            pos = pos.below()
        }
        val state = world.getBlockState(pos)

        if (!state.`is`(WitcheryTags.CAN_BE_REPLACED_BY_CACTUS)) {
            return false
        }

        if (!world.allowedToSet(caster, playerInitiated, pos)) {
            return false
        }

        // TODO Is there a more flexible way to check here?
        if (!state.`is`(Blocks.CACTUS)) {
            world.setBlockAndUpdate(pos, Blocks.SAND.defaultBlockState())
        } else {
            while (world.getBlockState(pos).block === Blocks.CACTUS) {
                pos = pos.above()
            }
            pos = pos.below()
        }

        for (i in 1..height) {
            if (pos.y + i >= world.maxBuildHeight) {
                break
            }

            if (!KettleBrewProjectile.replaceBlock(world, pos.above(i), Blocks.CACTUS, caster, playerInitiated)) {
                break
            }
        }

        return true
    }
}

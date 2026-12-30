package net.msrandom.witchery.item.brews

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.tags.FluidTags
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.monster.Blaze
import net.minecraft.world.entity.monster.Creeper
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.entity.KettleBrewProjectile
import net.msrandom.witchery.util.checkPermissions
import net.msrandom.witchery.util.findEntity
import net.msrandom.witchery.util.findSourceOwner
import net.msrandom.witchery.util.placeShield
import java.util.UUID
import kotlin.math.atan2

class ItemFrostBrew(properties: Properties) : ItemKettleBrew(properties) {
    override fun impact(
        level: Level,
        projectile: KettleBrewProjectile,
        hit: HitResult,
    ): Boolean {
        val permissionOwner = projectile.findSourceOwner()

        when (hit) {
            is BlockHitResult -> {
                if (this.freezeSurroundingWater(
                        level,
                        hit.blockPos,
                        hit.blockPos,
                        3,
                        permissionOwner,
                        projectile.playerInitiated,
                    )
                ) {
                    return true
                }

                val caster = projectile.owner
                val rotation = if (caster == null) {
                    0f
                } else {
                    Math.toDegrees(atan2(projectile.z - caster.z, projectile.x - caster.x)).toFloat() + 90f
                }

                if (hit.direction == Direction.UP) {
                    level.placeShield(hit.blockPos, rotation) {
                        KettleBrewProjectile.replaceBlock(
                            level,
                            it,
                            Blocks.ICE,
                            permissionOwner,
                            projectile.playerInitiated
                        )
                    }

                    return true
                }

                if (hit.direction != Direction.DOWN) {
                    level.placeShield(hit.blockPos.relative(hit.direction), rotation) {
                        KettleBrewProjectile.replaceBlock(
                            level,
                            it,
                            Blocks.ICE,
                            permissionOwner,
                            projectile.playerInitiated
                        )
                    }

                    return true
                }

                return spawnAtLocation(level, hit)
            }

            is EntityHitResult -> explodeIceBlock(level, hit.entity, permissionOwner, projectile.playerInitiated)
            else -> return true
        }
        return true
    }

    override fun triggerTrap(level: Level, pos: BlockPos, entity: Entity, ownerId: UUID?, stack: ItemStack): Boolean {
        explodeIceBlock(level, entity, ownerId?.let(level::findEntity), true)
        return true
    }

    private fun freezeSurroundingWater(
        world: Level,
        pos: BlockPos,
        startPosition: BlockPos,
        range: Int,
        actor: Entity?,
        playerInitiated: Boolean
    ): Boolean {
        if (pos.distSqr(startPosition) >= range * range) {
            return false
        }

        var frozeWater = false
        for (direction in Direction.entries) {
            val position = pos.relative(direction)
            if (freezeWater(world, position, actor, playerInitiated)) {
                freezeSurroundingWater(world, position, startPosition, range, actor, playerInitiated)
                frozeWater = true
            }
        }

        return frozeWater
    }

    private fun freezeWater(world: Level, pos: BlockPos, actor: Entity?, playerInitiated: Boolean): Boolean {
        if (world.getFluidState(pos).`is`(FluidTags.WATER) && world.checkPermissions(actor, pos, playerInitiated)) {
            world.setBlockAndUpdate(pos, Blocks.ICE.defaultBlockState())
            return true
        }

        return false
    }

    private fun explodeIceBlock(world: Level, entity: Entity, actor: Entity?, playerInitiated: Boolean) {
        val block = Blocks.ICE

        val immune = entity is Blaze || entity.bbHeight > 2.5
        var height: Int

        if (immune) {
            KettleBrewProjectile.replaceBlock(
                world,
                entity.blockPosition(),
                Blocks.WATER.defaultBlockState(),
                actor,
                playerInitiated,
            )

            height = 1
        } else {
            height = 3
        }

        val pos = entity.position().subtract(0.0, 1.0, 0.0)

        KettleBrewProjectile.replaceBlock(world, BlockPos.containing(pos), block, actor, playerInitiated)

        for (x in 0..<4) {
            for (z in 0..<4) {
                val center = (x == 1 || x == 2) && (z == 1 || z == 2)

                val x = x - 1.5
                val z = z - 1.5

                if (!center) {
                    for (dy in 0..height) {
                        val blockPos = BlockPos.containing(pos.add(x, dy.toDouble(), z))
                        KettleBrewProjectile.replaceBlock(world, blockPos, block, actor, playerInitiated)
                    }
                } else if (!immune) {
                    val blockPos = BlockPos.containing(pos.add(x, height.toDouble(), z))
                    KettleBrewProjectile.replaceBlock(world, blockPos, block, actor, playerInitiated)
                }
            }
        }

        if (entity is Creeper) {
            val interaction = if (world.checkPermissions(actor, entity.blockPosition(), playerInitiated)) {
                // Flint & Steeling creepers causes mob interaction explosions, so this follows that
                Level.ExplosionInteraction.MOB
            } else {
                Level.ExplosionInteraction.NONE
            }

            val radius = if (entity.isPowered) {
                6f
            } else {
                3f
            }

            world.explode(entity, entity.x, entity.y, entity.z, radius, interaction)

            entity.remove(Entity.RemovalReason.KILLED)
        }
    }
}

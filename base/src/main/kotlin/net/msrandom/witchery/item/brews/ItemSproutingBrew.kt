package net.msrandom.witchery.item.brews

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.RotatedPillarBlock
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.block.BlockRowanLeaves
import net.msrandom.witchery.block.wood.WoodFamily
import net.msrandom.witchery.entity.KettleBrewProjectile
import net.msrandom.witchery.init.WitcheryWoodTypes
import net.msrandom.witchery.util.findEntity
import net.msrandom.witchery.util.findSourceOwner
import java.util.UUID
import kotlin.jvm.optionals.getOrNull

class ItemSproutingBrew(properties: Properties) : ItemKettleBrew(properties) {
    override fun impact(
        level: Level,
        projectile: KettleBrewProjectile,
        hit: HitResult
    ): Boolean {
        if (hit is BlockHitResult) {
            val extent = if (projectile.owner.brewMastery) {
                20
            } else {
                15
            }

            growBranch(hit.blockPos, level, hit.direction, extent, projectile.boundingBox, projectile.findSourceOwner(), projectile.playerInitiated)

            return true
        }

        return spawnAtLocation(level, hit)
    }

    override fun triggerTrap(level: Level, pos: BlockPos, entity: Entity, ownerId: UUID?, stack: ItemStack): Boolean {
        growBranch(pos, level, Direction.UP, 10, AABB(pos), ownerId?.let(level::findEntity), true)
        return true
    }

    companion object {
        @JvmStatic
        fun growBranch(pos: BlockPos, level: Level, direction: Direction, extent: Int, boundingBox: AABB, actor: Entity?, playerInitiated: Boolean) {
            val woodBlockSetRegistry = level.registryAccess().registryOrThrow(WoodFamily.REGISTRY)
            val state = level.getBlockState(pos)
            val block = state.block

            val set = woodBlockSetRegistry.firstOrNull { block in it.associated } ?: run {
                woodBlockSetRegistry.getRandom(level.random).getOrNull()?.value()
            } ?: return

            val logBlock = set.log
            val leavesBlock = set.leaves
            val logState = logBlock.defaultBlockState().setValue(RotatedPillarBlock.AXIS, direction.axis)

            var distance = if (direction == Direction.UP && !state.isSolid) {
                0
            } else {
                1
            }

            val highestBlock = level.maxBuildHeight - 1

            while (distance < extent) {
                val p = pos.offset(
                    distance * direction.stepX,
                    distance * direction.stepY,
                    distance * direction.stepZ
                )

                if (p.y >= highestBlock) {
                    break
                }

                if (!KettleBrewProjectile.replaceBlock(level, p, logState, actor, playerInitiated)) {
                    break
                }

                val leafChance = 0.16666667f

                if (level.random.nextFloat() >= leafChance) {
                    ++distance
                    continue
                }

                val validLeafDirections = Direction.entries.filter {
                    it.axis != direction.axis
                }

                val leafDirection = validLeafDirections[level.random.nextInt(validLeafDirections.size)]
                val leafPos = pos.relative(leafDirection)

                if (leavesBlock === WitcheryWoodTypes.ROWAN.leaves) {
                    KettleBrewProjectile.replaceBlock(
                        level,
                        leafPos,
                        leavesBlock.defaultBlockState()
                        .setValue(BlockRowanLeaves.HAS_BERRIES, level.random.nextInt(4) == 0),
                        actor,
                        playerInitiated,
                    )
                } else {
                    KettleBrewProjectile.replaceBlock(level, leafPos, leavesBlock, actor, playerInitiated)
                }

                ++distance
            }

            if (direction != Direction.UP) {
                return
            }

            val targets = level.getEntitiesOfClass(LivingEntity::class.java, boundingBox.inflate(0.0, 2.0, 0.0))

            if (targets.isEmpty()) {
                return
            }

            val dy = if (distance + pos.y > highestBlock) {
                highestBlock
            } else {
                distance
            }

            val targetPos = pos.offset(0, dy + 1, 0)

            for (entity in targets) {
                if (!level.getBlockState(targetPos).isSolid && !level.getBlockState(targetPos.above()).isSolid) {
                    entity.setPos(targetPos.x + 0.5, targetPos.y.toDouble(), targetPos.z + 0.5)
                }
            }
        }
    }
}

package net.msrandom.witchery.item.brews

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.tags.BlockTags
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.VineBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.entity.KettleBrewProjectile
import net.msrandom.witchery.util.checkPermissions
import net.msrandom.witchery.util.findEntity
import net.msrandom.witchery.util.findSourceOwner
import java.util.UUID

class ItemVinesBrew(properties: Properties) : ItemKettleBrew(properties) {
    override fun impact(level: Level, projectile: KettleBrewProjectile, hit: HitResult): Boolean {
        if (hit !is BlockHitResult || hit.direction == Direction.DOWN || hit.direction == Direction.UP) {
            level.addFreshEntity(ItemEntity(level, hit.location.x, hit.location.y + (if (hit is BlockHitResult && hit.direction == Direction.DOWN) -1 else 1) + 0.5, hit.location.z + 0.5, ItemStack(this)))
            return false
        }

        placeVines(level, hit.blockPos, hit.direction, projectile.findSourceOwner(), projectile.playerInitiated, projectile.owner.brewMastery)

        return true
    }

    override fun triggerTrap(level: Level, pos: BlockPos, entity: Entity, ownerId: UUID?, stack: ItemStack): Boolean {
        for (direction in Direction.Plane.HORIZONTAL) {
            placeVines(level, pos, direction, ownerId?.let(level::findEntity), playerInitiated = true, brewMastery = false)
        }

        return true;
    }

    private fun placeVines(level: Level, pos: BlockPos, direction: Direction, caster: Entity?, playerInitiated: Boolean, brewMastery: Boolean) {
        var state = Blocks.VINE.defaultBlockState()

        state = state.setValue(VineBlock.PROPERTY_BY_DIRECTION.getValue(direction.opposite), true)

        var relative = pos
        if (!this.isNotSolidOrLeaves(level.getBlockState(relative.relative(direction))) || !level.getBlockState(relative).isSolid) {
            relative = relative.relative(direction)
        }

        while (this.isNotSolidOrLeaves(level.getBlockState(relative.relative(direction))) && level.getBlockState(relative).isSolid && relative.y > 0) {
            val target = relative.relative(direction)
            if (level.checkPermissions(caster, target, playerInitiated)) {
                level.setBlock(target, state, 3)
            }

            val p = relative.relative(direction)
            if (level.isClientSide) {
                repeat(20) {
                    level.addParticle(ParticleTypes.POOF, p.x + level.random.nextDouble() * 2 - 0.5, p.y + level.random.nextDouble() + 0.5, p.z + level.random.nextDouble() * 2 - 0.5, 0.0, 0.0, 0.0)
                }
            }
            relative = relative.below()
            if (!this.isNotSolidOrLeaves(level.getBlockState(relative.relative(direction))) || !level.getBlockState(relative).isSolid) {
                relative = relative.relative(direction)

                if (!brewMastery || this.isNotSolidOrLeaves(level.getBlockState(relative.relative(direction))) && level.getBlockState(relative).isSolid) {
                    continue
                }

                relative = relative.relative(direction)
            }
        }

        var above = pos.above()
        if (!level.getBlockState(above).isSolid) {
            above = above.relative(direction.opposite)
            if (brewMastery && !level.getBlockState(above).isSolid) {
                above = above.relative(direction.opposite)
            }
        }

        while (this.isNotSolidOrLeaves(level.getBlockState(above.relative(direction))) && level.getBlockState(above).isSolid && above.y < level.maxBuildHeight) {
            val target = above.relative(direction)
            if (level.checkPermissions(caster, target, playerInitiated)) {
                level.setBlockAndUpdate(target, state)
            }
            val p = above.relative(direction)
            if (level.isClientSide) {
                repeat(20) {
                    level.addParticle(ParticleTypes.POOF, p.x + level.random.nextDouble() * 2 - 0.5, p.y + level.random.nextDouble() + 0.5, p.z + level.random.nextDouble() * 2 - 0.5, 0.0, 0.0, 0.0)
                }
            }
            above = above.above()
            if (!level.getBlockState(above).isSolid) {
                above = above.relative(direction.opposite)
                if (!brewMastery || level.getBlockState(above).isSolid) {
                    continue
                }
                above = above.relative(direction.opposite)
            }
        }
    }

    // TODO Have a better check here, probably tag
    private fun isNotSolidOrLeaves(state: BlockState) = !state.isSolid || state.`is`(BlockTags.LEAVES)
}

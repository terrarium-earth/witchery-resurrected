package net.msrandom.witchery.item.brews

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.entity.KettleBrewProjectile
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.checkPermissions
import net.msrandom.witchery.util.findEntity
import net.msrandom.witchery.util.findSourceOwner
import java.util.UUID

class ItemWebsBrew(properties: Properties) : ItemKettleBrew(properties) {
    override fun impact(
        level: Level,
        projectile: KettleBrewProjectile,
        hit: HitResult,
    ) = when (hit) {
        is BlockHitResult -> {
            explodeWeb(level, hit.blockPos, hit.direction, projectile.findSourceOwner(), projectile.playerInitiated, projectile.owner.brewMastery)
            true
        }

        is EntityHitResult -> {
            explodeWeb(level, hit.entity.blockPosition(), null, projectile.findSourceOwner(), projectile.playerInitiated, projectile.owner.brewMastery)
            true
        }

        else -> false
    }

    override fun triggerTrap(level: Level, pos: BlockPos, entity: Entity, ownerId: UUID?, stack: ItemStack): Boolean {
        explodeWeb(
            level,
            pos,
            Direction.UP,
            ownerId?.let(level::findEntity),
            playerInitiated = true,
            brewMastery = false
        )

        return true
    }

    companion object {
        fun setWeb(world: Level, pos: BlockPos, caster: Entity?, playerInitiated: Boolean): Boolean {
            if (!world.checkPermissions(caster, pos, playerInitiated)) {
                return false
            }

            val original = world.getBlockState(pos)

            if (!original.isSolid || original.canBeReplaced() || original.block == Blocks.SNOW) {
                world.setBlockAndUpdate(pos, Blocks.COBWEB.defaultBlockState())
                world.addNewParticles(ParticleTypes.POOF, pos.x + 0.5, pos.y + 0.5, pos.z + 0.5)

                return true
            }

            return false
        }

        @JvmStatic
        fun explodeWeb(world: Level, pos: BlockPos, side: Direction?, caster: Entity?, playerInitiated: Boolean, brewMastery: Boolean) {
            val p = if (side == null) {
                pos
            } else {
                pos.relative(side)
            }

            setWeb(world, p, caster, playerInitiated)

            for (direction in Direction.entries) {
                setWeb(world, p.relative(direction), caster, playerInitiated)
            }

            if (brewMastery) {
                for (x in arrayOf(-1, 1)) {
                    for (z in arrayOf(-1, 1)) {
                        setWeb(world, p.offset(x, 0, z), caster, playerInitiated)
                    }
                }
            }
        }
    }
}

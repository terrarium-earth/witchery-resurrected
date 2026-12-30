package net.msrandom.witchery.dreams.item

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.material.Fluid
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.entity.KettleBrewProjectile
import net.msrandom.witchery.item.brews.ItemKettleBrew
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.checkPermissions
import net.msrandom.witchery.util.findEntity
import net.msrandom.witchery.util.findSourceOwner
import java.util.UUID

class ItemFluidBrew(private val fluid: Fluid, properties: Properties) : ItemKettleBrew(properties, true) {
    override fun impact(
        level: Level,
        projectile: KettleBrewProjectile,
        hit: HitResult,
    ): Boolean {
        when (hit.type) {
            HitResult.Type.BLOCK -> {
                val blockHitResult = hit as BlockHitResult
                this.depositLiquid(level, blockHitResult.blockPos, blockHitResult.direction, projectile.findSourceOwner(), projectile.playerInitiated)
            }

            HitResult.Type.ENTITY -> {
                val entityHitResult = hit as EntityHitResult
                this.depositLiquid(level, entityHitResult.entity.blockPosition(), null, projectile.findSourceOwner(), projectile.playerInitiated)
            }

            HitResult.Type.MISS -> {}
        }

        return true
    }

    private fun depositLiquid(world: Level, pos: BlockPos, side: Direction?, actor: Entity?, playerInitiated: Boolean) {
        var p = if (side == null) pos else pos.relative(side)

        if (side == Direction.UP && !world.getBlockState(pos).isSolid) {
            p = p.below()
        }

        if (!world.getBlockState(p).isSolid && world.checkPermissions(actor, p, playerInitiated)) {
            world.setBlock(p, this.fluid.defaultFluidState().createLegacyBlock(), Block.UPDATE_ALL)
            world.addNewParticles(ParticleTypes.POOF, p.x + 0.5, p.y + 0.5, p.z + 0.5)
        }
    }

    override fun triggerTrap(
        level: Level,
        pos: BlockPos,
        entity: Entity,
        ownerId: UUID?,
        stack: ItemStack
    ): Boolean {
        depositLiquid(level, pos, null, ownerId?.let(level::findEntity), true)
        return true
    }
}

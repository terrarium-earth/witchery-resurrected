package net.msrandom.witchery.item.brews

import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.entity.KettleBrewProjectile
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.allowedToSet
import net.msrandom.witchery.util.checkPermissions
import net.msrandom.witchery.util.findSourceOwner
import java.util.UUID

class ItemSubstitutionBrew(properties: Properties) : ItemKettleBrew(properties, true) {
    private fun spiral(r: Int, action: (x: Int, z: Int) -> Boolean) {
        var x = 0
        var z = 0
        var dx = 0
        var dz = -1
        val blocks = (r * 2) * (r * 2)

        for (i in 0..<blocks) {
            if (-r <= x && x <= r && -r <= z && z <= r) {
                if (action(x, z)) {
                    break
                }
            }

            if (
                (x == z) ||
                (x < 0 && x == -z) ||
                (x > 0 && x == (1 - z))
            ) {
                val temp = dx
                dx = -dz
                dz = temp
            }

            x += dx
            z += dz
        }
    }

    override fun impact(level: Level, projectile: KettleBrewProjectile, hit: HitResult): Boolean {
        if (hit !is BlockHitResult) {
            return spawnAtLocation(level, hit)
        }

        val caster = projectile.owner
        val r = if (caster.brewMastery) {
            6
        } else {
            4
        }

        val entities = level.getEntitiesOfClass(ItemEntity::class.java, projectile.boundingBox.inflate(r.toDouble()))

        if (entities.isEmpty()) {
            return true
        }

        val items = ArrayList<ItemEntity>()
        for (item in entities) {
            val distanceSq = item.distanceToSqr(projectile)
            if (distanceSq <= r * r) {
                val stack = item.item
                if (stack.item !is BlockItem) {
                    continue
                }

                items.add(item)
            }
        }

        val state = level.getBlockState(hit.blockPos)
        val target = state.block

        val permissionOwner = projectile.findSourceOwner()

        if (items.isEmpty() || !level.allowedToSet(permissionOwner, projectile.playerInitiated, hit.blockPos)) {
            return true
        }

        var itemIndex = 0
        var blocksReplaced = 0

        spiral(r) { x, z ->
            val pos = hit.blockPos.offset(x, 0, z)

            if (hit.blockPos.distSqr(pos) >= r * r) {
                return@spiral false
            }

            var dy: Int
            var found = false

            for (i in 0..4) {
                val distance = (i + 1) / 2
                val sign = i % 2 * 2 - 1

                dy = distance * sign

                if (level.getBlockState(pos.above(dy)).`is`(target) && level.getBlockState(pos.above(dy + 1)).canBeReplaced()) {
                    found = true
                    break
                }
            }

            if (!found || !level.checkPermissions(permissionOwner, pos, projectile.playerInitiated)) {
                return@spiral false
            }

            val stack = items.getOrNull(itemIndex)?.item ?: return@spiral true
            val item = stack.item as BlockItem
            val placeableState: BlockState = item.block.defaultBlockState()
            ++blocksReplaced

            if (level.setBlockAndUpdate(pos, placeableState)) {
                BlockItem.updateCustomBlockEntityTag(level, caster as? Player, pos, stack)
                placeableState.block.setPlacedBy(level, pos, placeableState, caster as? LivingEntity, stack)
            }

            level.addNewParticles(ParticleTypes.INSTANT_EFFECT, pos.x + 0.5, pos.y.toDouble(), pos.z + 0.5)
            stack.shrink(1)

            if (!stack.isEmpty) {
                return@spiral false
            }

            items[itemIndex].discard()

            ++itemIndex > items.size
        }

        while (blocksReplaced > 0) {
            val item = target.asItem()

            val quantity = blocksReplaced.coerceAtMost(item.defaultMaxStackSize)

            blocksReplaced -= quantity

            level.addFreshEntity(
                ItemEntity(
                    level,
                    hit.blockPos.x + 0.5,
                    hit.blockPos.y + 1.5,
                    hit.blockPos.z + 0.5,
                    ItemStack(target, quantity),
                )
            )
        }

        return true
    }

    override fun triggerTrap(level: Level, pos: BlockPos, entity: Entity, ownerId: UUID?, stack: ItemStack): Boolean {
        return false
    }
}

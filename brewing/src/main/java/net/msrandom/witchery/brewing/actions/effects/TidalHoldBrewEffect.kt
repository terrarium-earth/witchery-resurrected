package net.msrandom.witchery.brewing.actions.effects

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.msrandom.witchery.brewing.block.BrewingBlocks.temporaryHold
import net.msrandom.witchery.util.CircleUtils.filledSphere

class TidalHoldBrewEffect : BrewEffect(0) {
    override val isInstant: Boolean
        get() = false

    override fun affectBlock(
        thrower: Entity?,
        playerThrown: Boolean,
        permissionEntity: Entity?,
        world: Level,
        position: BlockPos,
        side: Direction,
        radius: Int,
        amplifier: Int,
        duration: Int,
        stack: ItemStack,
    ) {
        if (world.isClientSide) {
            return
        }

        filledSphere((radius + 2).coerceAtLeast(1)) { x: Int, y: Int, z: Int ->
            val pos = position.offset(x, y, z)

            if (world.getBlockState(pos).`is`(Blocks.WATER)) {
                temporaryHold.hold(world, pos, duration, thrower, playerThrown)
            }
        }
    }
}

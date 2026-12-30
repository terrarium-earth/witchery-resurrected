package net.msrandom.witchery.brewing.actions.effects

import net.minecraft.world.entity.Entity
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.item.ItemStack
import net.minecraft.core.Direction
import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.msrandom.witchery.brewing.block.BrewingBlocks
import net.msrandom.witchery.util.CircleUtils

class LavaHoldBrewEffect : BrewEffect(0) {
    override val isInstant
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
        stack: ItemStack
    ) {
        if (world.isClientSide) {
            return
        }

        CircleUtils.filledSphere(radius + 2) { x, y, z ->
            val pos = position.offset(x, y, z)

            if (world.getBlockState(pos).`is`(Blocks.LAVA)) {
                BrewingBlocks.temporaryHold.hold(world, pos, duration, thrower, playerThrown)
            }
        }
    }
}

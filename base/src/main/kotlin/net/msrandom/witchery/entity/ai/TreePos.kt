package net.msrandom.witchery.entity.ai

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.tags.BlockTags
import net.minecraft.util.Mth
import net.minecraft.world.entity.Mob
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.LeavesBlock
import net.minecraft.world.phys.Vec3

fun Level.findTreePerchPos(mob: Mob, radius: Int, yRange: Int): Vec3? {
    val mobPos = mob.blockPosition()
    val abovePos = BlockPos.MutableBlockPos()
    val currentPos = BlockPos.MutableBlockPos()

    for (potentialPos in BlockPos.betweenClosed(
        Mth.floor(mob.x - radius),
        Mth.floor(mob.y - yRange),
        Mth.floor(mob.z - radius),
        Mth.floor(mob.x + radius),
        Mth.floor(mob.y + yRange),
        Mth.floor(mob.z + radius),
    )) {
        if (potentialPos == mobPos) {
            continue
        }

        val state = getBlockState(currentPos.setWithOffset(potentialPos, Direction.DOWN))
        val isTree =
            state.block is LeavesBlock || state.`is`(BlockTags.LOGS)

        if (isTree &&
            isEmptyBlock(potentialPos) &&
            isEmptyBlock(abovePos.setWithOffset(potentialPos, Direction.UP))
        ) {
            return Vec3.atBottomCenterOf(potentialPos)
        }
    }

    return null
}

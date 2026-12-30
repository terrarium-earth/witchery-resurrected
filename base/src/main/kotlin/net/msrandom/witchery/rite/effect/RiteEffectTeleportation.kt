package net.msrandom.witchery.rite.effect

import net.minecraft.core.BlockPos
import net.minecraft.util.Unit
import net.minecraft.world.level.Level
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.rite.RiteStep

abstract class RiteEffectTeleportation(protected val radius: Int) : SimpleRiteEffect() {
    protected abstract fun teleport(level: Level, pos: BlockPos, ritual: ActiveRite): Boolean

    override fun update(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite, context: Unit): RiteStep.Result {
        return if (teleport(level, pos, ritual)) {
            RiteStep.Result.Complete
        } else RiteStep.Result.Abort
    }
}

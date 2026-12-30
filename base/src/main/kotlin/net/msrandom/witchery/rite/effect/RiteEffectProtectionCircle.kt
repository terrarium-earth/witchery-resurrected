package net.msrandom.witchery.rite.effect

import net.minecraft.core.BlockPos
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Unit
import net.minecraft.world.level.Level
import net.msrandom.witchery.block.entity.PowerSources
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.util.randomPitch

abstract class RiteEffectProtectionCircle(protected val radius: Int, protected val upkeepPowerCost: Int, protected val costInterval: Int, protected val ticksToLive: Int) : SimpleRiteEffect() {
    override val runInterval: Int
        get() = 1

    protected abstract fun update(level: Level, pos: BlockPos, radius: Int, ticks: Int, rite: ActiveRite)

    override fun update(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite, context: Unit): RiteStep.Result {
        if (ticks < 20) {
            return RiteStep.Result.Ongoing
        }

        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5f, level.randomPitch)

        return RiteStep.Result.Upkeep
    }

    override fun upkeep(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite, context: Unit): RiteStep.UpkeepResult {
        if (upkeepPowerCost > 0.0f) {
            val powerSource = PowerSources.findClosestPowerSource(level, pos) ?: return RiteStep.UpkeepResult.Ongoing

            if (ticks % costInterval == 0 && !powerSource.tryUse(upkeepPowerCost)) {
                return RiteStep.UpkeepResult.Abort
            }
        }

        if (ticksToLive > 0 && ticks / 20 >= ticksToLive) {
            return RiteStep.UpkeepResult.Complete
        }

        update(level, pos, radius, ticks, ritual)
        return RiteStep.UpkeepResult.Ongoing
    }
}

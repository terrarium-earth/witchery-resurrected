package net.msrandom.witchery.rite.effect

import com.mojang.datafixers.Products
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ColorParticleOption
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Unit
import net.minecraft.world.level.Level
import net.msrandom.events.EventArgs
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.util.CircleUtils
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.isAir
import net.msrandom.witchery.util.randomPitch

abstract class RiteEffectExpandingEffect(
    private val maxRadius: Int,
    private val height: Int,
    private val blackMagic: Boolean,
) : SimpleRiteEffect() {
    override val runInterval get() = 5

    open fun updateBlock(
        level: Level,
        pos: BlockPos,
        ritual: ActiveRite,
        currentRadius: Int,
        maxRadius: Float,
    ) {}

    abstract fun shouldApply(level: Level, pos: BlockPos, currentRadius: Int, rite: ActiveRite): Boolean

    open fun done(world: Level, pos: BlockPos, ticks: Int, fullyExpanded: Boolean): Boolean {
        return fullyExpanded
    }

    override fun update(
        level: Level,
        pos: BlockPos,
        ticks: Int,
        ritual: ActiveRite,
        context: Unit,
    ): RiteStep.Result {
        if (ticks < 15) {
            return RiteStep.Result.Ongoing
        }

        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5f, level.randomPitch)

        if (blackMagic) {
            WitcheryResurrected.BLACK_MAGIC_PERFORMED_EVENT.accept(ritual.getActivePlayer(level), EventArgs.EMPTY)
        }

        return RiteStep.Result.Upkeep
    }

    override fun upkeep(
        level: Level,
        pos: BlockPos,
        ticks: Int,
        ritual: ActiveRite,
        context: Unit
    ): RiteStep.UpkeepResult {
        val stage = (ticks / runInterval) + 1

        val maxRadius = (maxRadius + ritual.covenSize * 2).toFloat()

        if (
            stage <= maxRadius &&
            !applyCircle(
                level,
                pos,
                ritual,
                stage,
                maxRadius,
                height,
            )
        ) {
            return RiteStep.UpkeepResult.Abort
        }

        return if (stage > 250 || done(level, pos, ticks, stage >= maxRadius)) {
            RiteStep.UpkeepResult.Complete
        } else {
            RiteStep.UpkeepResult.Ongoing
        }
    }

    private fun applyCircle(
        world: Level,
        pos: BlockPos,
        rite: ActiveRite,
        radius: Int,
        maxRadius: Float,
        height: Int,
    ): Boolean {
        if (!shouldApply(world, pos, radius, rite)) {
            return false
        }

        CircleUtils.hollow(radius) { x, z ->
            updateBlock(world, pos.offset(x, 0, z), rite, height, radius, maxRadius)
        }

        return true
    }

    private fun updateBlock(
        world: Level,
        pos: BlockPos,
        ritual: ActiveRite,
        height: Int,
        currentRadius: Int,
        maxRadius: Float,
    ) {
        val particle = if (blackMagic) {
            ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0)
        } else {
            ParticleTypes.EFFECT
        }

        for (i in 0 until height) {
            if (!world.isAir(pos.above(i)) && world.isAir(pos.above(i + 1))) {
                world.addNewParticles(particle, pos.x + 0.5, pos.y + i + 1.0, pos.z + 0.5)
                updateBlock(world, pos.above(i), ritual, currentRadius, maxRadius)
                break
            }

            if (i > 0 && !world.isAir(pos.below(i)) && world.isAir(pos.below(i - 1))) {
                world.addNewParticles(particle, pos.x + 0.5, pos.y - i + 1.0, pos.z + 0.5)
                updateBlock(world, pos.below(i), ritual, currentRadius, maxRadius)
                break
            }
        }
    }

    companion object {
        fun <O : RiteEffectExpandingEffect> commonFields(instance: RecordCodecBuilder.Instance<O>): Products.P2<RecordCodecBuilder.Mu<O>, Int, Int> = instance.group(
            Codec.INT.fieldOf("radius").forGetter(RiteEffectExpandingEffect::maxRadius),
            Codec.INT.optionalFieldOf("height", 15).forGetter(RiteEffectExpandingEffect::height),
        )
    }
}

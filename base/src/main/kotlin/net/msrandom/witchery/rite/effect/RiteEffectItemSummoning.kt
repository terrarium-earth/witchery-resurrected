package net.msrandom.witchery.rite.effect

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.util.Unit
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.rite.sacrifice.SummonedItemAction
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.randomPitch
import kotlin.math.max
import kotlin.math.min

class RiteEffectItemSummoning(
    private val stack: ItemStack,
    private val actions: List<SummonedItemAction>,
    private val particles: ParticleOptions,
    private val particleOffset: Double,
    private val position: Double,
    private val motion: Double,
) : SimpleRiteEffect() {
    override val type
        get() = WitcheryRiteEffectTypes.itemSummoning

    override fun update(
        level: Level,
        pos: BlockPos,
        ticks: Int,
        ritual: ActiveRite,
        context: Unit,
    ): RiteStep.Result {
        var failed = 0
        val newStack = stack.copy()

        for (action in actions) {
            if (!action(newStack, level, pos, ritual)) {
                ++failed
            }
        }

        if (actions.isNotEmpty() && failed == actions.size) {
            return RiteStep.Result.Abort
        }

        val entity = ItemEntity(level, pos.x + 0.5, pos.y + position, pos.z + 0.5, newStack)
        entity.setDeltaMovement(entity.deltaMovement.x, motion, entity.deltaMovement.z)
        level.addFreshEntity(entity)

        entity.level().playSound(
            null,
            entity.blockPosition(),
            SoundEvents.FIRE_EXTINGUISH,
            SoundSource.PLAYERS,
            0.5f,
            level.randomPitch,
        )

        level.addNewParticles(
            particles,
            pos.x + 0.5,
            pos.y.toDouble(),
            pos.z + 0.5,
            0.0,
            min(Mth.ceil(max(particleOffset, 1.0) * 20.0), 300),
            particleOffset,
            particleOffset,
        )

        return RiteStep.Result.Complete
    }

    companion object {
        val CODEC: MapCodec<RiteEffectItemSummoning> = RecordCodecBuilder.mapCodec {
            it.group(
                ItemStack.CODEC.fieldOf("stack").forGetter(RiteEffectItemSummoning::stack),
                SummonedItemAction.CODEC.listOf().optionalFieldOf("actions", emptyList()).forGetter(RiteEffectItemSummoning::actions),
                ParticleTypes.CODEC.optionalFieldOf("particles", ParticleTypes.EFFECT).forGetter(RiteEffectItemSummoning::particles),
                Codec.DOUBLE.optionalFieldOf("particle_offset", 0.5).forGetter(RiteEffectItemSummoning::particleOffset),
                Codec.DOUBLE.optionalFieldOf("position", 1.5).forGetter(RiteEffectItemSummoning::position),
                Codec.DOUBLE.optionalFieldOf("motion", 0.3).forGetter(RiteEffectItemSummoning::motion),
            ).apply(it, ::RiteEffectItemSummoning)
        }
    }
}

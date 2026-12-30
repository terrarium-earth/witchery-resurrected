package net.msrandom.witchery.infusions.rite

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.ExtraCodecs
import net.minecraft.util.Unit
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.block.entity.PowerSources
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.infusions.entity.InfusionsDataExtensions
import net.msrandom.witchery.infusions.infusion.Infusion
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.rite.effect.SimpleRiteEffect
import net.msrandom.witchery.rite.effect.SimpleRiteEffectType
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.randomPitch
import java.util.*

class RiteEffectInfusionRecharge(private val charges: Int, private val radius: Int, private val upkeepPowerCost: Int, private val ticksToLive: Optional<Int>) : SimpleRiteEffect() {
    override val type get() = TYPE

    override fun update(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite, context: Unit): RiteStep.Result {
        return RiteStep.Result.Upkeep
    }

    override fun upkeep(
        level: Level,
        pos: BlockPos,
        ticks: Int,
        ritual: ActiveRite,
        context: Unit,
    ): RiteStep.UpkeepResult {
        if (upkeepPowerCost > 0) {
            val powerSource = PowerSources.findClosestPowerSource(level, pos) ?: return RiteStep.UpkeepResult.Abort

            if (!powerSource.tryUse(upkeepPowerCost)) {
                return RiteStep.UpkeepResult.Abort
            }
        }

        if (ticksToLive.isPresent && (ticks / runInterval) + 1 >= ticksToLive.get()) {
            return RiteStep.UpkeepResult.Complete
        }

        val r = radius
        val bounds = AABB.encapsulatingFullBlocks(pos.offset(-r, 0, -r), pos.offset(r, 1, r))

        for (player in level.getEntitiesOfClass(Player::class.java, bounds)) {
            if (pos.distToCenterSqr(player.position()) > r * r) {
                continue
            }

            val currentCharges = InfusionsDataExtensions.INFUSION_CHARGES[player]

            val max = Infusion.MAX_CHARGES

            if (currentCharges >= max) {
                continue
            }

            InfusionsDataExtensions.INFUSION_CHARGES[player] = (currentCharges + Infusion.calculateIncrease(charges)).coerceAtMost(max)

            player.level().playSound(
                null,
                player.x,
                player.y,
                player.z,
                SoundEvents.NOTE_BLOCK_PLING.value(),
                SoundSource.PLAYERS,
                0.5f,
                player.randomPitch,
            )

            player.level()
                .addNewParticles(ParticleTypes.INSTANT_EFFECT, player.x, player.y, player.z, yOffset = 2.0)
        }

        return RiteStep.UpkeepResult.Ongoing
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<RiteEffectInfusionRecharge> = RecordCodecBuilder.mapCodec {
            it.group(
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("charges", 10).forGetter(RiteEffectInfusionRecharge::charges),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("radius", 4).forGetter(RiteEffectInfusionRecharge::radius),
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("upkeep_cost", 40).forGetter(RiteEffectInfusionRecharge::upkeepPowerCost),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("lifetime").forGetter(RiteEffectInfusionRecharge::ticksToLive),
            ).apply(it, ::RiteEffectInfusionRecharge)
        }

        @JvmField
        val TYPE = SimpleRiteEffectType(::CODEC)
    }
}

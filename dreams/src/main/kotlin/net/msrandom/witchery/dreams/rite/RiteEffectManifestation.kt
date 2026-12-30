package net.msrandom.witchery.dreams.rite

import com.mojang.serialization.Codec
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
import net.msrandom.witchery.dreams.DreamsDataExtensions
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.rite.effect.RiteEffectType
import net.msrandom.witchery.rite.effect.SimpleRiteEffect
import net.msrandom.witchery.rite.effect.SimpleRiteEffectType
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.randomPitch

class RiteEffectManifestation(private val radius: Int, private val time: Int, private val covenMemberBonus: Int) : SimpleRiteEffect() {
    override val type
        get() = TYPE

    override fun update(
        level: Level,
        pos: BlockPos,
        ticks: Int,
        ritual: ActiveRite,
        context: Unit,
    ): RiteStep.Result {
        val r = radius
        val bounds = AABB.encapsulatingFullBlocks(pos.offset(-r, 0, -r), pos.offset(r, 1, r))
        var bound = false
        val boundPlayers = level.getEntitiesOfClass(Player::class.java, bounds)

        for (player in boundPlayers) {
            if (pos.distToCenterSqr(player.position()) <= r * r) {
                player.setData(DreamsDataExtensions.MANIFESTATION_TICKS_REMAINING, time + ritual.covenSize * covenMemberBonus)
                bound = true
            }
        }

        if (!bound) {
            return RiteStep.Result.Abort
        }

        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.5f, level.randomPitch)

        level.addNewParticles(
            ParticleTypes.INSTANT_EFFECT,
            pos.x + 0.5,
            pos.y.toDouble(),
            pos.z + 0.5,
            0.0,
            20,
            3.0,
            3.0
        )

        return RiteStep.Result.Complete
    }

    companion object {
        private val CODEC: MapCodec<RiteEffectManifestation> = RecordCodecBuilder.mapCodec {
            it.group(
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("radius", 5).forGetter(RiteEffectManifestation::radius),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("time", 125).forGetter(RiteEffectManifestation::time),
                Codec.INT.optionalFieldOf("coven_member_bonus", 25).forGetter(RiteEffectManifestation::covenMemberBonus)
            ).apply(it, ::RiteEffectManifestation)
        }

        val TYPE = SimpleRiteEffectType(::CODEC)
    }
}

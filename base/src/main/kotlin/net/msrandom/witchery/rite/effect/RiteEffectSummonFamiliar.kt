package net.msrandom.witchery.rite.effect

import com.mojang.serialization.MapCodec
import net.minecraft.world.entity.player.Player
import net.minecraft.sounds.SoundEvents
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundSource
import net.minecraft.world.phys.AABB
import net.minecraft.core.BlockPos
import net.minecraft.util.ExtraCodecs
import net.minecraft.util.Unit
import net.minecraft.world.level.Level
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.entity.familiar.boundFamiliar
import net.msrandom.witchery.entity.familiar.getBoundFamiliarEntityById
import net.msrandom.witchery.entity.familiar.summonFamiliar
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.util.TeleportationUtil
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.randomPitch

class RiteEffectSummonFamiliar(private val radius: Int) : SimpleRiteEffect() {
    companion object {
        @JvmField
        val CODEC: MapCodec<RiteEffectSummonFamiliar> = ExtraCodecs.NON_NEGATIVE_INT
            .optionalFieldOf("radius", 7)
            .xmap(::RiteEffectSummonFamiliar, RiteEffectSummonFamiliar::radius)

        @JvmField
        val TYPE = SimpleRiteEffectType(::CODEC)
    }

    override val type get() = WitcheryRiteEffectTypes.familiarSummoning

    override fun update(world: Level, position: BlockPos, ticks: Int, ritual: ActiveRite, context: Unit): RiteStep.Result {
        val r = radius
        val bounds = AABB.encapsulatingFullBlocks(position.offset(-r, 0, -r), position.offset(r, 1, r))
        var bound = false
        val boundPlayers = world.getEntitiesOfClass(Player::class.java, bounds)

        for (player in boundPlayers) {
            val familiar = player.boundFamiliar ?: continue

            val entity = getBoundFamiliarEntityById(player, familiar.id)

            if (entity != null) {
                TeleportationUtil.teleport(player.x, player.y, player.z, player.level().dimension(), entity)
            } else {
                if (player.summonFamiliar(familiar, position.x + 0.5, position.y + 0.001, position.z + 0.5) == null) {
                    continue
                }

                world.addNewParticles(
                    ParticleTypes.INSTANT_EFFECT,
                    position.x + 0.5,
                    position.y + 0.001,
                    position.z + 0.5,
                    0.0,
                    20,
                    1.0,
                    1.0
                )
            }

            bound = true
        }
        if (!bound) {
            return RiteStep.Result.Abort
        }

        world.playSound(null, position, SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.5f, world.randomPitch)
        world.addNewParticles(
            ParticleTypes.INSTANT_EFFECT,
            position.x + 0.5,
            position.y.toDouble(),
            position.z + 0.5,
            0.0,
            20,
            1.0,
            2.0
        )

        return RiteStep.Result.Complete
    }
}

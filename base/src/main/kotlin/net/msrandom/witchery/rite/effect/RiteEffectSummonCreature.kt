package net.msrandom.witchery.rite.effect

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.ChatFormatting
import net.minecraft.advancements.CriteriaTriggers
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.ExtraCodecs
import net.minecraft.util.Unit
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.TamableAnimal
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.util.CircleUtils
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.sendOverlayMessage

class RiteEffectSummonCreature(
    private val creatureToSummon: EntityType<*>,
    private val tame: Boolean,
    private val persistent: Boolean,
    private val covenSize: Int,
) : SimpleRiteEffect() {
    override val type get() = WitcheryRiteEffectTypes.entitySummoning

    private fun obstructed(level: Level, pos: BlockPos): Boolean {
        val state = level.getBlockState(pos)

        if (state.isSolid) {
            return true
        }

        var y = pos.above()

        while (y.y <= pos.y + 3) {
            var obstructed = false

            CircleUtils.filled(4) { x, z ->
                if (x == 0 && z == 0) {
                    return@filled
                }

                val p: BlockPos = y.offset(x, 0, z)
                val state = level.getBlockState(p)
                if (state.isSolid) {
                    obstructed = true
                }
            }

            if (obstructed) {
                return true
            }

            y = y.above()
        }

        return false
    }

    override fun update(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite, context: Unit): RiteStep.Result {
        val initiatingPlayer = ritual.findInitiatingPlayer(level)

        if (obstructed(level, pos)) {
            level.playSound(null, pos, WitcherySounds.GENERIC_FAILURE.value(), SoundSource.PLAYERS, 0.5f, level.randomPitch)
            level.addNewParticles(ParticleTypes.LARGE_SMOKE, pos.x + 0.5, pos.y.toDouble(), pos.z + 0.5, xOffset = 0.5, yOffset = 2.0)
            sendError("circle_center_unclear", initiatingPlayer)
            return RiteStep.Result.Abort
        }

        val entity = creatureToSummon.create(level) ?: return RiteStep.Result.Abort

        if (ritual.covenSize < covenSize) {
            level.playSound(null, pos, WitcherySounds.GENERIC_FAILURE.value(), SoundSource.BLOCKS, 0.5f, level.randomPitch)
            initiatingPlayer?.sendOverlayMessage(translatedError("weak_coven").withStyle(ChatFormatting.RED))
            return RiteStep.Result.Abort
        }

        if (tame) {
            val tameable: TamableAnimal = entity as TamableAnimal
            tameable.ownerUUID = ritual.initiatingPlayerId
            tameable.setTame(true, true)
        }
        if (persistent) {
            (entity as Mob).setPersistenceRequired()
        }
        entity.moveTo(pos.x + 0.5, pos.y + 1.0, pos.z + 0.5, 1.0f, 0.0f)
        level.addFreshEntity(entity)

        if (initiatingPlayer != null) {
            CriteriaTriggers.SUMMONED_ENTITY.trigger(initiatingPlayer as ServerPlayer, entity)
        }

        if (entity is Mob) {
            entity.finalizeSpawn(level as ServerLevelAccessor, level.getCurrentDifficultyAt(entity.blockPosition()), MobSpawnType.TRIGGERED, null)
        }
        entity.level().playSound(null, entity.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.5f, entity.randomPitch)
        level.addNewParticles(ParticleTypes.PORTAL, entity.x, entity.y, entity.z, xOffset = 0.5)
        return RiteStep.Result.Complete
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<RiteEffectSummonCreature> = RecordCodecBuilder.mapCodec {
            it.group(
                BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("entity").forGetter(RiteEffectSummonCreature::creatureToSummon),
                Codec.BOOL.optionalFieldOf("tame", false).forGetter(RiteEffectSummonCreature::tame),
                Codec.BOOL.optionalFieldOf("persistent", false).forGetter(RiteEffectSummonCreature::persistent),
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("coven_size", 0).forGetter(RiteEffectSummonCreature::covenSize),
            ).apply(it, ::RiteEffectSummonCreature)
        }
    }
}

package net.msrandom.witchery.covens.rite

import net.msrandom.witchery.covens.WitcheryCovens
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.resources.RegistryFixedCodec
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundSource
import net.minecraft.util.ExtraCodecs
import net.minecraft.util.Unit
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.animal.FrogVariant
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.levelgen.Heightmap
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.entity.PoisonFrog.setPoisonTimer
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.rite.effect.SimpleRiteEffect
import net.msrandom.witchery.rite.effect.SimpleRiteEffectType
import net.msrandom.witchery.rite.effect.SkyWrathRiteEffect.Companion.spawnBolt
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.isAir
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.sendOverlayMessage
import java.util.*

class RiteEffectRainingFrogs(
    private val minRadius: Int,
    private val maxRadius: Int,
    private val frogs: Int,
    private val frogVariant: Optional<Holder<FrogVariant?>?>
) : SimpleRiteEffect() {
    override val type
        get() = TYPE

    override val runInterval: Int
        get() = 30

    override fun update(
        level: Level,
        pos: BlockPos,
        ticks: Int,
        ritual: ActiveRite,
        context: Unit
    ): RiteStep.Result {
        if (ritual.covenSize < 1) {
            val player = ritual.findInitiatingPlayer(level)

            level.playSound(
                null,
                pos,
                WitcherySounds.GENERIC_FAILURE.value(),
                SoundSource.BLOCKS,
                0.5f,
                level.randomPitch
            )

            player?.sendOverlayMessage("rite.${WitcheryCovens.MOD_ID}.weak_coven".asTranslated.withStyle(ChatFormatting.RED))

            return RiteStep.Result.Abort
        }

        when (ticks / runInterval) {
            0, 1, 2 -> {
                this.spawnBolt(level, pos)
                return RiteStep.Result.Ongoing
            }

            3 -> {
                if (level is ServerLevel && !level.isRaining) {
                    val i = (level.random.nextInt(600) + 300) * 20
                    level.setWeatherParameters(0, i, true, level.isThundering)
                }
                this.spawnBolt(level, pos)
                return RiteStep.Result.Ongoing
            }

            else -> {
                return RiteStep.Result.Upkeep
            }
        }
    }

    override fun upkeep(
        level: Level,
        pos: BlockPos,
        ticks: Int,
        ritual: ActiveRite,
        context: Unit
    ): RiteStep.UpkeepResult {
        val stage = ticks / runInterval + 1
        val activeRadius = maxRadius - minRadius

        repeat(level.random.nextInt(frogs) + 8) {
            var dx = level.random.nextInt(activeRadius * 2 + 1)
            if (dx > activeRadius) {
                dx += minRadius * 2
            }

            var dz = level.random.nextInt(activeRadius * 2 + 1)
            if (dz > activeRadius) {
                dz += minRadius * 2
            }

            val heightmapPos = level.getHeightmapPos(
                Heightmap.Types.MOTION_BLOCKING,
                level.getHeightmapPos(
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    pos.offset(dx - maxRadius, 0, dz - maxRadius)
                )
            )

            if (!level.isAir(heightmapPos)) {
                return@repeat
            }

            val frog = EntityType.FROG.create(level)!!

            frog.moveTo(
                heightmapPos.x + 0.5,
                (heightmapPos.y + 8 + level.random.nextInt(7)).toDouble(),
                heightmapPos.z + 0.5,
                0.0f,
                0.0f
            )

            frog.setPoisonTimer(30)

            frog.finalizeSpawn(
                level as ServerLevelAccessor,
                level.getCurrentDifficultyAt(heightmapPos),
                MobSpawnType.TRIGGERED,
                null
            )

            frogVariant.ifPresent(frog::setVariant)

            level.addFreshEntity(frog)
        }

        return if (stage < 195) {
            RiteStep.UpkeepResult.Ongoing
        } else {
            RiteStep.UpkeepResult.Complete
        }
    }

    private fun spawnBolt(world: Level, pos: BlockPos) {
        spawnBolt(world, pos, maxRadius, minRadius)
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<RiteEffectRainingFrogs> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("min_radius", 5).forGetter(RiteEffectRainingFrogs::minRadius),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("max_radius", 16).forGetter(RiteEffectRainingFrogs::maxRadius),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("frogs", 16).forGetter(RiteEffectRainingFrogs::frogs),
                RegistryFixedCodec.create(Registries.FROG_VARIANT).optionalFieldOf("variant").forGetter(RiteEffectRainingFrogs::frogVariant)
            ).apply(instance, ::RiteEffectRainingFrogs)
        }

        val TYPE = SimpleRiteEffectType(::CODEC)
    }
}

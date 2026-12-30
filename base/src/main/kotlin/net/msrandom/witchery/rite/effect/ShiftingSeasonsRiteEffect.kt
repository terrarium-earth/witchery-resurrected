package net.msrandom.witchery.rite.effect

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.core.QuartPos
import net.minecraft.core.SectionPos
import net.minecraft.core.Vec3i
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.tags.BiomeTags
import net.minecraft.util.Unit
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.chunk.ChunkAccess
import net.minecraft.world.level.levelgen.Heightmap
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.rite.sacrifice.ItemReferenceIdentifier
import net.msrandom.witchery.rite.sacrifice.ItemRiteSacrifice
import net.msrandom.witchery.util.CircleUtils
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.isOf
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.sendOverlayMessage
import net.msrandom.witchery.util.checkPermissions
import net.msrandom.witchery.util.checkPlayerPermissions
import net.neoforged.neoforge.common.Tags

class ShiftingSeasonsRiteEffect(
    private val radius: Int,
    private val biome: ItemReferenceIdentifier,
) : SimpleRiteEffect() {
    override val type
        get() = WitcheryRiteEffectTypes.shiftingSeasons

    override fun update(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite, context: Unit): RiteStep.Result {
        val player = ritual.findInitiatingPlayer(level)

        // TODO blacklist end & nether biomes too
        if (level.dimension() == Level.END || level.dimension() == Level.NETHER) {
            level.playSound(
                null,
                pos,
                WitcherySounds.GENERIC_FAILURE.value(),
                SoundSource.BLOCKS,
                0.5f,
                level.randomPitch
            )
            player?.sendOverlayMessage(translatedError("invalid_dimension").withStyle(ChatFormatting.RED))
            return RiteStep.Result.Abort
        }

        // TODO Move rite to covens module
        if (ritual.covenSize < 4) {
            level.playSound(
                null,
                pos,
                WitcherySounds.GENERIC_FAILURE.value(),
                SoundSource.BLOCKS,
                0.5f,
                level.randomPitch
            )
            player?.sendOverlayMessage(translatedError("weak_coven").withStyle(ChatFormatting.RED))
            return RiteStep.Result.Abort
        }

        val biome = ritual
            .getContext(ItemRiteSacrifice.Type)
            ?.sacrificedItems
            ?.get(this@ShiftingSeasonsRiteEffect.biome)
            ?.stack
            ?.get(WitcheryComponents.biome)

        // Abort before moving to upkeep so the ingredients get refunded
        if (biome == null) {
            level.playSound(null, pos, WitcherySounds.GENERIC_FAILURE.value(), SoundSource.BLOCKS, 0.5f, level.randomPitch)
            player?.sendOverlayMessage("rite.${WitcheryResurrected.MOD_ID}.no_biome_note".asTranslated.withStyle(ChatFormatting.RED))
            return RiteStep.Result.Abort
        }

        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5f, level.randomPitch)

        return RiteStep.Result.Upkeep
    }

    override fun upkeep(
        level: Level,
        pos: BlockPos,
        ticks: Int,
        ritual: ActiveRite,
        context: Unit,
    ): RiteStep.UpkeepResult {
        val caster = ritual.findInitiatingPlayer(level)
        val stage = (ticks / runInterval) + 1

        if (stage < 5) {
            level.addNewParticles(
                ParticleTypes.INSTANT_EFFECT,
                pos.x + 0.5,
                pos.y + 1.0,
                pos.z + 0.5,
                count = stage * 40,
                xOffset = stage * 2.0,
                yOffset = stage * 1.1,
            )

            return RiteStep.UpkeepResult.Ongoing
        }

        val biome = ritual
            .getContext(ItemRiteSacrifice.Type)!!
            .sacrificedItems
            .getValue(this@ShiftingSeasonsRiteEffect.biome)
            .stack
            .get(WitcheryComponents.biome)!!

        level.addNewParticles(
            ParticleTypes.EXPLOSION_EMITTER,
            pos.x + 0.5,
            pos.y + 1.0,
            pos.z + 0.5,
            count = 200,
            xOffset = 10.0,
            yOffset = 7.5,
        )

        val weather = when {
            biome.`is`(Tags.Biomes.IS_SNOWY) -> WeatherChange.RAIN
            biome.`is`(Tags.Biomes.IS_SANDY) -> WeatherChange.SUN
            biome.`is`(BiomeTags.IS_OCEAN) -> WeatherChange.THUNDER
            else -> null
        }

        val maxRadius: Int = this.radius * (ritual.covenSize - 3)
        val height = ((ritual.covenSize + 1) * (level.height / 7f)).toInt()

        updateBiome(level as ServerLevel, pos, maxRadius, height, biome, caster, true)

        val time = (300 + level.random.nextInt(600)) * 20
        when (weather) {
            WeatherChange.SUN -> {
                if (level.isRaining || level.isThundering) {
                    level.resetWeatherCycle()
                }
            }

            WeatherChange.RAIN -> {
                if (!level.isRaining && !level.isThundering) {
                    level.setWeatherParameters(0, time, true, false)

                }
            }

            WeatherChange.THUNDER -> {
                if (!level.isThundering) {
                    level.setWeatherParameters(0, time, true, true)
                }
            }

            null -> {}
        }

        return RiteStep.UpkeepResult.Ongoing
    }

    enum class WeatherChange {
        SUN,
        RAIN,
        THUNDER
    }

    companion object {
        val CODEC: MapCodec<ShiftingSeasonsRiteEffect> = RecordCodecBuilder.mapCodec {
            it.group(
                Codec.INT.optionalFieldOf("radius", 16).forGetter(ShiftingSeasonsRiteEffect::radius),
                ItemReferenceIdentifier.CODEC.fieldOf("biome").forGetter(ShiftingSeasonsRiteEffect::biome),
            ).apply(it, ::ShiftingSeasonsRiteEffect)
        }

        @JvmStatic
        fun updateBiome(
            level: ServerLevel,
            pos: BlockPos,
            radius: Int,
            height: Int,
            biome: Holder<Biome>,
            caster: Entity?,
            playerInitiated: Boolean,
        ) {
            val height = QuartPos.fromBlock(height)
            val affectedQuarts = hashSetOf<Vec3i>()

            CircleUtils.filled(radius) { x, z ->
                val affectedPos = pos.offset(x, 0, z)
                if (!level.checkPermissions(caster, affectedPos, playerInitiated)) {
                    return@filled
                }

                val quartX = QuartPos.fromBlock(pos.x + x)
                val quartY = QuartPos.fromBlock(pos.y)
                val quartZ = QuartPos.fromBlock(pos.z + z)

                repeat(height) {
                    affectedQuarts.add(
                        Vec3i(
                            quartX,
                            quartY + it,
                            quartZ,
                        )
                    )

                    if (it != 0) {
                        affectedQuarts.add(
                            Vec3i(
                                quartX,
                                quartY - it,
                                quartZ,
                            )
                        )
                    }
                }

                if (biome.value().modifiedClimateSettings.downfall == 0.0f) {
                    val topPos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos.offset(x, 0, z))
                    if (level.getBlockState(topPos).isOf(Blocks.SNOW) && level.checkPermissions(caster, topPos, playerInitiated)) {
                        level.removeBlock(topPos, false)
                    }
                }
            }

            val affectedChunkQuarts = affectedQuarts.groupBy {
                ChunkPos(
                    SectionPos.blockToSectionCoord(QuartPos.toBlock(it.x)),
                    SectionPos.blockToSectionCoord(QuartPos.toBlock(it.z)),
                )
            }

            val modifiedChunks = mutableListOf<ChunkAccess>()

            val chunkSource = level.chunkSource

            for ((chunkPos, quartPositions) in affectedChunkQuarts) {
                val chunk = level.getChunk(chunkPos.x, chunkPos.z)

                // TODO (release) Mixin into ChunkSkyLightSources to make it so some biomes (deep dark) don't propagate light
                chunk.fillBiomesFromNoise({ x, y, z, _ ->
                    if (Vec3i(x, y, z) in quartPositions) {
                        biome
                    } else {
                        chunk.getNoiseBiome(x, y, z)
                    }
                }, chunkSource.randomState().sampler())

                chunk.isUnsaved = true

                modifiedChunks.add(chunk)
            }

            chunkSource.chunkMap.resendBiomesForChunks(modifiedChunks)
        }
    }
}

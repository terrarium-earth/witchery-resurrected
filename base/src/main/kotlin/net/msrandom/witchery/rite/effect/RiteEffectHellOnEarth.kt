package net.msrandom.witchery.rite.effect

import com.mojang.datafixers.util.Pair
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.advancements.critereon.LocationPredicate
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.core.QuartPos
import net.minecraft.core.Registry
import net.minecraft.core.Vec3i
import net.minecraft.core.particles.ColorParticleOption
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.tags.BlockTags
import net.minecraft.util.Unit
import net.minecraft.util.random.SimpleWeightedRandomList
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.biome.Biomes
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.chunk.ChunkAccess
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator
import net.minecraft.world.level.levelgen.SurfaceRules
import net.minecraft.world.level.levelgen.WorldGenerationContext
import net.minecraft.world.level.levelgen.blending.Blender
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider
import net.msrandom.events.EventArgs
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.block.entity.MAX_COVEN_SIZE
import net.msrandom.witchery.block.entity.PowerSources
import net.msrandom.witchery.config.WitcheryConfigOptions
import net.msrandom.witchery.entity.familiar.hasFamiliarPower
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.tags.FamiliarTags
import net.msrandom.witchery.util.*
import net.msrandom.witchery.util.div
import kotlin.jvm.optionals.getOrNull

class RiteEffectHellOnEarth(
    private val maxRadius: Int,
    private val height: Int,
    private val upkeepCost: Int,
    private val postReplacements: List<Pair<LocationPredicate, BlockStateProvider>>,
    private val entities: SimpleWeightedRandomList<EntityType<*>>,
) : SimpleRiteEffect() {
    override val type
        get() = WitcheryRiteEffectTypes.earthHellCurse

    override val runInterval get() = 5

    private val particle = ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0)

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

        WitcheryResurrected.BLACK_MAGIC_PERFORMED_EVENT.accept(ritual.getActivePlayer(level), EventArgs.EMPTY)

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

        val biomes = level.registryAccess().registryOrThrow(Registries.BIOME)
        val netherWastes = biomes.getHolder(Biomes.NETHER_WASTES).getOrNull()
        val nether = (level as ServerLevel).server.getLevel(Level.NETHER)

        if (nether == null && netherWastes == null) {
            return RiteStep.UpkeepResult.Abort
        }

        val biomeResolver = { pos: Vec3i ->
            if (nether == null) {
                netherWastes!!
            } else {
                val netherScale = (level.dimensionType().coordinateScale() / nether.dimensionType().coordinateScale()) * 4
                val height = ((pos.y * 4.0) - level.minBuildHeight) / level.height

                val netherPos = BlockPos.containing(
                    pos.x * netherScale,
                    nether.minBuildHeight + nether.height * height,
                    pos.z * netherScale,
                )

                nether.getBiome(netherPos)
            }
        }

        if (stage <= maxRadius) {
            applyCircle(
                level,
                pos,
                ritual,
                stage,
                maxRadius,
                nether?.chunkSource?.generator as? NoiseBasedChunkGenerator,
                biomes,
                biomeResolver,
            )
        }

        return if (stage > 250 || done(level, pos, ticks, stage >= maxRadius)) {
            RiteStep.UpkeepResult.Complete
        } else {
            RiteStep.UpkeepResult.Ongoing
        }
    }

    private fun applyCircle(
        level: Level,
        pos: BlockPos,
        rite: ActiveRite,
        radius: Int,
        maxRadius: Float,
        generator: NoiseBasedChunkGenerator?,
        biomeRegistry: Registry<Biome>,
        biomeResolver: (Vec3i) -> Holder<Biome>,
    ) {
        val positions = hashSetOf<Vec3i>()

        val quartPos = pos.div(4)

        CircleUtils.hollow(QuartPos.fromBlock(radius)) { x, z ->
            handleQuartPos(level, quartPos.offset(x, 0, z), rite, radius, maxRadius, positions)
        }

        val chunkPositions = hashMapOf<ChunkPos, MutableMap<Vec3i, Holder<Biome>>>()

        for (quartPos in positions) {
            val blockPos = BlockPos(quartPos.multiply(4))

            if (!level.checkPlayerPermissions(rite.findInitiatingPlayer(level), blockPos)) {
                continue
            }

            val chunkPos = ChunkPos(quartPos.x / 4, quartPos.z / 4)

            val biomes = chunkPositions.computeIfAbsent(chunkPos) { hashMapOf() }

            biomes[quartPos] = biomeResolver(quartPos)
        }

        val chunkSource = (level as ServerLevel).chunkSource
        val randomState = chunkSource.randomState()
        val modifiedChunks = mutableListOf<ChunkAccess>()

        val curseMastery = rite.hasCurseMastery(level)

        for ((chunkPos, value) in chunkPositions) {
            val chunk = level.getChunk(chunkPos.x, chunkPos.z)

            chunk.fillBiomesFromNoise({ x, y, z, _ ->
                for (i in 0..3) {
                    value[Vec3i(x, y - i, z)]?.let {
                        return@fillBiomesFromNoise it
                    }
                }

                chunk.getNoiseBiome(x, y, z)
            }, randomState.sampler())

            chunk.isUnsaved = true
            modifiedChunks.add(chunk)

            val surfaceContext = generator?.let {
                val noiseChunk = chunk.getOrCreateNoiseChunk {
                    generator.createNoiseChunk(it, level.structureManager(), Blender.empty(), randomState)
                }

                SurfaceRules.Context(
                    randomState.surfaceSystem(),
                    randomState,
                    chunk,
                    noiseChunk,
                    level::getBiome,
                    biomeRegistry,
                    WorldGenerationContext(generator, level),
                )
            }

            val surfaceRule = generator?.generatorSettings()?.value()?.surfaceRule()?.apply(surfaceContext)

            for ((quartPos, _) in value) {
                val start = BlockPos(quartPos.multiply(4))
                val end = start.offset(3, 0, 3)

                for (pos in start..end) {
                    surfaceContext?.updateXZ(pos.x, pos.z)

                    for (dy in 0..<4) {
                        surfaceContext?.updateY(0, 3, Int.MIN_VALUE, pos.x, pos.y + dy, pos.z)

                        updatePos(
                            level,
                            pos.above(dy),
                            surfaceRule,
                            curseMastery,
                            rite.findInitiatingPlayer(level),
                        )
                    }
                }
            }
        }

        chunkSource.chunkMap.resendBiomesForChunks(modifiedChunks)
    }

    private fun handleQuartPos(
        world: Level,
        quartPos: Vec3i,
        ritual: ActiveRite,
        currentRadius: Int,
        maxRadius: Float,
        quartPositions: MutableSet<Vec3i>,
    ) {
        val positions = mutableListOf<BlockPos>()

        val start = BlockPos(quartPos.multiply(4))
        val end = start.offset(3, 3, 3)

        for (pos in start..end) {
            for (i in 0..<height) {
                if (!world.isAir(pos.above(i)) && world.isAir(pos.above(i + 1))) {
                    positions.add(pos)
                    break
                }

                if (i > 0 && !world.isAir(pos.below(i)) && world.isAir(pos.below(i - 1))) {
                    positions.add(pos)
                    break
                }
            }
        }

        for (pos in positions) {
            val covenFactor = ritual.covenSize / MAX_COVEN_SIZE.toFloat()
            val distanceFactor = 1 - (currentRadius / maxRadius)
            val chance = ((1 - MINIMUM_CHANCE) * covenFactor * distanceFactor) + MINIMUM_CHANCE

            if (world.random.nextFloat() < chance) {
                continue
            }

            quartPositions.add(pos.div(4))
        }
    }

    fun done(level: Level, pos: BlockPos, ticks: Int, fullyExpanded: Boolean): Boolean {
        if (!fullyExpanded || ticks % 40L != 0L) {
            return false
        }

        val powerSource = PowerSources.findClosestPowerSource(level, pos) ?: return true

        if (!powerSource.tryUse(upkeepCost)) {
            return true
        }

        val entityType = entities.getRandomValue(level.random).getOrNull() ?: return true

        val entity = entityType.create(level)!!

        if (entity is Mob) {
            entity.finalizeSpawn(
                level as ServerLevelAccessor,
                level.getCurrentDifficultyAt(entity.blockPosition()),
                MobSpawnType.TRIGGERED,
                null
            )
        }

        entity.moveTo(pos.x + 0.5, pos.y + 2.0, pos.z + 0.5, 0.0f, 0.0f)
        level.addFreshEntity(entity)

        level.playSound(
            null,
            pos.x + 0.5,
            pos.y + 2.0,
            pos.z + 0.5,
            SoundEvents.BLAZE_DEATH,
            entity.soundSource,
            0.5f,
            level.randomPitch
        )

        level.addNewParticles(ParticleTypes.EXPLOSION, pos.x + 0.5, pos.y + 2.0, pos.z + 0.5, yOffset = 2.0)

        return false
    }

    private fun replace(level: ServerLevel, pos: BlockPos, actor: Player?): Boolean {
        if (!level.checkPlayerPermissions(actor, pos)) {
            return false
        }

        for ((predicate, state) in postReplacements) {
            if (predicate.matches(level, pos.x + 0.5, pos.y + 0.5, pos.z + 0.5)) {
                level.setBlockAndUpdate(pos, state.getState(level.random, pos))
                return true
            }
        }

        return false
    }

    private fun floodFillReplacements(level: ServerLevel, pos: BlockPos, seen: MutableSet<BlockPos>, actor: Player?): Boolean {
        if (!seen.add(pos)) {
            return false
        }

        if (!replace(level, pos, actor)) {
            return false
        }

        var changed = false

        if (floodFillReplacements(level, pos.north(), seen, actor)) {
            changed = true
        }

        if (floodFillReplacements(level, pos.south(), seen, actor)) {
            changed = true
        }

        if (floodFillReplacements(level, pos.below(), seen, actor)) {
            changed = true
        }

        if (floodFillReplacements(level, pos.above(), seen, actor)) {
            changed = true
        }

        if (floodFillReplacements(level, pos.east(), seen, actor)) {
            changed = true
        }

        if (floodFillReplacements(level, pos.west(), seen, actor)) {
            changed = true
        }

        return changed
    }

    fun updatePos(
        level: ServerLevel,
        pos: BlockPos,
        surfaceRule: SurfaceRules.SurfaceRule?,
        curseMastery: Boolean,
        actor: Player?,
    ) {
        if (floodFillReplacements(level, pos, hashSetOf(), actor)) {
            level.addNewParticles(particle, pos.x + 0.5, pos.y + 0.5, pos.z + 0.5)
            return
        }

        if (floodFillReplacements(level, pos.above(), hashSetOf(), actor)) {
            level.addNewParticles(particle, pos.x + 0.5, pos.y + 1.5, pos.z + 0.5)
            return
        }

        if (level.isAir(pos) || !level.isAir(pos.above())) {
            return
        }

        level.addNewParticles(particle, pos.x + 0.5, pos.y + 1.0, pos.z + 0.5)

        val state = level.getBlockState(pos)
        val stateBelow = level.getBlockState(pos.below())

        if ((state.canBeReplaced() || RiteEffectBlight.isBlightTarget(state)) && level.checkPlayerPermissions(actor, pos)) {
            if (WitcheryConfigOptions.allowHellOnEarthFires && curseMastery) {
                level.setBlockAndUpdate(pos, Blocks.FIRE.defaultBlockState())
            }

            convert(level, pos.below(), stateBelow, surfaceRule, actor)
        } else if (state.isSolid) {
            convert(level, pos, state, surfaceRule, actor)
        } else if (stateBelow.isSolid) {
            convert(level, pos.below(), stateBelow, surfaceRule, actor)
        }
    }

    private fun convert(
        level: Level,
        pos: BlockPos,
        state: BlockState,
        surfaceRule: SurfaceRules.SurfaceRule?,
        actor: Player?,
    ) {
        if (!level.checkPlayerPermissions(actor, pos)) {
            return
        }

        if (!state.`is`(BlockTags.DIRT) && !state.`is`(Blocks.FARMLAND) && !state.`is`(BlockTags.SAND)) {
            return
        }

        var newState = if (surfaceRule == null) {
            Blocks.NETHERRACK.defaultBlockState()
        } else {
            surfaceRule.tryApply(pos.x, pos.y, pos.z) ?: return
        }

        if (newState.`is`(Blocks.NETHERRACK) && level.random.nextFloat() < 0.07f) {
            newState = Blocks.MAGMA_BLOCK.defaultBlockState()
        }

        level.setBlockAndUpdate(pos, newState)
    }

    companion object {
        private const val MINIMUM_CHANCE = 0.1f

        val CODEC: MapCodec<RiteEffectHellOnEarth> = RecordCodecBuilder.mapCodec {
            it.group(
                Codec.INT.fieldOf("radius").forGetter(RiteEffectHellOnEarth::maxRadius),
                Codec.INT.optionalFieldOf("height", 15).forGetter(RiteEffectHellOnEarth::height),
                Codec.INT.optionalFieldOf("power", 200).forGetter(RiteEffectHellOnEarth::upkeepCost),
                Codec.mapPair(
                    LocationPredicate.CODEC.fieldOf("predicate"),
                    BlockStateProvider.CODEC.fieldOf("replacement"),
                ).codec().listOf().fieldOf("replacements").forGetter(RiteEffectHellOnEarth::postReplacements),
                SimpleWeightedRandomList.wrappedCodec(BuiltInRegistries.ENTITY_TYPE.byNameCodec()).fieldOf("entities").forGetter(RiteEffectHellOnEarth::entities),
            )
                .apply(it, ::RiteEffectHellOnEarth)
        }
    }
}

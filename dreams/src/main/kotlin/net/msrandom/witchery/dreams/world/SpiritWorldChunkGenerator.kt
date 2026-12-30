package net.msrandom.witchery.dreams.world

import com.mojang.datafixers.util.Pair
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap
import it.unimi.dsi.fastutil.objects.ObjectArraySet
import net.minecraft.core.*
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.WorldGenRegion
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.LevelHeightAccessor
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.StructureManager
import net.minecraft.world.level.biome.BiomeManager
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.chunk.ChunkAccess
import net.minecraft.world.level.chunk.ChunkGenerator
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState
import net.minecraft.world.level.chunk.status.ChunkStatus
import net.minecraft.world.level.dimension.LevelStem
import net.minecraft.world.level.levelgen.*
import net.minecraft.world.level.levelgen.blending.Blender
import net.minecraft.world.level.levelgen.structure.Structure
import net.minecraft.world.level.levelgen.structure.StructureCheckResult
import net.minecraft.world.level.levelgen.structure.StructureSet
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager
import net.msrandom.witchery.util.globalServer
import java.util.concurrent.CompletableFuture

internal class ChunkGeneratorDimensionCache {
    private val cache = mutableListOf<kotlin.Pair<ResourceKey<LevelStem>, ChunkGenerator>>()

    operator fun get(access: RegistryAccess, key: ResourceKey<LevelStem>): ChunkGenerator =
        cache.firstOrNull { it.first == key }?.second ?: run {
            val stem = access.registryOrThrow(Registries.LEVEL_STEM).getOrThrow(key)

            cache.add(key to stem.generator())

            stem.generator()
        }

    operator fun get(level: WorldGenRegion, key: ResourceKey<LevelStem>) = get(level.registryAccess(), key)
    operator fun get(key: ResourceKey<LevelStem>) = get(globalServer!!.registryAccess(), key)
}

class SpiritWorldChunkGenerator private constructor(
    private val overworldLevelStem: ResourceKey<LevelStem>,
    private val sources: List<SpiritWorldBiomeSourceTarget>,
    private val structures: HolderSet<Structure>,
    private val sourceCache: ChunkGeneratorDimensionCache,
) : NoiseBasedChunkGenerator(
    SpiritWorldBiomeSource(overworldLevelStem, sources, sourceCache),
    OverlayNoiseGeneratorSettingsHolder(
        sourceCache,
        overworldLevelStem,
        sources,
    ),
) {
    constructor(
        overworldLevelStem: ResourceKey<LevelStem>,
        sources: List<SpiritWorldBiomeSourceTarget>,
        structures: HolderSet<Structure>,
    ) : this(overworldLevelStem, sources, structures, ChunkGeneratorDimensionCache())

    override fun codec() = CODEC

    override fun validate() {}

    private fun isStructureAllowed(structure: Holder<Structure>) = structure in structures

    override fun createState(
        structureSetLookup: HolderLookup<StructureSet>,
        randomState: RandomState,
        seed: Long,
    ): ChunkGeneratorStructureState {
        val state = super.createState(structureSetLookup, randomState, seed)

        // Filter structure sets that are entirely not needed
        val possibleStructureSets = state.possibleStructureSets().filter { set ->
            set.value().structures().any {
                isStructureAllowed(it.structure())
            }
        }

        val biomeSource = getBiomeSource()

        return object : ChunkGeneratorStructureState(
            state.randomState(),
            biomeSource,
            state.levelSeed,
            state.concentricRingsSeed,
            possibleStructureSets,
        ) {
            private val placementsForStructure = Object2ObjectOpenHashMap<Structure, MutableList<StructurePlacement>>()
            private val ringPositions =
                Object2ObjectArrayMap<ConcentricRingsStructurePlacement, CompletableFuture<MutableList<ChunkPos>>>()
            private var hasGeneratedPositions = false

            private fun generatePositions() {
                val possibleBiomes = biomeSource.possibleBiomes()

                for (structureSetHolder in possibleStructureSets()) {
                    val structureSet = structureSetHolder.value()

                    var canPlace = false

                    val placement = structureSet.placement()

                    for (structureEntry in structureSet.structures()) {
                        val structureHolder = structureEntry.structure()

                        if (!isStructureAllowed(structureHolder)) {
                            continue
                        }

                        val structure = structureHolder.value()

                        if (!structure.biomes().any(possibleBiomes::contains)) {
                            continue
                        }

                        val placements = this.placementsForStructure.computeIfAbsent(structure) { mutableListOf() }
                        placements.add(placement)
                        canPlace = true
                    }

                    if (canPlace && placement is ConcentricRingsStructurePlacement) {
                        this.ringPositions[placement] = this.generateRingPositions(structureSetHolder, placement)
                    }
                }
            }

            override fun ensureStructuresGenerated() {
                if (!this.hasGeneratedPositions) {
                    this.generatePositions()
                    this.hasGeneratedPositions = true
                }
            }

            override fun getRingPositionsFor(placement: ConcentricRingsStructurePlacement): MutableList<ChunkPos>? {
                this.ensureStructuresGenerated()

                val positionFutures = this.ringPositions[placement]

                return positionFutures?.join()
            }

            override fun getPlacementsForStructure(structure: Holder<Structure>): List<StructurePlacement> {
                this.ensureStructuresGenerated()

                return this.placementsForStructure.getOrDefault(structure.value(), emptyList())
            }
        }
    }

    override fun tryGenerateStructure(
        structureSelectionEntry: StructureSet.StructureSelectionEntry,
        structureManager: StructureManager,
        registryAccess: RegistryAccess,
        random: RandomState,
        structureTemplateManager: StructureTemplateManager,
        seed: Long,
        chunk: ChunkAccess,
        chunkPos: ChunkPos,
        sectionPos: SectionPos,
    ) = isStructureAllowed(structureSelectionEntry.structure()) && super.tryGenerateStructure(
        structureSelectionEntry,
        structureManager,
        registryAccess,
        random,
        structureTemplateManager,
        seed,
        chunk,
        chunkPos,
        sectionPos,
    )

    override fun findNearestMapStructure(
        level: ServerLevel,
        wantedStructures: HolderSet<Structure>,
        pos: BlockPos,
        maxSearchRadius: Int,
        createReference: Boolean,
    ): Pair<BlockPos, Holder<Structure>>? {
        val generatorState = level.chunkSource.generatorState
        val placementScans = Object2ObjectArrayMap<StructurePlacement, MutableSet<Holder<Structure>>>()

        for (structure in wantedStructures) {
            for (placement in generatorState.getPlacementsForStructure(structure)) {
                val structures = placementScans.computeIfAbsent(placement) { ObjectArraySet() }

                structures.add(structure)
            }
        }

        if (placementScans.isEmpty()) {
            return null
        }

        var nearest: Pair<BlockPos, Holder<Structure>>? = null
        var distanceSqr = Double.MAX_VALUE
        val structureManager = level.structureManager()
        val randomSpreadEntries =
            ArrayList<MutableMap.MutableEntry<StructurePlacement, MutableSet<Holder<Structure>>>>(placementScans.size)

        for (entry in placementScans.entries) {
            val placement = entry.key

            if (placement is ConcentricRingsStructurePlacement) {
                val generating = this.findNearestGeneratedConcentricRingsStructure(
                    entry.value,
                    level,
                    structureManager,
                    pos,
                    createReference,
                    placement,
                )

                if (generating == null) {
                    continue
                }

                val structurePos = generating.getFirst()
                val newDistanceSqr = pos.distSqr(structurePos)
                if (newDistanceSqr < distanceSqr) {
                    distanceSqr = newDistanceSqr
                    nearest = generating
                }
            } else if (placement is RandomSpreadStructurePlacement) {
                randomSpreadEntries.add(entry)
            }
        }

        if (randomSpreadEntries.isEmpty()) {
            return nearest
        }

        val chunkOriginX = SectionPos.blockToSectionCoord(pos.x)
        val chunkOriginZ = SectionPos.blockToSectionCoord(pos.z)

        for (radius in 0..maxSearchRadius) {
            var foundSomething = false

            for ((placement, structures) in randomSpreadEntries) {
                val randomPlacement = placement as RandomSpreadStructurePlacement

                val structurePos = this.findNearestRandomSpreadGeneratedStructure(
                    structures,
                    level,
                    structureManager,
                    chunkOriginX,
                    chunkOriginZ,
                    radius,
                    createReference,
                    generatorState.levelSeed,
                    randomPlacement,
                )

                if (structurePos == null) {
                    continue
                }

                foundSomething = true
                val newDistanceSqr = pos.distSqr(structurePos.getFirst())
                if (newDistanceSqr < distanceSqr) {
                    distanceSqr = newDistanceSqr
                    nearest = structurePos
                }
            }

            if (foundSomething) {
                return nearest
            }
        }

        return nearest
    }

    private fun findNearestGeneratedConcentricRingsStructure(
        structures: Set<Holder<Structure>>,
        level: ServerLevel,
        structureManager: StructureManager,
        pos: BlockPos,
        createReference: Boolean,
        rings: ConcentricRingsStructurePlacement,
    ): Pair<BlockPos, Holder<Structure>>? {
        val positions = level.chunkSource.generatorState.getRingPositionsFor(rings)
            ?: throw IllegalStateException("Somehow tried to find structures for a placement that doesn't exist")

        var closestPos: Pair<BlockPos, Holder<Structure>>? = null
        var closest = Double.MAX_VALUE
        val structurePos = BlockPos.MutableBlockPos()

        for (chunkPos in positions) {
            structurePos.set(
                SectionPos.sectionToBlockCoord(chunkPos.x, 8),
                32,
                SectionPos.sectionToBlockCoord(chunkPos.z, 8),
            )

            val distSqr = structurePos.distSqr(pos)
            val isClosest = closestPos == null || distSqr < closest

            if (!isClosest) {
                continue
            }

            val generating =
                getStructureGeneratingAt(structures, level, structureManager, createReference, rings, chunkPos)

            if (generating != null) {
                closestPos = generating
                closest = distSqr
            }
        }

        return closestPos
    }

    private fun findNearestRandomSpreadGeneratedStructure(
        structures: Set<Holder<Structure>>,
        level: LevelReader,
        structureManager: StructureManager,
        chunkOriginX: Int,
        chunkOriginZ: Int,
        radius: Int,
        createReference: Boolean,
        seed: Long,
        config: RandomSpreadStructurePlacement,
    ): Pair<BlockPos, Holder<Structure>>? {
        val spacing = config.spacing()

        for (x in -radius..radius) {
            val xEdge = x == -radius || x == radius

            for (z in -radius..radius) {
                val zEdge = z == -radius || z == radius

                if (!xEdge && !zEdge) {
                    continue
                }

                val sectorX = chunkOriginX + spacing * x
                val sectorZ = chunkOriginZ + spacing * z
                val chunkTarget = config.getPotentialStructureChunk(seed, sectorX, sectorZ)

                val generating = this.getStructureGeneratingAt(
                    structures, level, structureManager, createReference, config, chunkTarget
                )

                if (generating != null) {
                    return generating
                }
            }
        }

        return null
    }

    private fun getStructureGeneratingAt(
        structures: Set<Holder<Structure>>,
        level: LevelReader,
        structureManager: StructureManager,
        createReference: Boolean,
        config: StructurePlacement,
        chunkTarget: ChunkPos,
    ): Pair<BlockPos, Holder<Structure>>? {
        for (structure in structures) {
            if (!isStructureAllowed(structure)) {
                continue
            }

            val fastCheckResult =
                structureManager.checkStructurePresence(chunkTarget, structure.value(), config, createReference)

            if (fastCheckResult == StructureCheckResult.START_NOT_PRESENT) {
                continue
            }

            if (!createReference && fastCheckResult == StructureCheckResult.START_PRESENT) {
                return Pair.of(config.getLocatePos(chunkTarget), structure)
            }

            val chunk = level.getChunk(chunkTarget.x, chunkTarget.z, ChunkStatus.STRUCTURE_STARTS)
            val start =
                structureManager.getStartForStructure(SectionPos.bottomOf(chunk), structure.value(), chunk) ?: continue

            if (!start.isValid) {
                continue
            }

            if (createReference && !start.canBeReferenced()) {
                continue
            }

            structureManager.addReference(start)

            return Pair.of(config.getLocatePos(start.chunkPos), structure)
        }

        return null
    }

    override fun spawnOriginalMobs(level: WorldGenRegion) =
        sourceCache[level, overworldLevelStem].spawnOriginalMobs(level)

    override fun getSpawnHeight(level: LevelHeightAccessor) =
        sourceCache[overworldLevelStem].getSpawnHeight(level)

    override fun getGenDepth() = sourceCache[overworldLevelStem].genDepth

    override fun getSeaLevel() = sourceCache[overworldLevelStem].seaLevel

    override fun getMinY() = sourceCache[overworldLevelStem].minY

    private fun overrideAquifer(
        chunk: NoiseChunk,
        noiseBiomeSource: BiomeManager.NoiseBiomeSource,
    ) {
        val settings = generatorSettings().value()
        val oldAquifer = chunk.aquifer()

        chunk.aquifer = object : Aquifer {
            override fun computeSubstance(context: DensityFunction.FunctionContext, substance: Double): BlockState? {
                val biome = noiseBiomeSource.getNoiseBiome(
                    QuartPos.fromBlock(context.blockX()),
                    QuartPos.fromBlock(context.blockY()),
                    QuartPos.fromBlock(context.blockZ()),
                )

                val substance = oldAquifer.computeSubstance(context, substance)

                if (substance != settings.defaultFluid()) {
                    return substance
                }

                for (info in sources) {
                    if (info.isBiomeAllowed(biome)) {
                        return info.fluid
                    }
                }

                return substance
            }

            override fun shouldScheduleFluidUpdate() = oldAquifer.shouldScheduleFluidUpdate()
        }
    }

    override fun createNoiseChunk(
        chunk: ChunkAccess,
        structureManager: StructureManager,
        blender: Blender,
        random: RandomState,
    ): NoiseChunk {
        val noiseChunk = NoiseChunk.forChunk(
            chunk,
            random,
            Beardifier.forStructuresInChunk(structureManager, chunk.pos),
            generatorSettings().value(),
            this.globalFluidPicker.get(),
            blender,
        )

        overrideAquifer(noiseChunk, chunk)

        return noiseChunk
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<SpiritWorldChunkGenerator> = RecordCodecBuilder.mapCodec {
            it.group(
                ResourceKey.codec(Registries.LEVEL_STEM).fieldOf("overworld_dimension")
                    .forGetter(SpiritWorldChunkGenerator::overworldLevelStem),
                SpiritWorldBiomeSourceTarget.CODEC.listOf().optionalFieldOf("other_biome_sources", emptyList())
                    .forGetter(SpiritWorldChunkGenerator::sources),
                RegistryCodecs.homogeneousList(Registries.STRUCTURE).fieldOf("structures")
                    .forGetter(SpiritWorldChunkGenerator::structures),
            ).apply(it, ::SpiritWorldChunkGenerator)
        }
    }
}

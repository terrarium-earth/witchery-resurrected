package net.msrandom.witchery.mutations

import com.google.common.cache.LoadingCache
import com.mojang.datafixers.util.Either
import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import it.unimi.dsi.fastutil.chars.CharOpenHashSet
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap
import net.minecraft.advancements.critereon.EntityPredicate
import net.minecraft.advancements.critereon.LocationPredicate
import net.minecraft.advancements.critereon.StatePropertiesPredicate
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.crafting.ShapedRecipePattern
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.pattern.BlockInWorld
import net.minecraft.world.phys.AABB
import java.util.*
import kotlin.jvm.optionals.getOrNull

private typealias PatternElementPredicateData = Either<MutationPattern.MatchingBlockPredicate, MutationPattern.CompoundBlockPredicate.Data>

private fun matchingEntities(level: ServerLevel, predicates: List<EntityPredicate>, box: AABB): List<Entity>? {
    if (predicates.isEmpty()) {
        return emptyList()
    }

    val entities = level.getEntities(null, box)

    if (predicates.size > entities.size) {
        return null
    }

    val predicateMatches = predicates.map { predicate ->
        predicate to entities.filter { predicate.matches(level, null, it) }
    }.sortedBy { (_, entities) -> entities.size }

    val predicateAssignments = Reference2ObjectOpenHashMap<Entity, EntityPredicate>()

    fun assignEntity(predicate: EntityPredicate, matchingEntities: List<Entity>, seen: MutableSet<Entity>): Boolean {
        for (entity in matchingEntities) {
            if (entity in seen) {
                continue
            }

            seen.add(entity)

            val existingPredicate = predicateAssignments[entity]

            if (existingPredicate == null) {
                predicateAssignments[entity] = predicate
                return true
            }

            val matchingEntities = predicateMatches.first { (predicate, _) -> predicate == existingPredicate }.second

            if (assignEntity(existingPredicate, matchingEntities, seen)) {
                predicateAssignments[entity] = predicate
                return true
            }
        }

        return false
    }

    for ((predicate, matchingEntities) in predicateMatches) {
        if (!assignEntity(predicate, matchingEntities, hashSetOf())) {
            return null
        }
    }


    return predicateAssignments.keys.toList()
}

data class PatternElement(
    val predicate: Optional<MutationPattern.BlockPredicate>,
    val replacement: Optional<SerializedBlockReplacement>,
) {
    data class Data(
        val predicate: Optional<PatternElementPredicateData>,
        val replacement: Optional<SerializedBlockReplacement>,
    ) {
        constructor(predicate: PatternElementPredicateData? = null, replacement: SerializedBlockReplacement? = null) :
            this(Optional.ofNullable(predicate), Optional.ofNullable(replacement))
    }

    companion object {
        @JvmField
        val ANY = PatternElement(Optional.empty(), Optional.empty())

        @JvmField
        val DATA_CODEC: Codec<Data> = RecordCodecBuilder.create {
            it.group(
                Codec.mapEither(
                    MutationPattern.MatchingBlockPredicate.CODEC,
                    MutationPattern.CompoundBlockPredicate.Data.CODEC,
                ).xmap<Optional<PatternElementPredicateData>>({ either ->
                    either.map({
                        Optional.of(PatternElementPredicateData.left(it))
                    }, {
                        it.map(PatternElementPredicateData::right)
                    })
                }, { optional ->
                    optional.map { either ->
                        either.mapRight { Optional.of(it) }
                    }.orElseGet {
                        PatternElementPredicateData.right(Optional.empty())
                    }
                }).forGetter(Data::predicate),
                SerializedBlockReplacement.CODEC.optionalFieldOf("replacement").forGetter(Data::replacement),
            ).apply(it, ::Data)
        }
    }
}

typealias PatternLayer = Array<PatternElement>

class Pattern private constructor(
    val bottom: PatternLayer?,
    val middle: PatternLayer,
    val top: PatternLayer?,

    private val data: Data?,
) : Iterable<PatternLayer?> {
    operator fun get(index: Int) = when (index) {
        0 -> bottom
        1 -> middle
        2 -> top
        else -> throw IndexOutOfBoundsException()
    }

    override fun iterator() = object : Iterator<PatternLayer?> {
        var index = 0
        override fun hasNext() = index < 3
        override fun next() = get(index++)
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<Pattern> = Data.CODEC.flatXmap(
            Data::unpack
        ) {
            it.data?.let(DataResult<PatternData>::success) ?: DataResult.error { "Can not encode mutation pattern without data" }
        }

        fun Pattern(
            key: Map<Char, PatternElement.Data>,
            pattern: PatternData,
        ) = Data(key, pattern).unpack().orThrow
    }

    data class PatternData(
        val bottom: Optional<List<String>>,
        val middle: List<String>,
        val top: Optional<List<String>>,
    ) {
        constructor(middle: List<String>) : this(Optional.empty(), middle, Optional.empty())

        companion object {
            @JvmField
            val CODEC: Codec<PatternData> = Codec.either(
                Codec.STRING.listOf(),
                RecordCodecBuilder.create {
                    it.group(
                        Codec.STRING.listOf().optionalFieldOf("bottom").forGetter(PatternData::bottom),
                        Codec.STRING.listOf().fieldOf("middle").forGetter(PatternData::middle),
                        Codec.STRING.listOf().optionalFieldOf("top").forGetter(PatternData::top),
                    ).apply(it, ::PatternData)
                }
            ).xmap({
                Either.unwrap(it.mapLeft(::PatternData))
            }, {
                if (it.bottom.isEmpty && it.top.isEmpty) {
                    Either.left(it.middle)
                } else {
                    Either.right(it)
                }
            })
        }
    }

    private data class Data(
        val key: Map<Char, PatternElement.Data>,
        val pattern: PatternData,
    ) {
        fun unpack(): DataResult<Pattern> {
            val keysUsed = CharOpenHashSet()

            val bottom = pattern.bottom.getOrNull()?.let {
                val result = unpack(key, it, keysUsed)

                result.error().getOrNull()?.let {
                    return DataResult.error(it.messageSupplier())
                }

                result.orThrow
            }

            val middleResult = unpack(key, pattern.middle, keysUsed)

            middleResult.error().getOrNull()?.let {
                return DataResult.error(it.messageSupplier())
            }

            val middle = middleResult.orThrow

            val top = pattern.top.getOrNull()?.let {
                val result = unpack(key, it, keysUsed)

                result.error().getOrNull()?.let {
                    return DataResult.error(it.messageSupplier())
                }

                result.orThrow
            }

            if (keysUsed.size != key.keys.size) {
                return DataResult.error { "Not all defined keys were used in mutation pattern. Missing ${(key.keys - keysUsed).joinToString()}" }
            }

            return DataResult.success(Pattern(bottom, middle, top, this))
        }

        private fun unpack(key: Map<Char, PatternElement.Data>, layerData: List<String>, keysUsed: CharOpenHashSet): DataResult<PatternLayer> {
            val matrix = PatternLayer(9) {
                PatternElement.ANY
            }

            for ((x, element) in layerData.withIndex()) {
                for ((z, c) in element.withIndex()) {
                    if (c != ' ') {
                        val data = key[c] ?: return DataResult.error { "Key '$c' used but not defined in mutation pattern" }

                        keysUsed.add(c)

                        val matrixIndex = z * 3 + x

                        matrix[matrixIndex] = if (data.predicate.isEmpty) {
                            PatternElement(Optional.empty(), data.replacement)
                        } else {
                            val predicate = data.predicate.get()

                            if (predicate.left().isPresent) {
                                PatternElement(Optional.of(predicate.left().get()), data.replacement)
                            } else {
                                val compound = predicate.right().get()

                                val predicates = compound.requires.map {
                                    val subPredicate = key[it] ?: return DataResult.error { "Key '$it' used but not defined in mutation pattern" }

                                    keysUsed.add(it)

                                    subPredicate.predicate.get().left().get()
                                }

                                PatternElement(Optional.of(MutationPattern.CompoundBlockPredicate(predicates)), data.replacement)
                            }
                        }
                    }
                }
            }

            return DataResult.success(matrix)
        }

        companion object {
            val CODEC: MapCodec<Data> = RecordCodecBuilder.mapCodec {
                it.group(
                    ExtraCodecs.strictUnboundedMap(ShapedRecipePattern.Data.SYMBOL_CODEC, PatternElement.DATA_CODEC)
                        .fieldOf("blocks").forGetter(Data::key),
                    PatternData.CODEC.fieldOf("pattern").forGetter(Data::pattern),
                ).apply(it, ::Data)
            }
        }
    }
}

class MutationPattern(
    val matrix: Pattern,
    val entities: List<EntityPredicate> = emptyList(),
    val postReplacements: Optional<PostReplacements> = Optional.empty(),
    val sound: Optional<SoundEvent> = Optional.empty(),
    val particle: Optional<ParticleOptions> = Optional.empty(),
) {
    val representationEntities = entities.mapNotNull { predicate ->
        predicate.entityType().getOrNull()?.types?.firstOrNull()?.value()?.let { entityType ->
            entityType to predicate.nbt().getOrNull()?.tag
        }
    }

    fun match(position: BlockPos, world: Level, cache: LoadingCache<BlockPos, BlockInWorld>): Match? {
        val mutablePosition = position.mutable()
        val blockMatches = mutableListOf<Pair<BlockPos, BlockReplacement>>()

        val compounds = hashMapOf<CompoundBlockPredicate, MutableList<MatchingBlockPredicate>>()

        for ((index, matrix) in matrix.withIndex()) {
            if (matrix == null) {
                continue
            }

            for (x in -1..1) {
                for (z in -1..1) {
                    mutablePosition.set(position.x + x, position.y + index - 1, position.z + z)
                    val (optionalPredicate, replacement) = matrix[(z + 1) * 3 + x + 1]

                    val predicate = optionalPredicate.getOrNull()

                    if (predicate == null) {
                        if (replacement.isEmpty) {
                            continue
                        } else {
                            blockMatches.add(mutablePosition.immutable() to ProvidedBlockReplacement(replacement.get(), emptyList()))
                            continue
                        }
                    }

                    fun addMatch(entities: List<Entity>?): Boolean {
                        if (entities != null) {
                            if (replacement != PreserveBlockReplacement) {
                                val resolvedReplacement = replacement.map<BlockReplacement> { ProvidedBlockReplacement(it, entities) }.orElseGet { RemoveBlockReplacement(entities) }!!

                                blockMatches.add(mutablePosition.immutable() to resolvedReplacement)
                            }
                            return true
                        } else {
                            return false
                        }
                    }

                    val blockInWorld = cache[mutablePosition]

                    when (predicate) {
                        is CompoundBlockPredicate -> {
                            var match: List<Entity>? = null

                            val subPredicates = compounds.computeIfAbsent(predicate) { ArrayList(predicate.predicates) }

                            val iterator = subPredicates.iterator()

                            while (iterator.hasNext()) {
                                val entities = iterator.next().match(blockInWorld)

                                if (entities != null) {
                                    match = entities
                                    iterator.remove()
                                    break
                                }
                            }

                            if (!addMatch(match)) {
                                return null
                            }
                        }

                        is MatchingBlockPredicate -> {
                            if (!addMatch(predicate.match(blockInWorld))) {
                                return null
                            }
                        }
                    }
                }
            }
        }

        val box = AABB.encapsulatingFullBlocks(position.offset(-1, -1, -1), position.offset(1, 2, 1))

        val entityMatches = matchingEntities(world as ServerLevel, entities, box) ?: return null

        return Match(this, entityMatches, blockMatches)
    }

    companion object {
        @JvmField
        val CODEC: Codec<MutationPattern> = RecordCodecBuilder.create {
            it.group(
                Pattern.CODEC.forGetter(MutationPattern::matrix),
                EntityPredicate.CODEC.listOf().optionalFieldOf("entities", emptyList()).forGetter(MutationPattern::entities),
                PostReplacements.CODEC.optionalFieldOf("post_replacements")
                    .forGetter(MutationPattern::postReplacements),
                BuiltInRegistries.SOUND_EVENT.byNameCodec().optionalFieldOf("sound").forGetter(MutationPattern::sound),
                ParticleTypes.CODEC.optionalFieldOf("particle").forGetter(MutationPattern::particle),
            ).apply(it, ::MutationPattern)
        }

        @JvmField
        val REGISTRY = WitcheryMutations.REGISTRIES.syncedData(WitcheryMutations.identifier("mutation"), CODEC, CODEC)
    }

    sealed interface BlockPredicate

    class CompoundBlockPredicate(val predicates: List<MatchingBlockPredicate>) : BlockPredicate {
        override fun hashCode() = predicates.hashCode()
        override fun equals(other: Any?) = other is CompoundBlockPredicate && predicates == other.predicates

        data class Data(val requires: List<Char>) {
            companion object {
                @JvmField
                val CODEC: MapCodec<Optional<Data>> = ShapedRecipePattern.Data.SYMBOL_CODEC
                    .listOf()
                    .optionalFieldOf("requires")
                    .xmap({ it.map(::Data) }, { it.map(Data::requires) })
            }
        }
    }

    data class MatchingBlockPredicate(
        val location: LocationPredicate,
        val entities: List<EntityPredicate> = emptyList(),
    ) : BlockPredicate {
        val representationBlock by lazy(LazyThreadSafetyMode.NONE) {
            location.block().getOrNull()?.let { predicate ->
                val properties = predicate.properties().getOrNull()
                val nbtTag = predicate.nbt().getOrNull()?.tag

                predicate.blocks().getOrNull()?.firstNotNullOf { block ->
                    if (properties == null || properties.matches(block.value().defaultBlockState())) {
                        return@firstNotNullOf block.value().defaultBlockState()
                    }

                    block.value().stateDefinition.possibleStates.firstOrNull { state ->
                        properties.matches(state)
                    }
                }?.let {
                    it to nbtTag
                }
            }
        }

        val representationFluid by lazy(LazyThreadSafetyMode.NONE) {
            location.fluid().getOrNull()?.let { predicate ->
                val properties = predicate.properties().getOrNull()

                predicate.fluids().getOrNull()?.firstNotNullOf { fluid ->
                    fluid.value().stateDefinition.possibleStates.firstOrNull { state ->
                        properties == null || properties.matches(state)
                    }
                }
            }
        }

        val representationEntities by lazy(LazyThreadSafetyMode.NONE) {
            entities.mapNotNull { predicate ->
                predicate.entityType().getOrNull()?.types?.firstOrNull()?.value()?.let { entityType ->
                    entityType to predicate.nbt().getOrNull()?.tag
                }
            }
        }

        constructor(
            block: Block,
            properties: StatePropertiesPredicate.Builder = StatePropertiesPredicate.Builder.properties(),
            nbt: Optional<CompoundTag> = Optional.empty(),
            entities: List<EntityPredicate> = emptyList(),
        ) : this(
            LocationPredicate.Builder.location()
                .setBlock(
                    net.minecraft.advancements.critereon.BlockPredicate.Builder
                        .block()
                        .of(block)
                        .setProperties(properties)
                        .also {
                            nbt.ifPresent(it::hasNbt)
                        }
                )
                .build(),
            entities,
        )

        fun match(state: BlockInWorld?): List<Entity>? {
            if (state == null) {
                return null
            }

            if (!location.matches(state.level as ServerLevel, state.pos.x + 0.5, state.pos.y + 0.5, state.pos.z + 0.5)) {
                return null
            }

            return matchingEntities(state.level as ServerLevel, entities, AABB.encapsulatingFullBlocks(state.pos, state.pos))
        }

        companion object {
            @JvmField
            val CODEC: MapCodec<MatchingBlockPredicate> = RecordCodecBuilder.mapCodec {
                it.group(
                    LocationPredicate.CODEC.fieldOf("location").forGetter(MatchingBlockPredicate::location),
                    EntityPredicate.CODEC.listOf().optionalFieldOf("entities", emptyList()).forGetter(MatchingBlockPredicate::entities),
                ).apply(it, ::MatchingBlockPredicate)
            }
        }
    }

    class PostReplacements(
        val predicate: MatchingBlockPredicate,
        val replacement: Optional<SerializedBlockReplacement>,
        val toHeight: Int,
    ) {
        companion object {
            @JvmField
            val CODEC: Codec<PostReplacements> = RecordCodecBuilder.create {
                it.group(
                    MatchingBlockPredicate.CODEC.forGetter(PostReplacements::predicate),
                    SerializedBlockReplacement.CODEC.optionalFieldOf("replacement")
                        .forGetter(PostReplacements::replacement),
                    ExtraCodecs.POSITIVE_INT.fieldOf("to_height").forGetter(PostReplacements::toHeight),
                ).apply(it, ::PostReplacements)
            }
        }
    }

    class Match(
        val pattern: MutationPattern,
        val entities: List<Entity>,
        val blocks: List<Pair<BlockPos, BlockReplacement>>,
    )
}

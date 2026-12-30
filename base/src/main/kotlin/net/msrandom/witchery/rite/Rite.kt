package net.msrandom.witchery.rite

import com.google.common.graph.GraphBuilder
import com.google.common.graph.MutableGraph
import com.mojang.serialization.*
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.core.RegistryAccess
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.ComponentSerialization
import net.minecraft.resources.RegistryFixedCodec
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.ExtraCodecs
import net.minecraft.util.StringRepresentable
import net.minecraft.world.level.Level
import net.msrandom.witchery.REGISTRIES
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.rite.effect.RiteEffect
import net.msrandom.witchery.rite.sacrifice.PreparedMatchContext
import net.msrandom.witchery.rite.sacrifice.RiteSacrifice
import net.msrandom.witchery.rite.sacrifice.SacrificeStep
import net.msrandom.witchery.util.listOrScalarOf
import net.neoforged.fml.loading.toposort.TopologicalSort
import net.neoforged.neoforge.registries.RegistryBuilder
import java.util.*
import java.util.stream.Stream

data class RiteSortingHints(
    val previous: Optional<Holder<Rite>>,
    val next: Optional<Holder<Rite>>,
) {
    companion object {
        @JvmField
        val DEFAULT = RiteSortingHints(Optional.empty(), Optional.empty())

        @JvmField
        val CODEC: Codec<RiteSortingHints> = RecordCodecBuilder.create {
            it.group(
                RegistryFixedCodec.create(Rite.REGISTRY).optionalFieldOf("previous")
                    .forGetter(RiteSortingHints::previous),
                RegistryFixedCodec.create(Rite.REGISTRY).optionalFieldOf("next").forGetter(RiteSortingHints::next),
            ).apply(it, ::RiteSortingHints)
        }
    }
}

data class SacrificeFailure(
    val message: Component,
    val index: Int,
) {
    companion object {
        @JvmField
        val CODEC: Codec<SacrificeFailure> = RecordCodecBuilder.create {
            it.group(
                ComponentSerialization.FLAT_CODEC.fieldOf("Message").forGetter(SacrificeFailure::message),
                ExtraCodecs.NON_NEGATIVE_INT.fieldOf("Index").forGetter(SacrificeFailure::index),
            ).apply(it, ::SacrificeFailure)
        }
    }
}

sealed interface RiteMatchResult {
    data class Success(
        val sacrificeSteps: List<SacrificeStep<*, *>>,
    ) : RiteMatchResult

    // TODO Custom messages for different match problems
    object UnmetConditions : RiteMatchResult
    object CircleMismatch : RiteMatchResult
    object SacrificeMismatch : RiteMatchResult

    data class MissingSacrifices(
        val failure: SacrificeFailure,
        val sacrificeSteps: List<SacrificeStep<*, *>>,
        val match: Float,
    ) : RiteMatchResult
}

class Rite(
    val nameKey: TranslationKey,
    val descriptionKey: TranslationKey,
    val group: ResourceLocation,
    val sortingHints: RiteSortingHints,
    val hidden: Boolean,
    val sacrifices: List<RiteSacrifice<*, *, *>>,
    val requirements: List<RiteRequirement>,
    val circles: List<RitualCircle>,
    val effects: List<RiteEffect<*>>,
) {
    val maxDistance
        get() = circles.maxByOrNull(RitualCircle::size)?.size?.let { it * 2 + 1 } ?: 4

    private fun <TMatchContext, TMatchResult, TProcessingContext> tryMatchSacrifice(
        index: Int,
        level: Level,
        pos: BlockPos,
        sacrifice: RiteSacrifice<TMatchContext, TMatchResult, TProcessingContext>,
        matchActions: MutableList<Runnable>,
        sacrificeSteps: MutableList<SacrificeStep<*, *>>,
        error: SacrificeFailure?,
        setError: (SacrificeFailure) -> Unit,
        matchSacrificeContext: PreparedMatchContext,
    ): RiteMatchResult.SacrificeMismatch? {
        val context = matchSacrificeContext[sacrifice.type]

        val maxDistance = sortedRites(level.registryAccess()).maxDistance
        val matchResult = sacrifice.prepareIfMatches(level, pos, maxDistance, matchActions, context.context)

        if (matchResult is RiteSacrifice.SacrificeMatchResult.Success) {
            sacrificeSteps.add(SacrificeStep(sacrifice, matchResult.result, sacrifice.processingContext()))
        } else {
            matchResult as RiteSacrifice.SacrificeMatchResult.Failure

            if (matchResult.message == null) {
                return RiteMatchResult.SacrificeMismatch
            } else {
                if (error == null) {
                    setError(SacrificeFailure(matchResult.message, index))
                }

                return null
            }
        }

        return null
    }

    fun tryMatch(
        level: Level,
        pos: BlockPos,
        circlesFound: List<RitualCircle>,
        matchSacrificeContext: PreparedMatchContext,
    ): RiteMatchResult {
        for (condition in requirements) {
            if (!condition.test(level, pos)) {
                return RiteMatchResult.UnmetConditions
            }
        }

        if (!circlesFound.containsAll(circles)) {
            return RiteMatchResult.CircleMismatch
        }

        val matchActions = mutableListOf<Runnable>()
        var error: SacrificeFailure? = null
        val sacrificeSteps = mutableListOf<SacrificeStep<*, *>>()

        for ((index, sacrifice) in sacrifices.withIndex()) {
            val mismatch = tryMatchSacrifice(
                index,
                level,
                pos,
                sacrifice,
                matchActions,
                sacrificeSteps,
                error,
                { error = it },
                matchSacrificeContext,
            )

            if (mismatch != null) {
                return mismatch
            }
        }

        if (error != null) {
            return RiteMatchResult.MissingSacrifices(
                error,
                sacrificeSteps.subList(0, error.index),
                sacrificeSteps.size / sacrifices.size.toFloat(),
            )
        }

        for (matchAction in matchActions) {
            matchAction.run()
        }

        return RiteMatchResult.Success(sacrificeSteps)
    }

    class SortedRites(
        val rites: List<Holder<Rite>>,
        val smallestCircleSize: Int,
        val biggestCircleSize: Int,
    ) {
        val maxDistance
            get() = if (biggestCircleSize == -1) {
                4
            } else {
                biggestCircleSize * 2 + 1
            }
    }

    companion object {
        private val REGISTRY_BUILDER_CALLBACK: RegistryBuilder<Rite>.() -> Unit = {
            onBake {
                sortedRites = null
            }
        }

        @JvmField
        val REGISTRY = REGISTRIES.syncedData(
            WitcheryResurrected.identifier("rite"),
            Rite::CODEC,
            Rite::CODEC,
            REGISTRY_BUILDER_CALLBACK,
        )

        @JvmField
        val CODEC: Codec<Rite> = RecordCodecBuilder.create {
            it.group(
                TranslationKey.codec("name").forGetter(Rite::nameKey),
                TranslationKey.codec("description").forGetter(Rite::nameKey),
                ResourceLocation.CODEC.fieldOf("group").forGetter(Rite::group),
                RiteSortingHints.CODEC.optionalFieldOf("sorting_hints", RiteSortingHints.DEFAULT)
                    .forGetter(Rite::sortingHints),
                Codec.BOOL.optionalFieldOf("hidden", false).forGetter(Rite::hidden),
                RiteSacrifice.LIST_CODEC.fieldOf("sacrifices").forGetter(Rite::sacrifices),
                RiteRequirement.CODEC.listOf().optionalFieldOf("requirements", emptyList())
                    .forGetter(Rite::requirements),
                RitualCircle.RITE_CODEC.listOf().optionalFieldOf("circles", emptyList()).forGetter(Rite::circles),
                RiteEffect.CODEC.listOrScalarOf().fieldOf("result").forGetter(Rite::effects),
            ).apply(it, ::Rite)
        }

        private var sortingGraph: MutableGraph<Holder<Rite>>? = null

        var sortedRites: SortedRites? = null
            private set

        fun sortedRites(registryAccess: RegistryAccess): SortedRites {
            sortedRites?.let {
                return it
            }

            val sorted = sortRites(registryAccess)

            val smallestCircleSize = sorted.minOf {
                if (it.value().circles.isEmpty()) {
                    RitualCircle.RITUAL_SMALL
                } else {
                    it.value().circles.minOf { it.size }
                }
            }

            val biggestCircleSize = sorted.maxOf {
                if (it.value().circles.isEmpty()) {
                    -1
                } else {
                    it.value().circles.maxOf { it.size }
                }
            }

            return SortedRites(sorted, smallestCircleSize, biggestCircleSize)
        }

        fun sortRites(registryAccess: RegistryAccess): List<Holder<Rite>> {
            val sortingGraph = GraphBuilder.directed().build<Holder<Rite>>().also {
                sortingGraph = it
            }

            for (holder in registryAccess.registryOrThrow(REGISTRY).holders()) {
                sortingGraph.addNode(holder)

                holder.value().sortingHints.previous.ifPresent {
                    sortingGraph.addNode(it)
                    sortingGraph.putEdge(it, holder)
                }

                holder.value().sortingHints.next.ifPresent {
                    sortingGraph.addNode(it)
                    sortingGraph.putEdge(holder, it)
                }
            }

            return TopologicalSort.topologicalSort(sortingGraph, null)
        }
    }

    data class PotentialMatchAttempt(
        val rite: Holder<Rite>,
        val missingSacrifices: RiteMatchResult.MissingSacrifices,
    ) :
        Comparable<PotentialMatchAttempt> {
        override fun compareTo(other: PotentialMatchAttempt) =
            other.missingSacrifices.match.compareTo(missingSacrifices.match)
    }

    sealed interface TranslationKey {
        val type: TranslationKeyType

        fun format(riteId: ResourceLocation, rite: Rite, description: Boolean): String

        companion object {
            fun codec(key: String): MapCodec<TranslationKey> {
                val typeKey = "${key}_type"

                val typeMapCodec = TranslationKeyType.CODEC.optionalFieldOf(typeKey, TranslationKeyType.BY_INFERENCE)

                return object : MapCodec<TranslationKey>() {
                    override fun <T : Any> keys(ops: DynamicOps<T>) = Stream.of(typeKey).map(ops::createString)

                    override fun <T : Any> decode(
                        ops: DynamicOps<T>,
                        input: MapLike<T>,
                    ) = typeMapCodec.decode(ops, input).flatMap {
                        it.codec(key).decode(ops, input).map { it }
                    }

                    override fun <T : Any> encode(
                        input: TranslationKey,
                        ops: DynamicOps<T>,
                        prefix: RecordBuilder<T>,
                    ): RecordBuilder<T> {
                        val prefix = typeMapCodec.encode(input.type, ops, prefix)

                        return encode(input, input.type.codec(key), ops, prefix)
                    }

                    private fun <K : TranslationKey, T : Any> encode(
                        input: K,
                        codec: MapCodec<out TranslationKey>,
                        ops: DynamicOps<T>,
                        prefix: RecordBuilder<T>
                    ): RecordBuilder<T> {
                        @Suppress("UNCHECKED_CAST")
                        codec as MapCodec<K>

                        return codec.encode(input, ops, prefix)
                    }

                    override fun toString() = "RiteTranslationKeyCodec"
                    override fun hashCode() = typeKey.hashCode()
                }
            }
        }

        object Inferred : TranslationKey {
            @JvmField
            val CODEC: MapCodec<Inferred> = MapCodec.unit(this)

            override val type get() = TranslationKeyType.BY_INFERENCE

            override fun format(riteId: ResourceLocation, rite: Rite, description: Boolean): String = if (description) {
                "${rite.nameKey.format(riteId, rite, false)}.info"
            } else {
                "rite.${riteId.namespace}.${riteId.path}"
            }
        }

        data class ByPath(val pathKey: String) : TranslationKey {
            override val type get() = TranslationKeyType.BY_PATH

            override fun format(riteId: ResourceLocation, rite: Rite, description: Boolean): String = if (description) {
                "rite.${riteId.namespace}.$pathKey.info"
            } else {
                "rite.${riteId.namespace}.$pathKey"
            }

            companion object {
                fun codec(key: String): MapCodec<ByPath> =
                    Codec.STRING.xmap(::ByPath, ByPath::pathKey).fieldOf("${key}_path")
            }
        }

        data class Custom(val descriptionId: String) : TranslationKey {
            override val type get() = TranslationKeyType.CUSTOM

            override fun format(riteId: ResourceLocation, rite: Rite, description: Boolean): String = descriptionId

            companion object {
                fun codec(key: String): MapCodec<Custom> =
                    Codec.STRING.xmap(::Custom, Custom::descriptionId).fieldOf("${key}_key")
            }
        }
    }

    enum class TranslationKeyType(val codec: (key: String) -> MapCodec<out TranslationKey>) : StringRepresentable {
        BY_INFERENCE({ TranslationKey.Inferred.CODEC }),
        BY_PATH(TranslationKey.ByPath::codec),
        CUSTOM(TranslationKey.Custom::codec);

        override fun getSerializedName() = name.lowercase()

        companion object {
            val CODEC: Codec<TranslationKeyType> = StringRepresentable.fromEnum(entries::toTypedArray)
        }
    }
}

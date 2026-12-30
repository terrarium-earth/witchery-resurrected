package net.msrandom.witchery.dreams

import com.mojang.datafixers.util.Either
import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.Keyable
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import it.unimi.dsi.fastutil.objects.Reference2FloatFunction
import it.unimi.dsi.fastutil.objects.Reference2FloatOpenHashMap
import net.minecraft.advancements.critereon.EntityPredicate
import net.minecraft.advancements.critereon.ItemPredicate
import net.minecraft.advancements.critereon.LocationPredicate
import net.minecraft.advancements.critereon.MinMaxBounds
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.stats.Stat
import net.minecraft.stats.StatType
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.extensions.get
import org.apache.commons.lang3.math.NumberUtils.max
import kotlin.collections.asSequence
import kotlin.jvm.optionals.asSequence
import kotlin.jvm.optionals.getOrNull
import kotlin.math.abs

interface VariableNightmareProbabilityFactor {
    val type: Type<*>

    companion object {
        @JvmField
        val CODEC: Codec<VariableNightmareProbabilityFactor> =
            Type.REGISTRY.byNameCodec().dispatch(VariableNightmareProbabilityFactor::type, Type<*>::codec)
    }

    interface Type<T : VariableNightmareProbabilityFactor> {
        val codec: MapCodec<T>
        fun resolve(player: Player, factors: List<T>): FloatArray

        companion object {
            @JvmField
            val REGISTRY =
                WitcheryDreams.REGISTRIES.builtIn<Type<*>>(WitcheryDreams.identifier("nightmare_probability_factor_type"))
        }
    }

    class CountLocations(val location: LocationPredicate, val upTo: Int, val radius: Int) :
        VariableNightmareProbabilityFactor {
        override val type get() = TYPE

        constructor(block: LocationPredicate.Builder, upTo: Int, radius: Int = 8) : this(block.build(), upTo, radius)

        companion object {
            @JvmField
            val CODEC: MapCodec<CountLocations> = RecordCodecBuilder.mapCodec {
                it.group(
                    LocationPredicate.CODEC.fieldOf("predicate").forGetter(CountLocations::location),
                    ExtraCodecs.POSITIVE_INT.fieldOf("up_to").forGetter(CountLocations::upTo),
                    ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("radius", 8).forGetter(CountLocations::radius),
                ).apply(it, ::CountLocations)
            }

            @JvmField
            val TYPE = object : Type<CountLocations> {
                override val codec: MapCodec<CountLocations>
                    get() = CODEC

                override fun resolve(player: Player, factors: List<CountLocations>): FloatArray {
                    val level = player.level()
                    val pos = player.blockPosition()

                    val counts = IntArray(factors.size)

                    val radius = factors.maxOf { it.radius }

                    val positions = BlockPos.betweenClosed(
                        pos.offset(-radius, -radius, -radius),
                        pos.offset(radius, radius, radius),
                    )

                    level as ServerLevel

                    for (position in positions) {
                        for ((index, factor) in factors.withIndex()) {
                            val distance = max(
                                abs(pos.x - position.x),
                                abs(pos.y - position.y),
                                abs(pos.z - position.z),
                            )

                            if (distance > factor.radius) {
                                continue
                            }

                            if (factor.location.matches(level, position.x + 0.5, position.y + 0.5, position.z + 0.5)) {
                                ++counts[index]
                            }
                        }
                    }

                    return counts.map(Int::toFloat).toFloatArray()
                }

            }
        }
    }

    class ItemUsed(val item: ItemPredicate) : VariableNightmareProbabilityFactor {
        override val type get() = TYPE

        companion object {
            @JvmField
            val CODEC: MapCodec<ItemUsed> = ItemPredicate.CODEC
                .xmap(::ItemUsed, ItemUsed::item)
                .fieldOf("item")

            @JvmField
            val TYPE = object : Type<ItemUsed> {
                override val codec: MapCodec<ItemUsed> = CODEC

                override fun resolve(player: Player, factors: List<ItemUsed>): FloatArray {
                    val stack = DreamsDataExtensions.SLEEPING_ITEM[player]
                    val used = FloatArray(factors.size)

                    for ((index, factor) in factors.withIndex()) {
                        if (factor.item.test(stack)) {
                            used[index] = 1f
                        }
                    }

                    return used
                }
            }
        }
    }

    class SleepingPlayer(val predicate: EntityPredicate) : VariableNightmareProbabilityFactor {
        override val type get() = Type

        object Type : VariableNightmareProbabilityFactor.Type<SleepingPlayer> {
            override val codec: MapCodec<SleepingPlayer>
                get() = EntityPredicate.CODEC
                    .fieldOf("predicate")
                    .xmap(::SleepingPlayer, SleepingPlayer::predicate)

            override fun resolve(
                player: Player,
                factors: List<SleepingPlayer>,
            ): FloatArray {
                val results = FloatArray(factors.size)

                for ((index, factor) in factors.withIndex()) {
                    val matches = factor.predicate.matches(player as ServerPlayer, player)

                    if (matches) {
                        results[index] = 1f
                    }
                }

                return results
            }
        }
    }

    class StatValue(val stat: Stat<*>, val bounds: MinMaxBounds.Ints) : VariableNightmareProbabilityFactor {
        override val type: VariableNightmareProbabilityFactor.Type<*>
            get() = Type

        object Type : VariableNightmareProbabilityFactor.Type<StatValue> {
            private fun <T> statTypeCodec(type: StatType<T>): Codec<Stat<T>> {
                val valueCodec = type.registry.byNameCodec()

                return valueCodec.xmap(type::get, Stat<T>::getValue)
            }

            private val statCodec = BuiltInRegistries.STAT_TYPE
                .byNameCodec()
                .dispatchMap("stat", Stat<*>::getType) {
                    statTypeCodec(it).fieldOf("value")
                }

            override val codec: MapCodec<StatValue> = RecordCodecBuilder.mapCodec {
                it.group(
                    statCodec.forGetter(StatValue::stat),
                    MinMaxBounds.Ints.CODEC.optionalFieldOf("bounds", MinMaxBounds.Ints.ANY).forGetter(StatValue::bounds),
                ).apply(it, ::StatValue)
            }

            override fun resolve(
                player: Player,
                factors: List<StatValue>,
            ): FloatArray {
                val results = FloatArray(factors.size)

                player as ServerPlayer

                for ((index, factor) in factors.withIndex()) {
                    var value = player.stats.getValue(factor.stat)

                    factor.bounds.min().getOrNull()?.let {
                        value = value.coerceAtLeast(it)
                    }

                    factor.bounds.max().getOrNull()?.let {
                        value = value.coerceAtMost(it)
                    }

                    results[index] = value.toFloat()
                }

                return results
            }
        }
    }
}

class PackedTerm(
    val factors: List<Either<String, Float>>,
    val inverse: Boolean,
) {
    companion object {
        private val BASE_FACTOR_CODEC = Codec.either(Codec.STRING, Codec.FLOAT)

        @JvmField
        val CODEC: Codec<PackedTerm> = RecordCodecBuilder.create {
            it.group(
                ExtraCodecs.nonEmptyList(BASE_FACTOR_CODEC.listOf()).fieldOf("factors").forGetter(PackedTerm::factors),
                Codec.BOOL.optionalFieldOf("inverse", false).forGetter(PackedTerm::inverse)
            ).apply(it, ::PackedTerm)
        }
    }
}

class ResolvedTerm(
    val factors: List<Either<VariableNightmareProbabilityFactor, Float>>,
    val inverse: Boolean,
)

fun PackedNightmareProbability(
    variables: Map<String, VariableNightmareProbabilityFactor>,
    terms: List<List<Either<String, Float>>>,
) = PackedNightmareProbability(variables, terms.map { PackedTerm(it, false) })

class PackedNightmareProbability(
    val variables: Map<String, VariableNightmareProbabilityFactor>,
    val terms: List<PackedTerm>,
) {
    fun unpack(): DataResult<NightmareProbability> {
        val variablesUsed = hashSetOf<String>()
        val unknownVariables = mutableSetOf<String>()

        val resolvedTerms = mutableListOf<ResolvedTerm>()

        for (term in this.terms) {
            val resolvedFactors = mutableListOf<Either<VariableNightmareProbabilityFactor, Float>>()

            for (factor in term.factors) {
                factor
                    .ifLeft {
                        val resolvedFactor = variables[it]

                        if (resolvedFactor == null) {
                            unknownVariables.add(it)
                        } else {
                            variablesUsed.add(it)
                            resolvedFactors.add(Either.left(resolvedFactor))
                        }
                    }
                    .ifRight {
                        resolvedFactors.add(Either.right(it))
                    }
            }

            resolvedTerms.add(ResolvedTerm(resolvedFactors, term.inverse))
        }

        if (unknownVariables.isNotEmpty()) {
            return DataResult.error { "Unknown probability variable factors used: ${unknownVariables.joinToString()}" }
        }

        if (variablesUsed.size != variables.size) {
            return DataResult.error { "Not all probability variable factors were used: ${(variables.keys - variablesUsed).joinToString()}" }
        }

        return DataResult.success(NightmareProbability(this, resolvedTerms))
    }

    companion object {
        @JvmField
        val CODEC: Codec<PackedNightmareProbability> = PackedTerm.CODEC
            .listOf()
            .dispatch(
                "terms",
                { factors: PackedNightmareProbability ->
                    factors.terms
                },
                { terms ->
                    val variableKeys = Keyable.forStrings {
                        terms.stream().flatMap { term ->
                            term.factors.stream().flatMap { factor ->
                                factor.left().stream()
                            }
                        }
                    }

                    Codec.simpleMap(Codec.STRING, VariableNightmareProbabilityFactor.CODEC, variableKeys)
                        .codec()
                        .optionalFieldOf("variables", emptyMap())
                        .xmap({ PackedNightmareProbability(it, terms) }, PackedNightmareProbability::variables)
                }
            )
    }
}

class NightmareProbability(
    private val packed: PackedNightmareProbability,
    private val terms: List<ResolvedTerm>,
) {
    companion object {
        @JvmField
        val CODEC: Codec<NightmareProbability> = PackedNightmareProbability.CODEC
            .comapFlatMap(PackedNightmareProbability::unpack, NightmareProbability::packed)

        private fun <T : VariableNightmareProbabilityFactor> resolveType(
            player: Player,
            type: VariableNightmareProbabilityFactor.Type<*>,
            values: List<T>,
        ): FloatArray {
            @Suppress("UNCHECKED_CAST")
            return (type as VariableNightmareProbabilityFactor.Type<T>).resolve(player, values)
        }

        @JvmStatic
        fun resolve(player: Player, probabilities: List<NightmareProbability>): Reference2FloatFunction<NightmareProbability> {
            val factorTypes = probabilities
                .asSequence()
                .flatMap { it.terms }
                .flatMap { it.factors }
                .flatMap { it.left().asSequence() }
                .groupBy { it.type }
                .mapValues { it.value.distinct() }

            val resolvedValues = Reference2FloatOpenHashMap<VariableNightmareProbabilityFactor>()

            for ((key, value) in factorTypes) {
                val values = resolveType(player, key, value)

                for ((index, value) in value.withIndex()) {
                    resolvedValues.put(value, values[index])
                }
            }

            val finalProbabilities = Reference2FloatOpenHashMap<NightmareProbability>()

            for (probability in probabilities) {
                var result = 0f

                for (term in probability.terms) {
                    var product = 1f

                    for (factor in term.factors) {
                        product *= Either.unwrap(factor.mapLeft(resolvedValues::getFloat))
                    }

                    result += if (term.inverse) {
                        1f / product
                    } else {
                        product
                    }
                }

                finalProbabilities.put(probability, result)
            }

            return finalProbabilities
        }
    }
}

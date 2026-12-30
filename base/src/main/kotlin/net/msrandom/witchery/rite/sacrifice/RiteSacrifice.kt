package net.msrandom.witchery.rite.sacrifice

import com.mojang.serialization.*
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.Unit
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.REGISTRIES
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.rite.Rite
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.rite.RitualCircle
import java.util.*

data class TypedSacrificeMatchContext<T>(
    val type: RiteSacrifice.SacrificeType<T, *, *>,
    val context: T,
)

class PreparedMatchContext(private val list: List<TypedSacrificeMatchContext<*>>) {
    @Suppress("UNCHECKED_CAST")
    operator fun <T> get(type: RiteSacrifice.SacrificeType<T, *, *>) = list.first {
        it.type == type
    } as TypedSacrificeMatchContext<T>
}

data class SacrificeStep<TMatchResult, TProcessingContext>(
    val sacrifice: RiteSacrifice<*, TMatchResult, TProcessingContext>,
    val matchResult: TMatchResult,
    val processingContext: TProcessingContext,
) : RiteStep {
    override val codec get() = CODEC

    override fun process(
        level: Level,
        pos: BlockPos,
        ticks: Int,
        ritual: ActiveRite,
    ) = when (sacrifice.consume(level, pos, ticks, ritual, matchResult, processingContext)) {
        RiteSacrifice.SacrificeConsumptionResult.Ongoing -> RiteStep.Result.Ongoing
        RiteSacrifice.SacrificeConsumptionResult.Successful -> RiteStep.Result.Complete
        RiteSacrifice.SacrificeConsumptionResult.Failed -> RiteStep.Result.Abort
    }

    override fun abort(level: Level, ritual: ActiveRite) =
        sacrifice.refund(level, ritual, processingContext)

    override fun postProcess(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite) =
        sacrifice.postProcess(level, ritual, processingContext)

    companion object {
        @JvmField
        val CODEC: MapCodec<SacrificeStep<*, *>> = RiteSacrifice.SacrificeType.REGISTRY.byNameCodec().dispatchMap({ it.sacrifice.type }, { directCodec(it) })

        @Suppress("UNCHECKED_CAST")
        private fun <TMatchResult, TProcessingContext> directCodec(type: RiteSacrifice.SacrificeType<*, TMatchResult, TProcessingContext>): MapCodec<SacrificeStep<TMatchResult, TProcessingContext>> {
            val codec: Codec<out RiteSacrifice<*, TMatchResult, TProcessingContext>> = type.codec

            return RecordCodecBuilder.mapCodec {
                it.group(
                    (codec as Codec<RiteSacrifice<*, TMatchResult, TProcessingContext>>).fieldOf("Data").forGetter(SacrificeStep<TMatchResult, TProcessingContext>::sacrifice),
                    type.matchResultCodec.fieldOf("MatchResult").forGetter(SacrificeStep<TMatchResult, TProcessingContext>::matchResult),
                    type.processingContextCodec.fieldOf("ProcessingContext").forGetter(SacrificeStep<TMatchResult, TProcessingContext>::processingContext)
                ).apply(it, ::SacrificeStep)
            }
        }
    }
}

/**
 * @param TMatchContext Mutable context prepared once per heart glyph invocation, shared between all rites to attempt to match.
 * @param TMatchResult The returned data from a successful match, preserved to the actual execution step
 * @param TProcessingContext A mutable context passed from the execution step to the rite effect, refund, and post-processing steps, can be used to store any relevant data from the sacrifices
 */
abstract class RiteSacrifice<
    TMatchContext,
    TMatchResult,
    TProcessingContext
> {
    abstract val type: SacrificeType<TMatchContext, TMatchResult, TProcessingContext>

    /**
     * @param matchActions All the actions that should be executed if this sacrifice succeeds, should only mutate if this sacrifice matches
     * @param context Sacrifice dependant context prepared by the sacrifice type
     * @return RiteSacrificeFailure with failMessage as null if should return "Unknown Rite", or as non-null if it's a custom failure.
     */
    abstract fun prepareIfMatches(
        world: Level,
        pos: BlockPos,
        maxDistance: Int,
        matchActions: MutableList<Runnable>,
        context: TMatchContext,
    ): SacrificeMatchResult<TMatchResult>

    abstract fun consume(
        level: Level,
        pos: BlockPos,
        ticks: Int,
        ritual: ActiveRite,
        matchResult: TMatchResult,
        processingContext: TProcessingContext,
    ): SacrificeConsumptionResult

    open fun refund(
        level: Level,
        ritual: ActiveRite,
        context: TProcessingContext,
    ) {
    }

    open fun postProcess(
        level: Level,
        ritual: ActiveRite,
        context: TProcessingContext,
    ) {
    }

    abstract fun processingContext(): TProcessingContext

    open fun getDescription(time: Float) = emptyList<Component>()

    companion object {
        @JvmField
        val EMPTY_MATCH_RESULT = SacrificeMatchResult.Success(Unit.INSTANCE)

        @JvmField
        val LIST_CODEC: MapCodec<List<RiteSacrifice<*, *, *>>> = object : MapCodec<List<RiteSacrifice<*, *, *>>>() {
            @Suppress("UNCHECKED_CAST")
            private fun <T : Any, S : RiteSacrifice<*, *, *>> encodeEntry(
                input: S,
                ops: DynamicOps<T>,
                prefix: RecordBuilder<T>,
            ): RecordBuilder<T> {
                val codec: MapCodec<out Optional<out RiteSacrifice<*, *, *>>> = input.type.codec.optionalFieldOf(input.type.key)

                return (codec as MapCodec<Optional<S>>).encode(Optional.of(input), ops, prefix)
            }

            override fun <T> keys(ops: DynamicOps<T>) = SacrificeType.REGISTRY.stream().map {
                ops.createString(it.key)
            }

            override fun <T> decode(
                ops: DynamicOps<T>,
                input: MapLike<T>,
            ): DataResult<List<RiteSacrifice<*, *, *>>> {
                val failures = mutableListOf<String>()

                val output = buildList {
                    for (serializer in SacrificeType.REGISTRY) {
                        val sacrificeResult = serializer.codec.optionalFieldOf(serializer.key).decode(ops, input)

                        if (sacrificeResult.error().isPresent) {
                            failures.add(sacrificeResult.error().get().message())
                            continue
                        }

                        val optional = sacrificeResult.orThrow

                        if (optional.isPresent) {
                            add(optional.get())
                        }
                    }
                }

                return if (failures.isEmpty()) {
                    DataResult.success(output)
                } else {
                    DataResult.error({
                        "Failed to parse sacrifices because of the following errors:\n\t" + failures.joinToString(
                            separator = "\n\t- ",
                            prefix = "\n\t- "
                        )
                    }, output)
                }
            }

            override fun <T : Any> encode(
                input: List<RiteSacrifice<*, *, *>>,
                ops: DynamicOps<T>,
                prefix: RecordBuilder<T>,
            ): RecordBuilder<T> {
                var prefix = prefix

                for (sacrifice in input) {
                    prefix = encodeEntry(sacrifice, ops, prefix)
                }

                return prefix
            }

            override fun toString() = "RiteSacrificeListCodec"
        }
    }

    sealed interface SacrificeMatchResult<T> {
        data class Failure<T>(val message: Component?) : SacrificeMatchResult<T>
        data class Success<T>(val result: T) : SacrificeMatchResult<T>
    }

    interface SacrificeType<TMatchContext, TMatchResult, TProcessingContext> {
        val key: String

        val codec: Codec<out RiteSacrifice<TMatchContext, TMatchResult, TProcessingContext>>
        val matchResultCodec: Codec<TMatchResult>
        val processingContextCodec: Codec<TProcessingContext>

        val streamCodec: StreamCodec<in RegistryFriendlyByteBuf, out RiteSacrifice<TMatchContext, TMatchResult, TProcessingContext>>

        fun prepareMatchContext(
            level: Level,
            pos: BlockPos,
            maxDistance: Int,
            bounds: AABB,
            circlesFound: List<RitualCircle>,
        ): TMatchContext

        companion object {
            val REGISTRY =
                REGISTRIES.builtIn<SacrificeType<*, *, *>>(WitcheryResurrected.identifier("rite_sacrifice_type"))

            private fun <T> SacrificeType<T, *, *>.matchContext(
                level: Level,
                pos: BlockPos,
                maxDistance: Int,
                bounds: AABB,
                circlesFound: List<RitualCircle>,
            ) = TypedSacrificeMatchContext(this, prepareMatchContext(level, pos, maxDistance, bounds, circlesFound))

            fun prepareMatchContext(
                level: Level,
                pos: BlockPos,
                bounds: AABB,
                circlesFound: List<RitualCircle>,
            ): PreparedMatchContext {
                val maxDistance = Rite.sortedRites(level.registryAccess()).maxDistance

                return PreparedMatchContext(REGISTRY.map {
                    it.matchContext(level, pos, maxDistance, bounds, circlesFound)
                })
            }
        }
    }

    interface NoContextSacrificeType<TMatchContext> : SacrificeType<TMatchContext, Unit, Unit> {
        override val matchResultCodec: Codec<Unit> get() = Unit.CODEC
        override val processingContextCodec: Codec<Unit> get() = Unit.CODEC
    }

    enum class SacrificeConsumptionResult {
        Ongoing,
        Successful,
        Failed,
    }
}

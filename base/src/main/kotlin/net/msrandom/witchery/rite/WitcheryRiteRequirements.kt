package net.msrandom.witchery.rite

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.Level
import net.msrandom.witchery.REGISTRIES
import net.msrandom.witchery.WitcheryResurrected
import java.util.*
import kotlin.jvm.optionals.getOrNull

fun interface RiteRequirementPredicate {
    fun test(level: Level, pos: BlockPos): Boolean
}

data class RiteRequirement(
    val predicate: RiteRequirementPredicate,
    val negated: Boolean,
    val orCondition: Optional<RiteRequirement>,
) : RiteRequirementPredicate {
    override fun test(level: Level, pos: BlockPos): Boolean =
        predicate.test(level, pos) || negated || orCondition.getOrNull()?.test(level, pos) == true

    companion object {
        val CODEC: Codec<RiteRequirement> = Codec.recursive("RiteRequirement") { codec ->
            RecordCodecBuilder.create {
                it.group(
                    PREDICATE_REGISTRY.byNameCodec().fieldOf("type").forGetter(RiteRequirement::predicate),
                    Codec.BOOL.optionalFieldOf("negate", false).forGetter(RiteRequirement::negated),
                    codec.optionalFieldOf("or").forGetter(RiteRequirement::orCondition),
                ).apply(it, ::RiteRequirement)
            }
        }

        /*
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, Requirement> = StreamCodec.recursive { codec ->
            StreamCodec.composite(
                ByteBufCodecs.registry(REGISTRY.key()), Requirement::predicate,
                ByteBufCodecs.BOOL, Requirement::negated,
                codec.apply(ByteBufCodecs::optional), Requirement::orCondition,
                ::Requirement,
            )
        }
        */

        @JvmField
        val PREDICATE_REGISTRY = REGISTRIES.builtIn<RiteRequirementPredicate>(
            ResourceLocation.fromNamespaceAndPath(
                WitcheryResurrected.MOD_ID,
                "rite_requirement_predicate"
            )
        )
    }
}

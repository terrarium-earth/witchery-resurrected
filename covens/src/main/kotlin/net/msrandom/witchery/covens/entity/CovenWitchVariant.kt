package net.msrandom.witchery.covens.entity

import net.msrandom.witchery.covens.WitcheryCovens
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.Holder
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.ComponentSerialization
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.RegistryFixedCodec
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.ExtraCodecs
import net.minecraft.util.random.Weight
import net.minecraft.util.random.WeightedEntry
import net.minecraft.util.random.WeightedRandom
import net.minecraft.world.entity.Entity
import java.util.Optional
import kotlin.jvm.optionals.getOrNull

data class CovenWitchVariant(
    private val innerTexture: ResourceLocation,
    val lastNames: List<Component>,
    val model: Optional<ResourceLocation>,
    val weight: Weight = Weight.of(1),
) {
    val texture: ResourceLocation = innerTexture.withPath { "textures/$it.png" }

    companion object {
        const val AUGUR_NAME = "augur"

        @JvmField
        val AUGUR_MODEL = WitcheryCovens.identifier("${AUGUR_NAME}_witch")

        const val GRANNY_NAME = "granny"

        const val HERMIT_NAME = "hermit"

        @JvmField
        val HERMIT_MODEL = WitcheryCovens.identifier("${HERMIT_NAME}_witch")

        @JvmField
        val DIRECT_CODEC: Codec<CovenWitchVariant> = RecordCodecBuilder.create {
            it.group(
                ResourceLocation.CODEC.fieldOf("texture").forGetter(CovenWitchVariant::innerTexture),
                ExtraCodecs.nonEmptyList(ComponentSerialization.CODEC.listOf()).fieldOf("last_names").forGetter(CovenWitchVariant::lastNames),
                ResourceLocation.CODEC.optionalFieldOf("model").forGetter(CovenWitchVariant::model),
                Weight.CODEC.optionalFieldOf("weight", Weight.of(1)).forGetter(CovenWitchVariant::weight),
            ).apply(it, ::CovenWitchVariant)
        }

        @JvmField
        val REGISTRY = WitcheryCovens.REGISTRIES.syncedData(
            WitcheryCovens.identifier("coven_witch_variant"),
            DIRECT_CODEC,
            DIRECT_CODEC,
        )

        @JvmField
        val CODEC: Codec<Holder<CovenWitchVariant>> = RegistryFixedCodec.create(REGISTRY)

        @JvmField
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, Holder<CovenWitchVariant>> =
            ByteBufCodecs.holderRegistry(REGISTRY)

        @JvmField
        val AUGUR: ResourceKey<CovenWitchVariant> = ResourceKey.create(
            REGISTRY,
            WitcheryCovens.identifier(AUGUR_NAME),
        )

        @JvmField
        val GRANNY: ResourceKey<CovenWitchVariant> = ResourceKey.create(
            REGISTRY,
            WitcheryCovens.identifier(GRANNY_NAME),
        )

        @JvmField
        val HERMIT: ResourceKey<CovenWitchVariant> = ResourceKey.create(
            REGISTRY,
            WitcheryCovens.identifier(HERMIT_NAME),
        )

        @JvmField
        val DEFAULT = AUGUR

        fun selectVariant(entity: Entity): Holder<CovenWitchVariant>? {
            val registry = entity.registryAccess().registryOrThrow(REGISTRY)
            val entries = mutableListOf<WeightedEntry.Wrapper<Holder<CovenWitchVariant>>>()
            var weight = 0

            for (holder in registry.holders()) {
                val entryWeight = holder.value().weight

                entries.add(WeightedEntry.Wrapper(holder, entryWeight))
                weight += entryWeight.asInt()
            }

            return WeightedRandom.getRandomItem(entity.random, entries, weight).getOrNull()?.data()
        }
    }
}

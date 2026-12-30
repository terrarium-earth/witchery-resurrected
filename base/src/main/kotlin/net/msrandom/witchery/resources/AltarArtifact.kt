package net.msrandom.witchery.resources

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.advancements.critereon.BlockPredicate
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.StringRepresentable
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders
import net.msrandom.witchery.WitcheryResurrected
import net.neoforged.neoforge.registries.datamaps.DataMapType
import java.util.*

private val defaultPredicate = BlockPredicate.Builder.block().build()

data class AltarArtifact(
    val group: Optional<ResourceLocation>,
    val recharge: Optional<AltarFactor>,
    val power: Optional<AltarFactor>,
    val range: Optional<AltarFactor>,
    val enhancement: Optional<AltarFactor>,
    val predicate: BlockPredicate,
) {
    constructor(
        group: ResourceLocation? = null,
        recharge: AltarFactor? = null,
        power: AltarFactor? = null,
        range: AltarFactor? = null,
        enhancement: AltarFactor? = null,
        predicate: BlockPredicate = defaultPredicate,
    ) : this(
        Optional.ofNullable(group),
        Optional.ofNullable(recharge),
        Optional.ofNullable(power),
        Optional.ofNullable(range),
        Optional.ofNullable(enhancement),
        predicate,
    )

    companion object {
        @JvmField
        val CODEC: Codec<AltarArtifact> = RecordCodecBuilder.create {
            it.group(
                ResourceLocation.CODEC.optionalFieldOf("group").forGetter(AltarArtifact::group),
                AltarFactor.CODEC.optionalFieldOf("recharge").forGetter(AltarArtifact::recharge),
                AltarFactor.CODEC.optionalFieldOf("power").forGetter(AltarArtifact::power),
                AltarFactor.CODEC.optionalFieldOf("range").forGetter(AltarArtifact::range),
                AltarFactor.CODEC.optionalFieldOf("enhancement").forGetter(AltarArtifact::enhancement),
                BlockPredicate.CODEC.optionalFieldOf("predicate", defaultPredicate).forGetter(AltarArtifact::predicate),
            ).apply(it, ::AltarArtifact)
        }

        @JvmField
        val ITEM_DATA_MAP: DataMapType<Item, AltarArtifact> = DataMapType.builder(
            WitcheryResurrected.identifier("altar_artifact"),
            Registries.ITEM,
            CODEC,
        ).build()

        @JvmField
        val BLOCK_DATA_MAP: DataMapType<Block, AltarArtifact> = DataMapType.builder(
            WitcheryResurrected.identifier("altar_artifact"),
            Registries.BLOCK,
            CODEC,
        ).build()
    }
}

data class AltarFactor(
    val factor: NumberProvider,
    val type: ModificationType = ModificationType.Addition,
) {
    companion object {
        @JvmField
        val CODEC: Codec<AltarFactor> = Codec.withAlternative(
            RecordCodecBuilder.create {
                it.group(
                    NumberProviders.CODEC.fieldOf("factor").forGetter(AltarFactor::factor),
                    ModificationType.CODEC.optionalFieldOf("type", ModificationType.Addition)
                        .forGetter(AltarFactor::type)
                ).apply(it, ::AltarFactor)
            },
            NumberProviders.CODEC.xmap(::AltarFactor, AltarFactor::factor),
        )
    }
}

enum class ModificationType : StringRepresentable {
    Addition,
    Multiplication;

    override fun getSerializedName() = name.lowercase()

    companion object {
        @JvmField
        val CODEC: Codec<ModificationType> = StringRepresentable.fromValues(entries::toTypedArray)
    }
}

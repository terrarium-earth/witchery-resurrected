package net.msrandom.witchery.transformation

import com.mojang.datafixers.util.Either
import com.mojang.serialization.*
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.Holder
import net.minecraft.core.HolderLookup
import net.minecraft.core.HolderSet
import net.minecraft.core.RegistryCodecs
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.RegistryFixedCodec
import net.minecraft.resources.RegistryOps
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.ExtraCodecs
import net.minecraft.util.StringRepresentable
import net.minecraft.world.entity.ai.attributes.Attribute
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.msrandom.witchery.REGISTRIES
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.WitcheryDataExtensions
import net.msrandom.witchery.init.getTraitLevel
import net.msrandom.witchery.init.hasTrait
import net.msrandom.witchery.util.listOrScalarOf
import net.neoforged.neoforge.registries.datamaps.AdvancedDataMapType
import net.neoforged.neoforge.registries.datamaps.DataMapType
import java.util.*
import java.util.stream.Stream
import kotlin.jvm.optionals.getOrNull

private val TRAIT_ATTRIBUTE_MODIFIER_IDS = hashMapOf<Pair<ResourceKey<PlayerTrait>, AttributeModifier.Operation>, ResourceLocation>()

fun Holder<PlayerTrait>.attributeModifierId(operation: AttributeModifier.Operation) =
    TRAIT_ATTRIBUTE_MODIFIER_IDS.computeIfAbsent(unwrapKey().orElseThrow() to operation) { (key, operation) ->
        val id = key.location()

        WitcheryResurrected.identifier("${id.namespace}_player_trait_${id.path}_${operation.serializedName}")
    }

fun formAttributeModifierId(operation: AttributeModifier.Operation) =
    WitcheryResurrected.identifier("player_form_${operation.serializedName}")

fun <T : Any> emptyStringOptionalCodec(codec: Codec<T>): Codec<Optional<T>> = Codec.either(
    codec,
    Codec.STRING.flatXmap({
        if (it.isEmpty()) {
            DataResult.success(Unit)
        } else {
            DataResult.error {
                "Expected value to be either serializable with $codec, or an empty string"
            }
        }
    }, {
        DataResult.success("")
    })
).xmap({
    it.map({ Optional.of(it) }, { Optional.empty() })
}, {
    it.map<Either<T, Unit>> { Either.left(it) }.orElse(Either.right(Unit))
})

// Allow either a ResourceLocation of a registered player form, or an empty string
internal val OPTIONAL_FORM_CODEC: Codec<Optional<Holder<PlayerForm>>> =
    emptyStringOptionalCodec(RegistryFixedCodec.create(PlayerForm.REGISTRY))

private val OPTIONAL_FORM_KEYS = object : Keyable {
    override fun <T> keys(ops: DynamicOps<T>): Stream<T> {
        val base = Stream.of(ops.createString(""))

        val lookup = (ops as? RegistryOps<T>)
            ?.getter(PlayerForm.REGISTRY)
            ?.getOrNull() as? HolderLookup<PlayerForm>
            ?: return base

        return Stream.concat(
            lookup.listElementIds().map { ops.createString(it.location().toString()) },
            base,
        )
    }
}

typealias PlayerTraitStats = Map<Optional<Holder<PlayerForm>>, PlayerTrait.Stats>

val PLAYER_STAT_MAP_CODEC: Codec<PlayerTraitStats> =
    Codec.simpleMap(OPTIONAL_FORM_CODEC, PlayerTrait.Stats.CODEC, OPTIONAL_FORM_KEYS).codec()

data class TraitAttributeModifierData(
    val amount: Double,
    val operation: AttributeModifier.Operation = AttributeModifier.Operation.ADD_VALUE,
) {
    fun traitModifier(trait: Holder<PlayerTrait>) =
        AttributeModifier(trait.attributeModifierId(operation), amount, operation)

    fun formModifier() =
        AttributeModifier(formAttributeModifierId(operation), amount, operation)

    companion object {
        @JvmField
        val MAP_CODEC: MapCodec<TraitAttributeModifierData> = RecordCodecBuilder.mapCodec {
            it.group(
                Codec.DOUBLE.fieldOf("amount").forGetter(TraitAttributeModifierData::amount),
                AttributeModifier.Operation.CODEC.optionalFieldOf("operation", AttributeModifier.Operation.ADD_VALUE)
                    .forGetter(TraitAttributeModifierData::operation),
            ).apply(it, ::TraitAttributeModifierData)
        }

        private val CODEC: Codec<TraitAttributeModifierData> = Codec.withAlternative(MAP_CODEC.codec(), Codec.DOUBLE.xmap(::TraitAttributeModifierData, TraitAttributeModifierData::amount))

        @JvmField
        val LIST_CODEC: Codec<List<TraitAttributeModifierData>> = CODEC.listOrScalarOf(CODEC.listOf(1, AttributeModifier.Operation.entries.size)).validate {
            if (it.map(TraitAttributeModifierData::operation).distinct().size != it.size) {
                DataResult.error { "Same operation used for multiple attribute modifiers of the same attribute" }
            } else {
                DataResult.success(it)
            }
        }
    }
}

open class PlayerTrait @JvmOverloads constructor(val maxLevel: Int = 10) {
    protected open fun clearPerLevelData(player: Player) {}

    open fun levelUp(player: Player, trait: Holder<PlayerTrait>): Boolean {
        val levelMap = WitcheryDataExtensions.playerTraitLevels[player]

        val level = levelMap.getOrDefault(trait, 0)
        val newLevel = (level + 1).coerceAtMost(maxLevel)

        if (newLevel != level) {
            WitcheryDataExtensions.playerTraitLevels[player] =
                levelMap + (trait to newLevel)

            clearPerLevelData(player)

            return true
        }

        return false
    }

    open fun infect(player: Player, trait: Holder<PlayerTrait>): Boolean {
        if (!player.hasTrait(trait)) {
            WitcheryDataExtensions.playerTraitLevels[player] += (trait to 1)

            return true
        }

        return false
    }

    open fun reset(player: Player, trait: Holder<PlayerTrait>) {
        val levelMap = WitcheryDataExtensions.playerTraitLevels[player]

        WitcheryDataExtensions.playerTraitLevels[player] = levelMap - trait

        clearPerLevelData(player)
    }

    open fun setLevel(player: Player, trait: Holder<PlayerTrait>, level: Int): Boolean {
        val currentLevel = player.getTraitLevel(trait)

        if (currentLevel == level) {
            return false
        }

        if (level == 0) {
            reset(player, trait)
        } else if (currentLevel == 0) {
            infect(player, trait)

            val levelMap = WitcheryDataExtensions.playerTraitLevels[player]

            WitcheryDataExtensions.playerTraitLevels[player] = levelMap + (trait to level)
        } else {
            val levelMap = WitcheryDataExtensions.playerTraitLevels[player]

            WitcheryDataExtensions.playerTraitLevels[player] = levelMap + (trait to level)

            clearPerLevelData(player)
        }

        return true
    }

    companion object {
        private val REGISTRY_KEY: ResourceLocation =
            WitcheryResurrected.identifier("player_trait")

        @JvmField
        val REGISTRY = REGISTRIES.builtIn<PlayerTrait>(REGISTRY_KEY)

        @JvmField
        val STATS_DATA_MAP: DataMapType<PlayerTrait, PlayerTraitStats> =
            AdvancedDataMapType.builder<PlayerTraitStats, PlayerTrait>(
                WitcheryResurrected.identifier("stats"),
                ResourceKey.createRegistryKey(REGISTRY_KEY),
                PLAYER_STAT_MAP_CODEC,
            )
                .synced(PLAYER_STAT_MAP_CODEC, true)
                .merger { _, _, valueA, _, valueB ->
                    // TODO Merge modifiers and holdable items as well
                    valueA + valueB
                }
                .build()

        fun Player.levelUp(trait: Holder<PlayerTrait>) = trait.value().levelUp(this, trait)
        fun Player.infect(trait: Holder<PlayerTrait>) = trait.value().infect(this, trait)
        fun Player.resetTrait(trait: Holder<PlayerTrait>) = trait.value().reset(this, trait)
        fun Player.setTraitLevel(trait: Holder<PlayerTrait>, level: Int) = trait.value().setLevel(this, trait, level)
    }

    class Stats(
        val holdableItems: HolderSet<Item>,
        val modifiers: List<Map<Holder<Attribute>, List<TraitAttributeModifierData>>>,
    ) {
        companion object {
            @JvmField
            val CODEC: Codec<Stats> = RecordCodecBuilder.create {
                it.group(
                    RegistryCodecs.homogeneousList(Registries.ITEM)
                        .optionalFieldOf("holdable_items", HolderSet.empty())
                        .forGetter(Stats::holdableItems),
                    ModifiersLevelEntry.CODEC.listOf().fieldOf("stats").forGetter {
                        it.modifiers
                            .withIndex()
                            .filter { it.value.isNotEmpty() }
                            .map { ModifiersLevelEntry(it.index + 1, it.value) }
                    },
                ).apply(it, Stats::from)
            }

            fun from(holdableItems: HolderSet<Item>, modifiers: List<ModifiersLevelEntry>) = Stats(
                holdableItems,
                buildList {
                    for ((level, levelModifiers) in modifiers) {
                        if (level - 1 >= size) {
                            repeat(level - size) {
                                add(emptyMap())
                            }
                        }

                        set(level - 1, levelModifiers)
                    }
                },
            )
        }

        data class ModifiersLevelEntry(
            val level: Int,
            val modifiers: Map<Holder<Attribute>, List<TraitAttributeModifierData>>,
        ) {
            companion object {
                val CODEC: Codec<ModifiersLevelEntry> = RecordCodecBuilder.create {
                    it.group(
                        ExtraCodecs.POSITIVE_INT.fieldOf("level").forGetter(ModifiersLevelEntry::level),
                        Codec.simpleMap(
                            BuiltInRegistries.ATTRIBUTE.holderByNameCodec(),
                            TraitAttributeModifierData.LIST_CODEC,
                            BuiltInRegistries.ATTRIBUTE
                        ).codec().optionalFieldOf("attribute_modifiers", emptyMap())
                            .forGetter(ModifiersLevelEntry::modifiers),
                    ).apply(it, ::ModifiersLevelEntry)
                }
            }
        }
    }
}

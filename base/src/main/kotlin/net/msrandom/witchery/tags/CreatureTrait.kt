@file:JvmName("CreatureTraits")

package net.msrandom.witchery.tags

import com.mojang.logging.LogUtils
import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.Dynamic
import net.minecraft.advancements.critereon.EntityPredicate
import net.minecraft.advancements.critereon.EntityTypePredicate
import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.msrandom.witchery.REGISTRIES
import net.msrandom.witchery.WitcheryResurrected
import net.neoforged.neoforge.registries.datamaps.AdvancedDataMapType
import net.neoforged.neoforge.registries.datamaps.DataMapType
import java.util.*
import java.util.function.Predicate
import kotlin.jvm.optionals.getOrNull
import kotlin.streams.asSequence

operator fun Holder<CreatureTrait>.contains(entity: Entity) = getData(CreatureTrait.PREDICATES)?.test(entity) ?: false

operator fun ResourceKey<CreatureTrait>.contains(entity: Entity) = entity.hasCreatureTrait(this)

@Suppress("TYPE_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
fun Entity.hasCreatureTrait(trait: ResourceKey<CreatureTrait>): Boolean =
    registryAccess()
        .registry(CreatureTrait.REGISTRY)
        .flatMap { it.getHolder(trait) }
        .map { it.contains(this) }
        .orElse(false)

class CreatureTraitPredicates private constructor(private var data: List<LateBound<EntityPredicate>>) : Predicate<Entity>, LateBindable<CreatureTrait> {
    constructor(vararg predicates: EntityPredicate) : this(predicates.map(::LateBound))

    override fun <E : CreatureTrait> bind(entry: Holder.Reference<E>, dataMap: DataMapType<E, *>) {
        for (value in data) {
            value.bind(entry, dataMap) { predicate ->
                val isRecursive = predicate.entityType.getOrNull()?.types?.unwrapKey()?.getOrNull() == entry.value().intercept

                if (isRecursive) {
                    "Type predicate defined to a tag that is intercepted by the same trait. This is recursive and not allowed."
                } else {
                    null
                }
            }
        }
    }

    internal fun merge(other: CreatureTraitPredicates) = CreatureTraitPredicates(data + other.data)

    override fun test(entity: Entity): Boolean {
        val level = entity.level() as? ServerLevel ?: return false

        return data.any {
            it.value?.matches(level, entity.position(), entity) == true
        }
    }

    companion object {
        private val DATA_CODEC = EntityPredicate.CODEC

        @JvmField
        val CODEC: Codec<CreatureTraitPredicates> = LateBound.codec(DATA_CODEC)
            .listOf()
            .xmap(::CreatureTraitPredicates, CreatureTraitPredicates::data)
    }
}

class CreatureTrait(val intercept: Optional<TagKey<EntityType<*>>>) {
    constructor(intercept: TagKey<EntityType<*>>) : this(Optional.of(intercept))
    constructor() : this(Optional.empty())

    companion object {
        @JvmField
        val REGISTRY = REGISTRIES.data(
            WitcheryResurrected.identifier("creature_trait"),
            TagKey.codec(Registries.ENTITY_TYPE)
                .optionalFieldOf("intercept_entity_tag")
                .xmap(::CreatureTrait, CreatureTrait::intercept)
                .codec()
        )

        @JvmField
        val PREDICATES: DataMapType<CreatureTrait, CreatureTraitPredicates> =
            AdvancedDataMapType.builder(
                WitcheryResurrected.identifier("predicate"),
                REGISTRY,
                CreatureTraitPredicates.CODEC,
            )
                .merger { _, _, firstValue, _, secondValue ->
                    firstValue.merge(secondValue)
                }
                .build()

        @JvmStatic
        fun key(id: ResourceLocation): ResourceKey<CreatureTrait> =
            ResourceKey.create(REGISTRY, id)

        @JvmStatic
        fun interceptEntityPredicate(entity: Entity, predicate: EntityTypePredicate): Boolean {
            val tagKey = predicate.types.unwrapKey().getOrNull() ?: return false
            val traits = entity.registryAccess().registry(REGISTRY).getOrNull() ?: return false

            return traits.holders().asSequence().any {
                it.value().intercept.getOrNull() == tagKey && it.contains(entity)
            }
        }
    }
}

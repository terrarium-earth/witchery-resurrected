package net.msrandom.witchery.entity.predicate

import com.mojang.serialization.MapCodec
import net.minecraft.advancements.critereon.EntitySubPredicate
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3

interface EntityCompositeSubPredicate : EntitySubPredicate {
    val subPredicates: List<EntitySubPredicate>

    companion object {
        @JvmField
        val SUB_PREDICATES_CODEC: MapCodec<List<EntitySubPredicate>> = EntitySubPredicate.CODEC.listOf().fieldOf("predicates")
    }

    class And(override val subPredicates: List<EntitySubPredicate>) : EntityCompositeSubPredicate {
        override fun codec() = CODEC

        override fun matches(
            entity: Entity,
            level: ServerLevel,
            position: Vec3?,
        ) = subPredicates.all { it.matches(entity, level, position) }

        companion object {
            @JvmField
            val CODEC: MapCodec<And> = SUB_PREDICATES_CODEC.xmap(::And, And::subPredicates)
        }
    }

    class Or(override val subPredicates: List<EntitySubPredicate>) : EntityCompositeSubPredicate {
        override fun codec() = CODEC

        override fun matches(
            entity: Entity,
            level: ServerLevel,
            position: Vec3?
        ) = subPredicates.any { it.matches(entity, level, position) }

        companion object {
            @JvmField
            val CODEC: MapCodec<Or> = SUB_PREDICATES_CODEC.xmap(::Or, Or::subPredicates)
        }
    }

    class Not(val subPredicate: EntitySubPredicate) : EntitySubPredicate {
        override fun codec() = CODEC

        override fun matches(
            entity: Entity,
            level: ServerLevel,
            position: Vec3?
        ) = !subPredicate.matches(entity, level, position)

        companion object {
            @JvmField
            val CODEC: MapCodec<Not> = EntitySubPredicate.CODEC.fieldOf("predicate").xmap(::Not, Not::subPredicate)
        }
    }
}
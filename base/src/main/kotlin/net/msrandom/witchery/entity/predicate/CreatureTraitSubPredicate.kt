package net.msrandom.witchery.entity.predicate

import com.mojang.serialization.MapCodec
import net.minecraft.advancements.critereon.EntitySubPredicate
import net.minecraft.core.Holder
import net.minecraft.resources.RegistryFixedCodec
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.tags.CreatureTrait
import net.msrandom.witchery.tags.contains

class CreatureTraitSubPredicate(val trait: Holder<CreatureTrait>) : EntitySubPredicate {
    override fun codec() = CODEC

    override fun matches(
        entity: Entity,
        level: ServerLevel,
        position: Vec3?
    ) = trait.contains(entity)

    companion object {
        @JvmField
        val CODEC: MapCodec<CreatureTraitSubPredicate> = RegistryFixedCodec
            .create(CreatureTrait.REGISTRY)
            .xmap(::CreatureTraitSubPredicate, CreatureTraitSubPredicate::trait)
            .fieldOf("trait")
    }
}

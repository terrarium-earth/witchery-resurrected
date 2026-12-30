package net.msrandom.witchery.entity.predicate

import com.mojang.serialization.MapCodec
import net.minecraft.advancements.critereon.EntitySubPredicate
import net.minecraft.core.HolderSet
import net.minecraft.core.RegistryCodecs
import net.minecraft.core.registries.Registries
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.entity.familiar.hasFamiliarPower

class FamiliarPresentSubPredicate(val familiars: HolderSet<EntityType<*>>) : EntitySubPredicate {
    override fun codec() = CODEC

    override fun matches(
        entity: Entity,
        level: ServerLevel,
        position: Vec3?
    ) = entity is Player && entity.hasFamiliarPower(familiars)

    companion object {
        @JvmField
        val CODEC: MapCodec<FamiliarPresentSubPredicate> = RegistryCodecs
            .homogeneousList(Registries.ENTITY_TYPE)
            .fieldOf("powers")
            .xmap(::FamiliarPresentSubPredicate, FamiliarPresentSubPredicate::familiars)
    }
}

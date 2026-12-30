package net.msrandom.witchery.entity.predicate

import com.mojang.serialization.MapCodec
import net.minecraft.advancements.critereon.EntitySubPredicate
import net.minecraft.core.HolderSet
import net.minecraft.core.RegistryCodecs
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.init.WitcheryDataExtensions
import net.msrandom.witchery.transformation.PlayerTrait

class PlayerTraitSubPredicate(val traits: HolderSet<PlayerTrait>) : EntitySubPredicate {
    override fun codec() = CODEC

    override fun matches(
        entity: Entity,
        level: ServerLevel,
        position: Vec3?
    ) = entity is Player && WitcheryDataExtensions.playerTraitLevels[entity].keys.any { traits.contains(it) }

    companion object {
        @JvmField
        val CODEC: MapCodec<PlayerTraitSubPredicate> = RegistryCodecs
            .homogeneousList(PlayerTrait.REGISTRY.key())
            .xmap(::PlayerTraitSubPredicate, PlayerTraitSubPredicate::traits)
            .fieldOf("traits")
    }
}

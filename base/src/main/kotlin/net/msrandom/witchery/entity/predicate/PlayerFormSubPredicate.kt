package net.msrandom.witchery.entity.predicate

import com.mojang.serialization.MapCodec
import net.minecraft.advancements.critereon.EntitySubPredicate
import net.minecraft.core.HolderSet
import net.minecraft.core.RegistryCodecs
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.init.currentForm
import net.msrandom.witchery.transformation.PlayerForm

class PlayerFormSubPredicate(val forms: HolderSet<PlayerForm>) : EntitySubPredicate {
    override fun codec() = CODEC

    override fun matches(
        entity: Entity,
        level: ServerLevel,
        position: Vec3?,
    ) = entity is Player && entity.currentForm?.let { forms.contains(it) } == true

    companion object {
        @JvmField
        val CODEC: MapCodec<PlayerFormSubPredicate> = RegistryCodecs
            .homogeneousList(PlayerForm.REGISTRY)
            .xmap(::PlayerFormSubPredicate, PlayerFormSubPredicate::forms)
            .fieldOf("forms")
    }
}

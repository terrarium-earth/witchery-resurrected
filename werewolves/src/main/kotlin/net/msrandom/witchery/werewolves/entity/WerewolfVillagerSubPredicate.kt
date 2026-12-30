package net.msrandom.witchery.werewolves.entity

import com.mojang.serialization.MapCodec
import net.minecraft.advancements.critereon.EntitySubPredicate
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.werewolves.VillagerWerewolfState
import net.msrandom.witchery.werewolves.extensions.WerewolvesDataExtensions

class WerewolfVillagerSubPredicate : EntitySubPredicate {
    override fun codec() = CODEC

    override fun matches(
        entity: Entity,
        level: ServerLevel,
        position: Vec3?,
    ) = entity is Villager && WerewolvesDataExtensions.WEREWOLF_STATE[entity] != VillagerWerewolfState.None

    companion object {
        @JvmField
        val CODEC: MapCodec<WerewolfVillagerSubPredicate> = MapCodec.unit(::WerewolfVillagerSubPredicate)
    }
}

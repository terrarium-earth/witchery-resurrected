package net.msrandom.witchery.entity.predicate

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.advancements.critereon.EntitySubPredicate
import net.minecraft.advancements.critereon.MinMaxBounds
import net.minecraft.core.HolderSet
import net.minecraft.core.RegistryCodecs
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.init.WitcheryDataExtensions
import net.msrandom.witchery.rite.curse.Curse

class CurseSubPredicate(
    val curses: HolderSet<Curse>,
    val level: MinMaxBounds.Ints,
) : EntitySubPredicate {
    override fun codec() = CODEC

    override fun matches(
        entity: Entity,
        level: ServerLevel,
        position: Vec3?,
    ): Boolean {
        if (entity !is Player) {
            return false
        }

        for ((curse, level) in WitcheryDataExtensions.curses[entity]) {
            if (curse in curses && this.level.matches(level)) {
                return true
            }
        }

        return false
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<CurseSubPredicate> = RecordCodecBuilder.mapCodec { instance ->
            instance.group(
                RegistryCodecs
                    .homogeneousList(Curse.REGISTRY.key())
                    .fieldOf("curses")
                    .forGetter(CurseSubPredicate::curses),
                MinMaxBounds.Ints.CODEC
                    .optionalFieldOf("level", MinMaxBounds.Ints.atLeast(1))
                    .forGetter(CurseSubPredicate::level)
            ).apply(instance, ::CurseSubPredicate)
        }
    }
}

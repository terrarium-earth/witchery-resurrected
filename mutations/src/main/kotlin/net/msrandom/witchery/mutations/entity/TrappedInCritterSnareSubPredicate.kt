package net.msrandom.witchery.mutations.entity

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import net.minecraft.advancements.critereon.EntitySubPredicate
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.mutations.block.BlockCritterSnare
import net.msrandom.witchery.mutations.block.MutationBlocks

class TrappedInCritterSnareSubPredicate(val trapped: Boolean) : EntitySubPredicate {
    override fun codec() = CODEC

    override fun matches(
        entity: Entity,
        level: ServerLevel,
        position: Vec3?,
    ): Boolean {
        val pos = entity.blockPosition()
        val state = level.getBlockState(pos)

        val isTrapped = state.`is`(MutationBlocks.critterSnare) &&
                state.getValue(BlockCritterSnare.CLOSED) &&
                BlockCritterSnare.isTrapped(level, pos, entity)

        return isTrapped == this.trapped
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<TrappedInCritterSnareSubPredicate> = Codec.BOOL.fieldOf("is_trapped")
            .xmap(::TrappedInCritterSnareSubPredicate, TrappedInCritterSnareSubPredicate::trapped)
    }
}

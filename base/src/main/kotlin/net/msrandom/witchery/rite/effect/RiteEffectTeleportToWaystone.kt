package net.msrandom.witchery.rite.effect

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.rite.sacrifice.ItemReferenceIdentifier
import net.msrandom.witchery.rite.sacrifice.ItemRiteSacrifice
import net.msrandom.witchery.util.TeleportationUtil

class RiteEffectTeleportToWaystone(private val target: ItemReferenceIdentifier, radius: Int) : RiteEffectTeleportation(radius) {
    override val type get() = WitcheryRiteEffectTypes.waystoneTransposition

    override fun teleport(level: Level, pos: BlockPos, ritual: ActiveRite): Boolean {
        if (!level.isClientSide) {
            val sacrificedItem = ritual.getContext(ItemRiteSacrifice.Type)?.sacrificedItems[target]
            if (sacrificedItem != null) {
                val waystoneStack = sacrificedItem.stack
                val bounds: AABB = AABB.encapsulatingFullBlocks(pos.offset(-radius, -radius, -radius), pos.offset(radius, radius, radius))
                val list = level.getEntitiesOfClass(Entity::class.java, bounds)
                var sent = false
                for (entity in list) {
                    // TODO (brewing)
                    if (pos.distSqr(entity.blockPosition()) < radius * radius /* && PotionEnderInhibition.canTeleport(entity, 1)*/ && TeleportationUtil.teleport(
                            level,
                            waystoneStack,
                            entity,
                            radius
                        )
                    ) {
                        sent = true
                    }
                }
                return sent
            }
        }
        return false
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<RiteEffectTeleportToWaystone> = RecordCodecBuilder.mapCodec {
            it.group(
                ItemReferenceIdentifier.CODEC.fieldOf("target").forGetter(RiteEffectTeleportToWaystone::target),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("radius", 3).forGetter(RiteEffectTeleportToWaystone::radius),
            ).apply(it, ::RiteEffectTeleportToWaystone)
        }
    }
}

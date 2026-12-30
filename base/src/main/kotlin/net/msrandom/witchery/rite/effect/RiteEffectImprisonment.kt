package net.msrandom.witchery.rite.effect

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.util.Mth
import net.minecraft.util.Unit
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.boss.enderdragon.EnderDragon
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.util.minus

class RiteEffectImprisonment(radius: Int, upkeepPowerCost: Int, costInterval: Int, ticksToLive: Int) : RiteEffectProtectionCircle(radius, upkeepPowerCost, costInterval, ticksToLive) {
    override val type
        get() = WitcheryRiteEffectTypes.imprisonment

    override fun update(level: Level, pos: BlockPos, radius: Int, ticks: Int, rite: ActiveRite) {
        attract(level, pos, radius)
    }

    private fun attract(world: Level, pos: BlockPos, radius: Int) {
        val bounds: AABB = AABB.encapsulatingFullBlocks(pos.offset(-radius, -radius, -radius), pos.offset(radius, radius, radius))
        val list = world.getEntitiesOfClass(PathfinderMob::class.java, bounds)
        for (entity in list) {
            if (pos.distSqr(entity.blockPosition()) < radius * radius) {
                pull(entity, pos, radius)
            }
        }
    }

    private fun pull(entity: Entity, pos: BlockPos, radius: Int) {
        if (entity is Player || entity is EnderDragon) {
            return
        }

        if (pos.distToCenterSqr(entity.position().add(entity.deltaMovement)) < (radius - 1.0f) * (radius - 1.0f)) {
            return
        }

        val offset = pos.center - entity.position()
        var distance = offset.lengthSqr()
        distance *= distance

        if (distance > 1296) {
            return
        }

        var velocityX = (-offset.x * 4.32) / distance
        var velocityY = (-offset.y * 4.32) / distance
        var velocityZ = (-offset.z * 4.32) / distance

        velocityX = Mth.sign(velocityX) * 0.22
        velocityZ = Mth.sign(velocityZ) * 0.22

        if (velocityY > 0.2) {
            velocityY = 0.12
        } else if (velocityY < -0.1) {
            velocityY = 0.12
        }

        val vec = Vec3(velocityX, velocityY, velocityZ).yRot(180.0f)
        entity.setDeltaMovement(vec.x, 0.0, vec.z)
    }

    companion object {
        val CODEC: MapCodec<RiteEffectImprisonment> = RecordCodecBuilder.mapCodec {
            it.group(
                Codec.INT.optionalFieldOf("radius", 4).forGetter(RiteEffectImprisonment::radius),
                Codec.INT.optionalFieldOf("power", 4).forGetter(RiteEffectImprisonment::upkeepPowerCost),
                Codec.INT.optionalFieldOf("power_draw_interval", 5).forGetter(RiteEffectImprisonment::costInterval),
                Codec.INT.optionalFieldOf("lifetime", 0).forGetter(RiteEffectImprisonment::ticksToLive)
            ).apply(it, ::RiteEffectImprisonment)
        }
    }
}

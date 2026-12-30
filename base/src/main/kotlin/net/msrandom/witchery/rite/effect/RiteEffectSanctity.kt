package net.msrandom.witchery.rite.effect

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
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
import net.msrandom.witchery.util.plus
import kotlin.math.pow

class RiteEffectSanctity(radius: Int, upkeepPowerCost: Int, costInterval: Int, lifetime: Int) : RiteEffectProtectionCircle(radius, upkeepPowerCost, costInterval, lifetime) {
    override val type
        get() = WitcheryRiteEffectTypes.sanctity

    override fun update(level: Level, pos: BlockPos, radius: Int, ticks: Int, rite: ActiveRite) {
        val bounds = AABB.encapsulatingFullBlocks(pos.offset(-radius, -radius, -radius), pos.offset(radius, radius, radius))
        val list = level.getEntitiesOfClass(PathfinderMob::class.java, bounds)
        for (entity in list) {
            if (pos.distSqr(entity.blockPosition()) < radius * radius) {
                push(entity, pos)
            }
        }
    }

    companion object {
        val CODEC: MapCodec<RiteEffectSanctity> = RecordCodecBuilder.mapCodec {
            it.group(
                Codec.INT.optionalFieldOf("radius", 4).forGetter(RiteEffectSanctity::radius),
                Codec.INT.optionalFieldOf("power", 4).forGetter(RiteEffectSanctity::upkeepPowerCost),
                Codec.INT.optionalFieldOf("power_draw_interval", 5).forGetter(RiteEffectSanctity::costInterval),
                Codec.INT.optionalFieldOf("lifetime", 0).forGetter(RiteEffectSanctity::ticksToLive)
            ).apply(it, ::RiteEffectSanctity)
        }

        @JvmOverloads
        @JvmStatic
        fun push(entity: Entity, pos: BlockPos, restricted: Boolean = true) {
            if (!restricted || entity !is Player && entity !is EnderDragon) {
                val xOffset = pos.x - entity.x
                val yOffset = pos.y - entity.y
                val zOffset = pos.z - entity.z
                var length = xOffset * xOffset + yOffset * yOffset + zOffset * zOffset
                length *= length

                if (length <= 6.0.pow(4.0)) {
                    var x: Double = -(xOffset * 0.02 / length) * 6.0.pow(3.0)
                    var y: Double = -(yOffset * 0.02 / length) * 6.0.pow(3.0)
                    var z: Double = -(zOffset * 0.02 / length) * 6.0.pow(3.0)
                    if (x > 0.0) {
                        x = 0.22
                    } else if (x < 0.0) {
                        x = -0.22
                    }
                    if (y > 0.2) {
                        y = 0.12
                    } else if (y < -0.1) {
                        y = 0.12
                    }
                    if (z > 0.0) {
                        z = 0.22
                    } else if (z < 0.0) {
                        z = -0.22
                    }
                    entity.deltaMovement += Vec3(x, y, z)
                }
            }
        }
    }
}

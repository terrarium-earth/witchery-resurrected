package net.msrandom.witchery.rite.effect

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.rite.RiteStep
import org.apache.commons.lang3.mutable.MutableInt

class SkyWrathRiteEffect(private val minRadius: Int, private val maxRadius: Int, private val bolts: Int) : RiteEffect<MutableInt>() {
    override val type
        get() = WitcheryRiteEffectTypes.skyWrath

    override val runInterval: Int
        get() = 30

    override fun initialContext(
        level: Level
    ) = MutableInt()

    override fun update(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite, context: MutableInt): RiteStep.Result {
        when (ticks / runInterval) {
            0, 1 -> {
                spawnBolt(level, pos)
            }

            2 -> {
                spawnBolt(level, pos)
                spawnBolt(level, pos)
            }

            3 -> {
                if (level is ServerLevel && !level.isThundering) {
                    val i = (300 + level.random.nextInt(600)) * 20
                    level.setWeatherParameters(0, i, true, true)
                }
                spawnBolt(level, pos)
            }

            else -> {
                repeat(level.random.nextInt(4)) {
                    spawnBolt(level, pos)

                    if (it > 0) {
                        context.increment()
                    }
                }
            }
        }

        return if (context.value + 5 < bolts) {
            RiteStep.Result.Ongoing
        } else {
            RiteStep.Result.Complete
        }
    }

    private fun spawnBolt(level: Level, pos: BlockPos) {
        spawnBolt(level, pos, maxRadius, minRadius)
    }

    companion object {
        val CODEC: MapCodec<SkyWrathRiteEffect> = RecordCodecBuilder.mapCodec {
            it.group(
                Codec.INT.fieldOf("min_radius").forGetter(SkyWrathRiteEffect::minRadius),
                Codec.INT.fieldOf("max_radius").forGetter(SkyWrathRiteEffect::maxRadius),
                Codec.INT.fieldOf("bolts").forGetter(SkyWrathRiteEffect::bolts)
            ).apply(it, ::SkyWrathRiteEffect)
        }

        @JvmStatic
        fun spawnBolt(level: Level, pos: BlockPos, maxRadius: Int, minRadius: Int) {
            val activeRadius = maxRadius - minRadius
            var dx = level.random.nextInt(activeRadius * 2 + 1)
            if (dx > activeRadius) {
                dx += minRadius * 2
            }

            val x = pos.x - maxRadius + dx

            var dz = level.random.nextInt(activeRadius * 2 + 1)
            if (dz > activeRadius) {
                dz += minRadius * 2
            }

            val z = pos.z - maxRadius + dz

            val bolt = EntityType.LIGHTNING_BOLT.create(level)!!
            bolt.moveTo(x.toDouble(), pos.y.toDouble(), z.toDouble())
            level.addFreshEntity(bolt)
        }
    }

    object Type : RiteEffectType<MutableInt, SkyWrathRiteEffect> {
        private val contextCodec = Codec.INT.xmap(::MutableInt, MutableInt::getValue)

        override fun codec() = CODEC

        override fun contextCodec(): Codec<MutableInt> = contextCodec
    }
}

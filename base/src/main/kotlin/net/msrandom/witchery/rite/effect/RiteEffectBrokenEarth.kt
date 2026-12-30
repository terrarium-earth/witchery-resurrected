package net.msrandom.witchery.rite.effect

import com.mojang.datafixers.util.Pair
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.level.Level
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.rite.effect.RiteEffectBrokenEarth.Context
import net.msrandom.witchery.rite.sacrifice.ItemReferenceIdentifier
import net.msrandom.witchery.rite.sacrifice.ItemRiteSacrifice
import net.msrandom.witchery.util.CircleUtils
import net.msrandom.witchery.util.allowedToSet
import net.msrandom.witchery.util.component1
import net.msrandom.witchery.util.component2
import java.util.Optional
import kotlin.math.atan2

class RiteEffectBrokenEarth(
    private val foci: ItemReferenceIdentifier,
    private val length: Int,
    private val width: Int,
    private val depth: Int
) : RiteEffect<Context>() {
    override val type
        get() = WitcheryRiteEffectTypes.brokenEarth

    override val runInterval: Int
        get() = 1

    override fun initialContext(level: Level) = Context()

    override fun update(
        level: Level,
        pos: BlockPos,
        ticks: Int,
        ritual: ActiveRite,
        context: Context,
    ): RiteStep.Result {
        if (ticks < 20) {
            return RiteStep.Result.Ongoing
        }

        // TODO Throw error on data loading if reference is unresolvable
        val foci = ritual.getContext(ItemRiteSacrifice.Type)?.sacrificedItems[foci] ?: return RiteStep.Result.Abort

        context.start(pos, foci.location)

        return RiteStep.Result.Upkeep
    }

    override fun upkeep(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite, context: Context): RiteStep.UpkeepResult {
        val circlePos = context.move(level, ticks)

        val extraWidth = if (ritual.covenSize > 2) {
            2
        } else {
            0
        }

        val width = width + extraWidth

        val extraRadius = if (level.random.nextInt(3) == 0) {
            1
        } else {
            0
        }

        val radius = width + extraRadius
        val depth = depth - level.random.nextInt(5) + 2
        val player = ritual.findInitiatingPlayer(level)

        CircleUtils.filled(radius) { x, z ->
            for (d in 0 until depth) {
                val p = circlePos.offset(x, -d, z)

                if (level.allowedToSet(player, true, p)) {
                    level.removeBlock(p, false)
                }
            }
        }

        return if ((ticks / runInterval) >= length - 7) {
            RiteStep.UpkeepResult.Complete
        } else {
            RiteStep.UpkeepResult.Ongoing
        }
    }

    object Type : RiteEffectType<Context, RiteEffectBrokenEarth> {
        override fun codec() = CODEC
        override fun contextCodec() = Context.CODEC
    }

    class Context(private var inner: Optional<Pair<BlockPos, Direction>> = Optional.empty<Pair<BlockPos, Direction>>()) {
        fun start(ritePos: BlockPos, location: BlockPos) {
            inner = Optional.of(Pair.of(ritePos.below(), Direction.getFromHeading(ritePos, location)))
        }

        fun move(level: Level, ticks: Int): BlockPos {
            var (pos, direction) = inner.get()

            val bound = (28.0 - (ticks * 0.5)).coerceAtLeast(6.0).toInt()

            when (level.random.nextInt(bound)) {
                0 -> direction = direction.left
                1 -> direction = direction.right
            }

            pos = pos.offset(direction.x, 0, direction.z)
            inner = Optional.of(Pair.of(pos, direction))

            return pos
        }

        companion object {
            @JvmField
            val CODEC: Codec<Context> = ExtraCodecs.optionalEmptyMap(
                Codec.mapPair(
                    BlockPos.CODEC.fieldOf("Pos"),
                    Direction.CODEC.fieldOf("Direction"),
                ).codec()
            ).xmap(::Context, Context::inner)
        }
    }

    enum class Direction(val x: Int, val z: Int) {
        SOUTH_WEST(-1, 1),
        WEST(-1, 0),
        NORTH_WEST(-1, -1),
        NORTH(0, -1),
        NORTH_EAST(1, -1),
        EAST(1, 0),
        SOUTH_EAST(1, 1),
        SOUTH(0, 1),
        ;

        val left
            get() = if (ordinal == 0) {
                entries[entries.size - 1]
            } else {
                entries[ordinal - 1]
            }

        val right
            get() = if (ordinal == entries.size - 1) {
                entries[0]
            } else {
                entries[ordinal + 1]
            }

        companion object {
            @JvmField
            val CODEC: Codec<Direction> = Codec.BYTE.xmap({ Direction.entries[it.toInt()] }, { it.ordinal.toByte() })

            fun getFromHeading(original: BlockPos, destination: BlockPos): Direction {
                val x = (original.x - destination.x).toDouble()
                val z = (original.z - destination.z).toDouble()
                val yaw = Math.toDegrees(atan2(z, x))

                return when {
                    yaw > -22.5 && yaw <= 22.5 -> WEST
                    yaw > 22.5 && yaw <= 67.5 -> NORTH_WEST
                    yaw > 67.5 && yaw <= 112.5 -> NORTH
                    yaw > 112.5 && yaw <= 157.5 -> NORTH_EAST
                    yaw > 157.5 || yaw <= -157.5 -> EAST
                    yaw > -157.5 && yaw <= -112.5 -> SOUTH_EAST
                    yaw > -112.5 && yaw <= -67.5 -> SOUTH
                    else -> SOUTH_WEST
                }
            }
        }
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<RiteEffectBrokenEarth> = RecordCodecBuilder.mapCodec {
            it.group(
                ItemReferenceIdentifier.CODEC.fieldOf("foci").forGetter(RiteEffectBrokenEarth::foci),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("length", 60).forGetter(RiteEffectBrokenEarth::length),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("width", 1).forGetter(RiteEffectBrokenEarth::width),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("depth", 10).forGetter(RiteEffectBrokenEarth::depth),
            ).apply(it, ::RiteEffectBrokenEarth)
        }
    }
}

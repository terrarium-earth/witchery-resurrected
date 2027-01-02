package net.msrandom.witchery.symbology.spell

import net.msrandom.witchery.symbology.WitcherySymbology
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import io.netty.buffer.ByteBuf
import net.minecraft.core.Direction
import net.minecraft.core.Registry
import net.minecraft.core.RegistryAccess
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.ExtraCodecs
import net.minecraft.util.StringRepresentable
import net.msrandom.witchery.spell.SpellEffect
import net.msrandom.witchery.symbology.SymbologyConfig
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs
import java.util.Optional
import kotlin.math.abs

class SpellSymbol(
    val result: SpellEffect,
    private val internalLevel: Int,
    val strokes: StrokeArray,
    val isHidden: Boolean,
    val extraConnection: Optional<MysticBranchDirection>,
) {
    // TODO Make json include actual level and change level codec to ExtraCodecs.POSITIVE_INT
    val level: Int
        get() = internalLevel + 1

    companion object {
        @JvmField
        val CODEC: Codec<SpellSymbol> = RecordCodecBuilder.create {
            it.group(
                SpellEffect.REGISTRY.byNameCodec().fieldOf("result").forGetter(SpellSymbol::result),
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("level", 0).forGetter(SpellSymbol::internalLevel),
                StrokeArray.CODEC.fieldOf("strokes").forGetter(SpellSymbol::strokes),
                Codec.BOOL.optionalFieldOf("hidden", false).forGetter(SpellSymbol::isHidden),
                MysticBranchDirection.CODEC.optionalFieldOf("extra_connection").forGetter(SpellSymbol::extraConnection),
            ).apply(it, ::SpellSymbol)
        }

        @JvmField
        val REGISTRY = WitcherySymbology.REGISTRIES.syncedData(WitcherySymbology.identifier("spell_symbol"), CODEC, CODEC)

        @JvmStatic
        fun getEffect(registryAccess: RegistryAccess, strokes: StrokeArray) =
            getEffect(registryAccess.registryOrThrow(REGISTRY), strokes)

        @JvmStatic
        fun getEffect(registry: Registry<SpellSymbol>, strokes: StrokeArray): SpellSymbol? {
            // TODO Cache
            for (symbol in registry) {
                if (symbol.strokes.matches(strokes)) {
                    return symbol
                }
            }

            return null
        }
    }
}

data class StrokeArray(val array: ByteArray) : Iterable<MysticBranchDirection> {
    val isEmpty
        get() = array.isEmpty()
    val size
        get() = array.size

    constructor(strokes: List<MysticBranchDirection>) : this(strokes.map { it.ordinal.toByte() }.toByteArray())

    operator fun get(index: Int) = MysticBranchDirection.VALUES[array[index].toInt()]

    fun matches(other: StrokeArray): Boolean {
        var thisIndex = 0
        var otherIndex = 0

        while (true) {
            if (thisIndex >= size)
                return true

            if (otherIndex >= other.size) return false

            val toMatch = this[thisIndex]
            val stroke = other[otherIndex]

            if (stroke == toMatch) {
                ++thisIndex
                ++otherIndex
            } else {
                return false
            }
        }
    }

    override fun iterator() = object : Iterator<MysticBranchDirection> {
        val handle = array.iterator()

        override fun hasNext() = handle.hasNext()
        override fun next() = MysticBranchDirection.VALUES[handle.nextByte().toInt()]
    }

    override fun hashCode(): Int {
        var hash = 1
        for (b in array.reversed()) {
            hash = 31 * hash + b
        }
        return hash
    }

    override fun equals(other: Any?) = other is StrokeArray && other.array contentEquals array

    companion object {
        @JvmField
        val CODEC: Codec<StrokeArray> = MysticBranchDirection.CODEC.listOf().xmap(::StrokeArray, StrokeArray::toList)

        @JvmField
        val STREAM_CODEC: StreamCodec<ByteBuf, StrokeArray> = NeoForgeStreamCodecs.lazy {
            ByteBufCodecs.byteArray(SymbologyConfig.maxBranchStrokes).map(::StrokeArray, StrokeArray::array)
        }
    }
}

enum class MysticBranchDirection(val x: Int, val y: Int) : StringRepresentable {
    UP(0, 1),
    DOWN(0, -1),
    RIGHT(-1, 0),
    LEFT(1, 0);

    val axis: Direction.Axis
        get() = if (y != 0) {
            Direction.Axis.Y
        } else {
            Direction.Axis.X
        }

    val opposite get() = when (this) {
        UP -> DOWN
        DOWN -> UP
        RIGHT -> LEFT
        LEFT -> RIGHT
    }

    override fun getSerializedName() = name.lowercase()
    override fun toString() = serializedName

    companion object {
        @JvmField
        val VALUES = entries.toTypedArray()

        @JvmField
        val CODEC: Codec<MysticBranchDirection> = StringRepresentable.fromValues(entries::toTypedArray)

        @JvmStatic
        fun byAngle(pitchDiff: Float, yawDiff: Float): MysticBranchDirection? {
            if (abs(abs(pitchDiff) - abs(yawDiff)) < 0.01) {
                return null
            }

            return if (abs(pitchDiff) > abs(yawDiff)) {
                if (pitchDiff < 0) {
                    DOWN
                } else {
                    UP
                }
            } else {
                if (yawDiff < 0) {
                    RIGHT
                } else {
                    LEFT
                }
            }
        }
    }
}

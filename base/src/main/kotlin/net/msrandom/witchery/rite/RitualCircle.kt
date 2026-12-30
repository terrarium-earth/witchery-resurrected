package net.msrandom.witchery.rite

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import it.unimi.dsi.fastutil.ints.Int2ObjectMap
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.level.block.Block

data class RitualCircle(val glyph: Block, val size: Int) {
    fun asTag() = CompoundTag().also {
        it.putString("Glyph", BuiltInRegistries.BLOCK.getKey(glyph).toString())
        it.putInt("Size", size)
    }

    companion object {
        private val CACHE = hashMapOf<Block, Int2ObjectMap<RitualCircle>>()

        const val UNIT = 0

        const val CAULDRON_SMALL = 1
        const val CAULDRON_MEDIUM = 3
        const val CAULDRON_BIG = 5

        const val RITUAL_SMALL = 2
        const val RITUAL_MEDIUM = 4
        const val RITUAL_BIG = 6

        @JvmField
        val CODEC: Codec<RitualCircle> = RecordCodecBuilder.create {
            it.group(
                BuiltInRegistries.BLOCK.byNameCodec().fieldOf("glyph").forGetter(RitualCircle::glyph),
                ExtraCodecs.NON_NEGATIVE_INT.fieldOf("size").forGetter(RitualCircle::size),
            ).apply(it, ::get)
        }

        @JvmField
        @Deprecated("Once rites are datagenned, we should replace this and just use CODEC as there is no reason to limit what circle sizes work")
        val RITE_CODEC: Codec<RitualCircle> = RecordCodecBuilder.create {
            it.group(
                BuiltInRegistries.BLOCK.byNameCodec().fieldOf("glyph").forGetter(RitualCircle::glyph),
                ExtraCodecs.POSITIVE_INT.xmap({ it * 2 }, { it / 2 }).fieldOf("size").forGetter(RitualCircle::size),
            ).apply(it, ::get)
        }

        @JvmStatic
        operator fun get(glyph: Block, size: Int): RitualCircle =
            with(CACHE.computeIfAbsent(glyph) { Int2ObjectOpenHashMap() }) {
                get(size) ?: RitualCircle(glyph, size).also { this[size] = it }
            }

        @JvmStatic
        fun unit(glyph: Block) = get(glyph, UNIT)

        @JvmStatic
        fun ritualSmall(glyph: Block) = get(glyph, RITUAL_SMALL)

        @JvmStatic
        fun ritualMedium(glyph: Block) = get(glyph, RITUAL_MEDIUM)

        @JvmStatic
        fun ritualBig(glyph: Block) = get(glyph, RITUAL_BIG)

        @JvmStatic
        fun cauldronSmall(glyph: Block) = get(glyph, CAULDRON_SMALL)

        @JvmStatic
        fun cauldronMedium(glyph: Block) = get(glyph, CAULDRON_MEDIUM)

        @JvmStatic
        fun cauldronBig(glyph: Block) = get(glyph, CAULDRON_BIG)

        // TODO Use codec for NBT
        @JvmStatic
        fun fromTag(tag: CompoundTag) =
            with(tag) {
                val glyphId = ResourceLocation.parse(getString("Glyph"))
                val glyph = BuiltInRegistries.BLOCK[glyphId]
                val size = getInt("Size")

                RitualCircle[glyph, size]
            }
    }
}

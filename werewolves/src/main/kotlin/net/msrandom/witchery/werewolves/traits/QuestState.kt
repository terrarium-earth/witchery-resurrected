package net.msrandom.witchery.werewolves.traits;

import com.mojang.datafixers.util.Either
import com.mojang.datafixers.util.Unit
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.util.StringRepresentable
import net.minecraft.world.level.ChunkPos
import net.neoforged.neoforge.common.util.NeoForgeExtraCodecs

private val CHUNK_POS_CODEC = RecordCodecBuilder.create {
    it.group(
        Codec.INT.fieldOf("X").forGetter(ChunkPos::x),
        Codec.INT.fieldOf("Z").forGetter(ChunkPos::z),
    ).apply(it, ::ChunkPos)
}

enum class GenericQuestState : StringRepresentable {
    NOT_STATED,
    STARTED,
    COMPLETE;

    override fun getSerializedName() = name.lowercase()
}

sealed interface HowlQuestState {
    object NotStarted : HowlQuestState
    class Started(val chunks: MutableSet<ChunkPos>) : HowlQuestState

    companion object {
        @JvmField
        val CODEC: Codec<HowlQuestState> =
            Codec.either(
                Codec.EMPTY.codec(),
                NeoForgeExtraCodecs.setOf(CHUNK_POS_CODEC),
            ).xmap({
                it.map({ NotStarted }, ::Started)
            }, {
                when (it) {
                    NotStarted -> Either.left(Unit.INSTANCE)
                    is Started -> Either.right(it.chunks)
                }
            }
        )
    }
}

package net.msrandom.witchery.block.wood

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.REGISTRIES
import net.msrandom.witchery.WitcheryResurrected

data class WoodFamily(val log: Block, val leaves: Block, val other: Set<Block>) {
    val associated = setOf(log, leaves) + other

    constructor(log: Block, leaves: Block, other: List<Block>): this(log, leaves, other.toSet())

    companion object {
        @JvmField
        val CODEC: Codec<WoodFamily> = RecordCodecBuilder.create<WoodFamily> { instance ->
            instance.group(
                BuiltInRegistries.BLOCK.byNameCodec().fieldOf("log").forGetter(WoodFamily::log),
                BuiltInRegistries.BLOCK.byNameCodec().fieldOf("leaves").forGetter(WoodFamily::leaves),
                BuiltInRegistries.BLOCK.byNameCodec().listOf().fieldOf("other").forGetter { it.other.toList() },
            ).apply(instance, ::WoodFamily)
        }

        @JvmField
        val REGISTRY = REGISTRIES.data(WitcheryResurrected.identifier("wood_family"), CODEC)
    }
}

package net.msrandom.witchery.dreams.world

import com.mojang.datafixers.util.Pair
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet
import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.biome.Climate
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.dimension.LevelStem
import net.msrandom.witchery.util.component1
import net.msrandom.witchery.util.component2

data class SpiritWorldBiomeSourceTarget(
    val stem: ResourceKey<LevelStem>,
    val blockReplacement: Map<BlockState, BlockState>,
    val biomes: Climate.ParameterList<Holder<Biome>>,
    val fluid: BlockState,
) {
    val allowedBiomes = biomes
        .values()
        .mapTo(ReferenceOpenHashSet()) { it.second }

    fun isBiomeAllowed(biome: Holder<Biome>) = biome in allowedBiomes

    companion object {
        @JvmField
        val CODEC: Codec<SpiritWorldBiomeSourceTarget> = RecordCodecBuilder.create {
            it.group(
                ResourceKey.codec(Registries.LEVEL_STEM).fieldOf("dimension")
                    .forGetter(SpiritWorldBiomeSourceTarget::stem),
                Codec.mapPair(BlockState.CODEC.fieldOf("from"), BlockState.CODEC.fieldOf("to"))
                    .codec()
                    .listOf()
                    .xmap(
                        {
                            it.associate { (from, to) -> from to to }
                        },
                        {
                            it.toList().map { (from, to) -> Pair.of(from, to) }
                        }
                    ).optionalFieldOf("block_replacements", emptyMap()).forGetter(SpiritWorldBiomeSourceTarget::blockReplacement),
                Climate.ParameterList.codec(Biome.CODEC.fieldOf("biome")).fieldOf("biomes").forGetter(SpiritWorldBiomeSourceTarget::biomes),
                BlockState.CODEC.fieldOf("fluid").forGetter(SpiritWorldBiomeSourceTarget::fluid)
            ).apply(it, ::SpiritWorldBiomeSourceTarget)
        }
    }
}

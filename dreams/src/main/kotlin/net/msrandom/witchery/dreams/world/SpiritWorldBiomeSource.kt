package net.msrandom.witchery.dreams.world

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.biome.BiomeSource
import net.minecraft.world.level.biome.Climate
import net.minecraft.world.level.biome.MultiNoiseBiomeSource
import net.minecraft.world.level.dimension.LevelStem
import java.util.stream.Stream

class SpiritWorldBiomeSource internal constructor(
    private val primary: ResourceKey<LevelStem>,
    private val sources: List<SpiritWorldBiomeSourceTarget>,
    private val cache: ChunkGeneratorDimensionCache,
) : BiomeSource() {
    private val inner by lazy(LazyThreadSafetyMode.NONE) {
        val original = cache[primary].biomeSource

        if (original !is MultiNoiseBiomeSource) {
            return@lazy original
        }

        MultiNoiseBiomeSource.createFromList(
            Climate.ParameterList(
                sources.flatMap {
                    it.biomes.values()
                } + original.parameters().values()
            )
        )
    }

    constructor(
        primary: ResourceKey<LevelStem>,
        sources: List<SpiritWorldBiomeSourceTarget>,
    ) : this(primary, sources, ChunkGeneratorDimensionCache())

    override fun codec() = CODEC

    override fun collectPossibleBiomes() = inner.possibleBiomes().stream()

    override fun getNoiseBiome(
        x: Int,
        y: Int,
        z: Int,
        sampler: Climate.Sampler,
    ) = inner.getNoiseBiome(x, y, z, sampler)

    companion object {
        @JvmField
        val CODEC: MapCodec<SpiritWorldBiomeSource> = RecordCodecBuilder.mapCodec {
            it.group(
                ResourceKey.codec(Registries.LEVEL_STEM).fieldOf("primary").forGetter(SpiritWorldBiomeSource::primary),
                SpiritWorldBiomeSourceTarget.CODEC.listOf().fieldOf("delegates").forGetter(SpiritWorldBiomeSource::sources),
            ).apply(it, ::SpiritWorldBiomeSource)
        }
    }
}

package net.msrandom.witchery.dreams.world

import com.mojang.datafixers.util.Either
import net.minecraft.core.Holder
import net.minecraft.core.HolderOwner
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.TagKey
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.dimension.LevelStem
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings
import net.minecraft.world.level.levelgen.SurfaceRules
import java.util.Optional
import java.util.function.Predicate
import java.util.stream.Stream
import kotlin.jvm.optionals.getOrNull

internal class OverlayNoiseGeneratorSettingsHolder(
    private val sourceCache: ChunkGeneratorDimensionCache,
    private val overworldLevelStem: ResourceKey<LevelStem>,
    private val sources: List<SpiritWorldBiomeSourceTarget>,
) : Holder<NoiseGeneratorSettings> {
    private val value by lazy(LazyThreadSafetyMode.NONE) {
        // TODO Pick first valid noise settings, if it's not the primary one then append the primary one at the end
        //  This is to support flat worlds
        val settingsHolder =
            (sourceCache[overworldLevelStem] as? NoiseBasedChunkGenerator)?.generatorSettings()
                ?: return@lazy NoiseGeneratorSettings.dummy()

        val settings = settingsHolder.value()

        val extraRules = sources.mapNotNull {
            val settings = (sourceCache[it.stem] as? NoiseBasedChunkGenerator)?.generatorSettings()?.value() ?: return@mapNotNull null

            val keys = it.allowedBiomes.map {
                it.key!!
            }

            val conditionalRule = SurfaceRules.ifTrue(
                SurfaceRules.isBiome(*keys.toTypedArray()),
                settings.surfaceRule(),
            )

            if (it.blockReplacement.isEmpty()) {
                conditionalRule
            } else {
                object : SurfaceRules.RuleSource {
                    override fun codec() = throw UnsupportedOperationException()

                    override fun apply(t: SurfaceRules.Context): SurfaceRules.SurfaceRule {
                        val rule = conditionalRule.apply(t)

                        return object : SurfaceRules.SurfaceRule {
                            override fun tryApply(
                                x: Int,
                                y: Int,
                                z: Int
                            ): BlockState? {
                                val state = rule.tryApply(x, y, z) ?: return null
                                return it.blockReplacement.getOrDefault(state, state)
                            }
                        }
                    }
                }
            }
        }

        NoiseGeneratorSettings(
            settings.noiseSettings,
            settings.defaultBlock,
            settings.defaultFluid,
            settings.noiseRouter,
            SurfaceRules.sequence(
                *extraRules.toTypedArray(),
                settings.surfaceRule,
            ),
            settings.spawnTarget,
            settings.seaLevel,
            settings.disableMobGeneration,
            settings.aquifersEnabled,
            settings.oreVeinsEnabled,
            settings.useLegacyRandomSource,
        )
    }

    override fun value() = value

    override fun isBound() = true
    override fun `is`(location: ResourceLocation) = false
    override fun `is`(resourceKey: ResourceKey<NoiseGeneratorSettings>) = false
    override fun `is`(predicate: Predicate<ResourceKey<NoiseGeneratorSettings>>) = false
    override fun `is`(tagKey: TagKey<NoiseGeneratorSettings>) = false
    override fun `is`(holder: Holder<NoiseGeneratorSettings>) = false
    override fun tags(): Stream<TagKey<NoiseGeneratorSettings>> = Stream.empty()
    override fun unwrap(): Either<ResourceKey<NoiseGeneratorSettings>, NoiseGeneratorSettings> = Either.right(value())
    override fun unwrapKey() = Optional.empty<ResourceKey<NoiseGeneratorSettings>>()
    override fun kind() = Holder.Kind.DIRECT
    override fun canSerializeIn(owner: HolderOwner<NoiseGeneratorSettings>) = false
}

package net.msrandom.witchery.cauldron

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap
import net.minecraft.core.Holder
import net.minecraft.core.HolderSet
import net.minecraft.core.RegistryCodecs
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.tags.LateBound
import net.neoforged.neoforge.registries.datamaps.DataMapType
import java.util.Optional
import java.util.function.ToIntFunction
import kotlin.jvm.optionals.getOrNull

object BrewItemDataManager {
    private val missingColorCache = Object2IntOpenHashMap<Item>()

    private fun getData(key: Item) = key.builtInRegistryHolder().getData(BrewItemData.DATA_MAP)?.value

    fun requiredHeatSources(key: Item) = getData(key)?.heatSources?.getOrNull()

    fun getPower(key: Item) = getData(key)?.power ?: 0

    fun getColor(key: Item) = getData(key)?.color?.getOrNull() ?: missingColorCache.computeIfAbsent(
        key,
        ToIntFunction(::generateColor),
    )

    fun getSplashEffects(key: Item): SplashEffects = getData(key)?.splashEffects ?: SplashEffects.DEFAULT

    private fun generateColor(key: Item): Int {
        val hashColor = BuiltInRegistries.ITEM.getKey(key).hashCode()
        val alpha = hashColor shr 24
        var spreadAlpha = 0

        repeat(8) {
            val mask = 1 shl it

            if ((alpha and mask) > 0) {
                val shift = it * 3 + 1
                val spreadMask = 1 shl shift
                spreadAlpha = spreadAlpha or spreadMask
            }
        }

        return hashColor and 0xFFFFFF xor spreadAlpha
    }

    data class SplashEffects(
        val particle: ParticleOptions = ParticleTypes.SMOKE,
        val sound: Holder<SoundEvent> = DEFAULT_SOUND,
    ) {
        companion object {
            private val DEFAULT_SOUND = BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.PLAYER_SPLASH)

            @JvmField
            val DEFAULT = SplashEffects()

            @JvmField
            val CODEC: MapCodec<SplashEffects> = RecordCodecBuilder.mapCodec {
                it.group(
                    ParticleTypes.CODEC.optionalFieldOf("particle", ParticleTypes.SPLASH).forGetter(SplashEffects::particle),
                    SoundEvent.CODEC.optionalFieldOf("sound", DEFAULT_SOUND).forGetter(SplashEffects::sound),
                ).apply(it, ::SplashEffects)
            }
        }
    }

    data class BrewItemData(
        val color: Optional<Int>,
        val power: Int = 0,
        val heatSources: Optional<HolderSet<Block>> = Optional.empty(),
        val splashEffects: SplashEffects,
    ) {
        constructor(
            color: Int,
            power: Int = 0,
            heatSources: Optional<HolderSet<Block>> = Optional.empty(),
            splashEffects: SplashEffects,
        ): this(Optional.of(color), power, heatSources, splashEffects)

        companion object {
            @JvmField
            val CODEC: Codec<BrewItemData> = RecordCodecBuilder.create {
                it.group(
                    ExtraCodecs.ARGB_COLOR_CODEC.optionalFieldOf("color").forGetter(BrewItemData::color),
                    ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("power", 0).forGetter(BrewItemData::power),
                    ExtraCodecs.nonEmptyHolderSet(RegistryCodecs.homogeneousList(Registries.BLOCK)).optionalFieldOf("heat_sources").forGetter(BrewItemData::heatSources),
                    SplashEffects.CODEC.forGetter(BrewItemData::splashEffects),
                ).apply(it, ::BrewItemData)
            }

            @JvmField
            val DATA_MAP: DataMapType<Item, LateBound<BrewItemData>> =
                DataMapType.builder(
                    WitcheryResurrected.identifier("brew_ingredient"),
                    Registries.ITEM,
                    LateBound.codec(CODEC),
                ).build()
        }
    }
}

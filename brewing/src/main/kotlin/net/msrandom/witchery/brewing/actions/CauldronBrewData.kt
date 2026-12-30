package net.msrandom.witchery.brewing.actions

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.GlobalPos
import net.minecraft.core.UUIDUtil
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.msrandom.witchery.block.entity.FluidTileEntityWitchCauldron
import net.msrandom.witchery.brewing.actions.effects.BrewEffect
import net.msrandom.witchery.brewing.actions.effects.ItemBrewEffectInstance
import net.msrandom.witchery.brewing.dispersal.Dispersal
import net.msrandom.witchery.brewing.item.BrewingComponents
import net.msrandom.witchery.brewing.item.BrewingItems
import net.msrandom.witchery.brewing.item.ItemBrew
import java.util.Optional
import java.util.UUID
import kotlin.jvm.optionals.getOrElse

class EffectModifiers {
    var hasParticles = true
    var duration = 0
    var amplifier = 0
    var inverted = false
}

class BrewBuilder {
    var data = BrewDataBuilder()
    var increasedPowerLimit = false
    var unlimitedUpgrades = false
    var skipBlocks = false
    var skipEntities = false
    var totalDuration = 0
    var totalPower = 0
    var modifiers = EffectModifiers()
    var locked = false
    val ritualTargets = mutableListOf<GlobalPos>()

    fun tryAddEffect(action: BrewAction, stack: ItemStack) {
        action.effectFactory?.let { factory ->
            val effect = factory(stack) ?: return

            data.effects.add(effect)
            modifiers = EffectModifiers()

            if (effect.type == BrewEffect.BrewEffectType.EXCLUSIVE_EFFECT) {
                locked = true
            }
        }
    }
}

data class DrinkableBrewData(
    val effects: List<ItemBrewEffectInstance>,
    val forcedColor: Optional<DyeColor>,
    val drinkingSpeed: Int,
) {
    val color: Int
        get() = ItemBrew.color(effects, forcedColor)

    companion object {
        @JvmField
        val CODEC: Codec<DrinkableBrewData> = RecordCodecBuilder.create {
            it.group(
                ItemBrewEffectInstance.CODEC.listOf().fieldOf("Effects").forGetter(DrinkableBrewData::effects),
                DyeColor.CODEC.optionalFieldOf("ForcedColor").forGetter(DrinkableBrewData::forcedColor),
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("DrinkingSpeed", 0).forGetter(DrinkableBrewData::drinkingSpeed),
            ).apply(it, ::DrinkableBrewData)
        }
    }
}

data class SplashBrewData(
    val effects: List<ItemBrewEffectInstance>,
    val forcedColor: Optional<DyeColor>,
    val dispersal: Dispersal,
    val extent: Int,
    val linger: Int,
    val capacityUsed: Int,
) {
    val color: Int
        get() = ItemBrew.color(effects, forcedColor)

    companion object {
        @JvmField
        val CODEC: Codec<SplashBrewData> = RecordCodecBuilder.create {
            it.group(
                ItemBrewEffectInstance.CODEC.listOf().fieldOf("Effects").forGetter(SplashBrewData::effects),
                DyeColor.CODEC.optionalFieldOf("ForcedColor").forGetter(SplashBrewData::forcedColor),
                Dispersal.REGISTRY.byNameCodec().fieldOf("Dispersal").forGetter(SplashBrewData::dispersal),
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("Extent", 0).forGetter(SplashBrewData::extent),
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("Linger", 0).forGetter(SplashBrewData::linger),
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("CapacityUsed", 0).forGetter(SplashBrewData::capacityUsed),
            ).apply(it, ::SplashBrewData)
        }
    }
}

class BrewDataBuilder {
    val effects = mutableListOf<ItemBrewEffectInstance>()
    var drinkingSpeed = 0
    var dispersal: Dispersal? = null
    var extent = 0
    var linger = 0

    fun buildDrinkable(forcedColor: DyeColor?) = DrinkableBrewData(effects, Optional.ofNullable(forcedColor), drinkingSpeed)

    fun buildSplash(
        forcedColor: DyeColor?,
        capacityUsed: Int,
        durationScale: Double,
        linger: Int = this.linger,
        dispersal: Dispersal? = null,
    ) =
        SplashBrewData(
            effects.map { it.withDurationScale(durationScale) },
            Optional.ofNullable(forcedColor),
            dispersal ?: this.dispersal!!,
            extent,
            linger,
            capacityUsed,
        )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is BrewDataBuilder) return false

        if (effects != other.effects) return false
        if (dispersal != other.dispersal) return false
        if (drinkingSpeed != other.drinkingSpeed) return false
        if (extent != other.extent) return false
        if (linger != other.linger) return false

        return true
    }

    override fun hashCode(): Int {
        var result = effects.hashCode()
        result = 31 * result + (dispersal?.hashCode() ?: 0)
        result = 31 * result + drinkingSpeed
        result = 31 * result + extent
        result = 31 * result + linger
        return result
    }
}

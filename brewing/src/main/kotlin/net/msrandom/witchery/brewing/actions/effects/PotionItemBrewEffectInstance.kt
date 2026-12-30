package net.msrandom.witchery.brewing.actions.effects

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.GlobalPos
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.Level
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.brewing.actions.TriggerEntityRitualBrewAction
import net.msrandom.witchery.brewing.actions.TriggerRitualBrewAction
import net.msrandom.witchery.brewing.actions.effects.ItemBrewEffectInstance.Companion.coerceCovenMax
import net.msrandom.witchery.cauldron.CauldronRitualStatus
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.util.asTranslated
import java.util.*

class PotionItemBrewEffectInstance(
    private val brewPotion: MobEffectInstance,
    private val curseDuration: Optional<Int>,
    private val skipBlocks: Boolean,
    private val skipEntities: Boolean,
    private val strengthLimit: Int,
) : ItemBrewEffectInstance {
    override val name
        get() = brewPotion.effect.value().descriptionId.asTranslated

    override val color
        get() = brewPotion.effect.value().color

    override val isInstantenous
        get() = brewPotion.effect.value().isInstantenous

    override val amplifier
        get() = brewPotion.amplifier

    override val duration
        get() = brewPotion.duration

    override val hasParticles
        get() = brewPotion.isVisible

    override val category: MobEffectCategory
        get() = brewPotion.effect.value().category

    override val isFilterable: Boolean
        get() = brewPotion.effect.value() !is WitcheryPotion || (brewPotion.effect.value() as WitcheryPotion).isFilterable

    override fun withDurationScale(durationScale: Double): PotionItemBrewEffectInstance {
        if (durationScale >= 1.0) {
            return this
        }

        return PotionItemBrewEffectInstance(
            MobEffectInstance(
                brewPotion.effect,
                brewPotion.mapDuration { (it * durationScale).toInt() },
                brewPotion.amplifier,
                brewPotion.isAmbient,
                brewPotion.isVisible,
                brewPotion.showIcon(),
            ),
            curseDuration,
            skipBlocks,
            skipEntities,
            strengthLimit,
        )
    }

    override fun validRitualCircles(cauldron: AbstractTileEntityWitchCauldron, mainTarget: GlobalPos): Boolean {
        val brew = WitcheryBrewPotion.brew(brewPotion.effect) ?: return true

        return brew.validRitualCircles(cauldron, mainTarget)
    }

    private fun makeEffect(duration: Int, amplifier: Int, noParticles: Boolean = false) =
        MobEffectInstance(brewPotion.effect, duration, amplifier, brewPotion.isAmbient, hasParticles && !noParticles, brewPotion.showIcon())

    override fun directlyAffectEntity(source: Entity?, thrower: Entity?, victim: LivingEntity) {
        if (skipEntities) {
            return
        }

        val potion = brewPotion.effect.value()
        val amplifier = getAmplifier(brewPotion.amplifier)
        if (potion.isInstantenous) {
            val brew = WitcheryBrewPotion.brew(brewPotion.effect)

            if (brew != null) {
                brew.directlyAffectEntity(source, thrower, victim, amplifier)
            } else {
                potion.applyInstantenousEffect(source, thrower, victim, amplifier, 1.0)
            }
        } else {
            victim.addEffect(makeEffect(brewPotion.duration, amplifier), thrower)
        }
    }

    override fun weaklyAffectEntity(source: Entity?, thrower: Entity?, victim: LivingEntity, effectScale: Double, durationScale: Double) {
        if (skipEntities) {
            return
        }

        val potion = brewPotion.effect.value()
        val amplifier = getAmplifier(brewPotion.amplifier)
        if (potion.isInstantenous) {
            val brew = WitcheryBrewPotion.brew(brewPotion.effect)

            if (brew != null) {
                brew.weaklyAffectEntity(source, thrower, victim, amplifier, effectScale)
            } else {
                potion.applyInstantenousEffect(source, thrower, victim, amplifier, effectScale)
            }
        } else {
            victim.addEffect(makeEffect(brewPotion.mapDuration { (it * durationScale).toInt() }, amplifier), thrower)
        }
    }

    override fun affectBlock(
        source: Entity?,
        thrower: Entity?,
        playerThrown: Boolean,
        permissionEntity: Entity?,
        world: Level,
        position: BlockPos,
        side: Direction,
        radius: Int
    ) {
        if (skipBlocks) {
            return
        }

        WitcheryBrewPotion.brew(brewPotion.effect)?.let {
            val amplifier = getAmplifier(brewPotion.amplifier.coerceAtLeast(0))
            it.affectBlock(source, thrower, playerThrown, permissionEntity, world, position, side, radius, amplifier)
        }
    }

    override fun entityRitual(
        cauldron: AbstractTileEntityWitchCauldron,
        ritualData: TriggerEntityRitualBrewAction.Ritual.Data,
        victim: LivingEntity,
        covenSize: Int,
    ) {
        if (skipEntities) {
            return
        }

        val potion = brewPotion.effect.value()
        val amplifier = getAmplifier(brewPotion.amplifier.coerceCovenMax(covenSize))
        if (potion.isInstantenous) {
            val brew = WitcheryBrewPotion.brew(brewPotion.effect)
            if (brew != null) {
                brew.entityRitual(cauldron, ritualData, victim, amplifier)
            } else {
                potion.applyInstantenousEffect(null, null, victim, amplifier, 1.0)
            }
        } else {
            victim.addEffect(makeEffect(curseDuration.orElse(duration)!!, amplifier, curseDuration.isPresent))
        }
    }

    override fun blockRitual(
        cauldron: AbstractTileEntityWitchCauldron,
        ritualData: TriggerRitualBrewAction.Ritual.Data,
        covenSize: Int
    ): CauldronRitualStatus? {
        if (!skipBlocks) {
            val brew = WitcheryBrewPotion.brew(brewPotion.effect)
            val result = brew?.blockRitual(cauldron, ritualData, getAmplifier(brewPotion.amplifier.coerceCovenMax(covenSize)))

            if (result != null) {
                return result
            }
        }

        return null
    }

    override fun entityRitualSideEffect(caster: Entity?, victim: LivingEntity, covenSize: Int) {
        if (skipEntities) {
            return
        }

        val potion = brewPotion.effect.value()
        val amplifier = getAmplifier(brewPotion.amplifier.coerceCovenMax(covenSize))
        if (potion.isInstantenous) {
            potion.applyInstantenousEffect(null, caster, victim, amplifier, 1.0)
        } else {
            victim.addEffect(makeEffect(brewPotion.duration, amplifier))
        }
    }

    override fun blockRitualSideEffect(
        caster: Entity?,
        permissionEntity: Entity?,
        world: Level,
        pos: BlockPos,
        side: Direction,
        covenSize: Int,
        effectScale: Double
    ) {
        if (skipBlocks) {
            return
        }

        WitcheryBrewPotion.brew(brewPotion.effect)
            ?.blockRitualSideEffect(
                caster,
                permissionEntity,
                world,
                pos,
                side,
                brewPotion.amplifier.coerceCovenMax(covenSize),
                effectScale
            )
    }

    private fun getAmplifier(amplifier: Int) =
        if (strengthLimit > 0) {
            amplifier.coerceAtMost(strengthLimit)
        } else {
            amplifier
        }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PotionItemBrewEffectInstance) return false

        if (brewPotion != other.brewPotion) return false
        if (curseDuration != other.curseDuration) return false
        if (skipBlocks != other.skipBlocks) return false
        if (skipEntities != other.skipEntities) return false
        if (strengthLimit != other.strengthLimit) return false

        return true
    }

    override fun hashCode(): Int {
        var result = brewPotion.hashCode()
        result = 31 * result + curseDuration.hashCode()
        result = 31 * result + skipBlocks.hashCode()
        result = 31 * result + skipEntities.hashCode()
        result = 31 * result + strengthLimit
        return result
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<PotionItemBrewEffectInstance> = RecordCodecBuilder.mapCodec {
            it.group(
                MobEffectInstance.CODEC.fieldOf("Effect").forGetter(PotionItemBrewEffectInstance::brewPotion),
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("CurseDuration").forGetter(PotionItemBrewEffectInstance::curseDuration),
                Codec.BOOL.optionalFieldOf("SkipBlocks", false).forGetter(PotionItemBrewEffectInstance::skipBlocks),
                Codec.BOOL.optionalFieldOf("SkipEntities", false).forGetter(PotionItemBrewEffectInstance::skipEntities),
                StrengthLimit.VALUE_CODEC.optionalFieldOf("StrengthLimit", 10).forGetter(PotionItemBrewEffectInstance::strengthLimit),
            ).apply(it, ::PotionItemBrewEffectInstance)
        }
    }
}

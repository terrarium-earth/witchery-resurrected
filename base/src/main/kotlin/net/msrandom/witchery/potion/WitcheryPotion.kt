package net.msrandom.witchery.potion

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.LivingEntity
import net.msrandom.witchery.WitcheryResurrected
import net.neoforged.neoforge.common.EffectCure
import kotlin.jvm.optionals.getOrNull

open class WitcheryPotion(debuff: MobEffectCategory, color: Int) : MobEffect(debuff, color) {
    private var incurable = false
    private var permanent = false

    open val isDelegating
        get() = false

    constructor(color: Int) : this(MobEffectCategory.NEUTRAL, color)

    // TODO Should be tag
    open val isFilterable: Boolean
        get() = true

    // TODO Should be tag
    open fun isCurable(amplifier: Int): Boolean {
        return isFilterable && !incurable
    }

    // TODO Should be tag
    open fun isPermanent(amplifier: Int): Boolean {
        return permanent
    }

    fun setIncurable(): WitcheryPotion {
        incurable = true
        return this
    }

    fun setPermanent(): WitcheryPotion {
        permanent = true
        return this
    }

    override fun fillEffectCures(cures: Set<EffectCure>, effectInstance: MobEffectInstance) {
        if (isCurable(effectInstance.amplifier)) {
            super.fillEffectCures(cures, effectInstance)
        }
    }

    open fun onDelegate(entity: LivingEntity, effect: MobEffectInstance) {}

    override fun onEffectStarted(entity: LivingEntity, amplifier: Int) {
        super.onEffectStarted(entity, amplifier)

        if (!isDelegating) {
            return
        }

        val registry = BuiltInRegistries.MOB_EFFECT

        val holder = registry
            .getResourceKey(this)
            .getOrNull()
            ?.let(registry::getHolder)
            ?.getOrNull()
            ?: return

        entity.getEffect(holder)?.let {
            onDelegate(entity, it)
            entity.removeEffect(holder)
        }
    }

    companion object {
        @JvmStatic
        fun isBad(potion: MobEffect) = (potion !is WitcheryPotion || potion.isFilterable) && !isGood(potion)

        @JvmStatic
        fun isGood(potion: MobEffect) = potion.category == MobEffectCategory.BENEFICIAL

        @JvmStatic
        fun isCurable(effect: MobEffectInstance) = effect.effect !is WitcheryPotion || (effect.effect as WitcheryPotion).isCurable(effect.amplifier)
    }
}

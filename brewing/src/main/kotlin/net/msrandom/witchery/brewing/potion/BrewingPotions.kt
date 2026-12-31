package net.msrandom.witchery.brewing.potion

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.brewing.potions.*
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.util.makeColorMap
import net.neoforged.neoforge.registries.DeferredHolder

object BrewingPotions : ContentRegistrar<MobEffect>(Registries.MOB_EFFECT, WitcheryBrewing.MOD_ID) {
    @JvmStatic
    val vines = registerBrew("vines", ::PotionVines)

    @JvmStatic
    val thorns = registerBrew("thorns", ::PotionThorns)

    @JvmStatic
    val sprouting = registerBrew("sprouting", ::PotionSprouting)

    @JvmStatic
    val love: Holder<MobEffect> = register("love") { PotionLove(0xD54587) }

    @JvmStatic
    val undeadsCurse: Holder<MobEffect> = register("undeads_curse") { UndeadCurseMobEffect(0x228521) }

    @JvmStatic
    val cold = registerBrew("cold") {
        PotionCold().apply {
            addAttributeModifier(Attributes.MOVEMENT_SPEED, WitcheryBrewing.identifier("cold"), -0.1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
        }
    }

    @JvmStatic
    val snowTrail = registerBrew("snow_trail", ::PotionSnowTrail)

    @JvmStatic
    val floating: Holder<MobEffect> = register("floating") { PotionFloating(0x2B739B) }

    // TODO Make higher levels/durations effective only when the victim isn't immune to disease
    @JvmStatic
    val disease = register("disease") {
        PotionDisease().addAttributeModifier(Attributes.ATTACK_DAMAGE, WitcheryBrewing.identifier("diseased"), AttributeModifier.Operation.ADD_VALUE) {
            it.coerceAtMost(1) * -0.5 - 0.5
        }
    }

    @JvmStatic
    val inferno = registerBrew("inferno", ::PotionInferno)

    @JvmStatic
    val decanting: Holder<MobEffect> = register("decanting") { WitcheryPotion(0x550106) }

    // TODO Make higher levels/durations effective only when the caster has a brew mastery familiar
    @JvmStatic
    val frogsLeg: Holder<MobEffect> = register("frogs_leg") { WitcheryPotion(0xA3F9D4) }

    @JvmStatic
    val gruesPrey: Holder<MobEffect> = register("grues_prey") { GruesPreyMobEffect(0x270341) }

    @JvmStatic
    val reincarnate: Holder<MobEffect> = register("reincarnate") { WitcheryPotion(0x596BEB) }

    @JvmStatic
    val stickyItems: Holder<MobEffect> = register("sticky_items") { WitcheryPotion(0x179D02) }

    @JvmStatic
    val sinking: Holder<MobEffect> = register("sinking") { PotionSinking(0x481A3A) }

    @JvmStatic
    val overheating: Holder<MobEffect> = register("overheating") { PotionOverheating(0x64A0E9) }

    @JvmStatic
    val resizing: Holder<MobEffect> = register("resizing") {
        PotionResizing(0xB4C806).addAttributeModifier(Attributes.SCALE, WitcheryBrewing.identifier("resizing"), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL) {
            PotionResizing.getScaleFactor(it).toDouble() - 1.0
        }
    }

    @JvmField
    val TINTING_EFFECTS = makeColorMap { color ->
        register("tinting_" + color.serializedName) { PotionTinting(color) }
    }

    @JvmStatic
    val enderInhibition: Holder<MobEffect> = register("ender_inhibition") { PotionEnderInhibition(0xB7C7D4) }

    @JvmStatic
    val illFitting: Holder<MobEffect> = register("ill_fitting") { PotionIllFitting(0xAD710B) }

    @JvmStatic
    val volatility: Holder<MobEffect> = register("volatility") {
        WitcheryPotion(MobEffectCategory.HARMFUL, 0xDCFE7A).setIncurable()
    }

    @JvmStatic
    val mortalCoil: Holder<MobEffect> = register("mortal_coil") { PotionMortalCoil() }

    @JvmStatic
    val absorbMagic: Holder<MobEffect> = register("absorb_magic") { WitcheryPotion(MobEffectCategory.BENEFICIAL, 0xC0C4EB) }

    @JvmStatic
    val poisonWeapons: Holder<MobEffect> = register("poison_weapons") { WitcheryPotion(MobEffectCategory.BENEFICIAL, 0xCE235A) }

    @JvmStatic
    val attractProjectiles: Holder<MobEffect> = register("attract_projectiles") { PotionAttractProjectiles(0xB3215E) }

    @JvmStatic
    val reflectProjectiles: Holder<MobEffect> = register("reflect_projectiles") { PotionReflectProjectiles(0xC7AA22) }

    @JvmStatic
    val reflectDamage: Holder<MobEffect> = register("reflect_damage") { WitcheryPotion(MobEffectCategory.BENEFICIAL, 0x7129F7) }

    @JvmStatic
    val repell: Holder<MobEffect> = register("repell") { WitcheryPotion(MobEffectCategory.BENEFICIAL, 0x3EF7B2) }

    @JvmStatic
    val stoutBelly: Holder<MobEffect> = register("stout_belly") { PotionStoutBelly(0x9134FE) }

    @JvmStatic
    val moonshine: Holder<MobEffect> = register("moonshine") { MoonshineMobEffect(0x6F1392) }

    @JvmStatic
    val gasMask: Holder<MobEffect> = register("gas_mask") { WitcheryPotion(0x1DCF10).setIncurable() }

    @JvmStatic
    val fortune: Holder<MobEffect> = register("fortune") { WitcheryPotion(0x10CE0C) }

    @JvmStatic
    val stickyPotionEffects: Holder<MobEffect> = register("sticky_potion_effects") { WitcheryPotion(0x70AE28).apply { setPermanent() } }

    @JvmStatic
    val extinguish = registerBrew("extinguish", ::PotionExtinguish)

    @JvmStatic
    val dissipate = registerBrew("dissipate", ::PotionDissipate)

    @JvmStatic
    val lilify = registerBrew("lilify", ::PotionLilify)

    @JvmStatic
    val batBurst = registerBrew("bat_burst", ::PotionBatBurst)

    @JvmStatic
    val airHike = registerBrew("air_hike", ::PotionAirHike)

    @JvmStatic
    val erosion = registerBrew("erosion", ::PotionErosion)

    @JvmStatic
    val webs = registerBrew("webs", ::PotionWebs)

    @JvmStatic
    val knockback = registerBrew("knockback", ::PotionKnockback)

    @JvmStatic
    val undeadbane = registerBrew("undeadbane", ::PotionUndeadbane)

    @JvmStatic
    val insectbane = registerBrew("insectbane", ::PotionInsectbane)

    @JvmStatic
    val demonbane = registerBrew("demonbane", ::PotionDemonbane)

    @JvmStatic
    val removeBuffs = registerBrew("remove_buffs", ::PotionRemoveBuffs)

    @JvmStatic
    val cureDebuffs = registerBrew("cure_debuffs", ::PotionCureDebuffs)

    @JvmStatic
    val stealBuffs = register("steal_buffs", ::PotionStealBuffs)

    @JvmStatic
    val spreadDebuffs = register("spread_debuffs", ::PotionSpreadDebuffs)

    @JvmStatic
    val flames = registerBrew("flames", ::PotionFlames)

    @JvmStatic
    val wasting = registerBrew("wasting", ::PotionWasting)

    @JvmStatic
    val fullness = register("fullness", ::PotionFullness)

    @JvmStatic
    val blight = registerBrew("blight", ::PotionBlight)

    @JvmStatic
    val transpose = registerBrew("transpose", ::PotionTranspose)

    @JvmStatic
    val raiseLand = registerBrew("raise_land", ::PotionRaiseLand)

    @JvmStatic
    val animalAttraction = register("animal_attraction", ::PotionAnimalAttraction)

    @JvmStatic
    val animalRepulsion = registerBrew("animal_repulsion", ::PotionAnimalRepulsion)

    @JvmStatic
    val blast = registerBrew("blast", ::PotionBlast)

    @JvmStatic
    val icyShell = registerBrew("icy_shell", ::PotionIcyShell)

    @JvmStatic
    val potionLongevity = register("potion_longevity", ::PotionEffectLongevity)

    @JvmStatic
    val drainMagic = registerBrew("drain_magic", ::PotionDrainMagic)

    private fun <T> registerBrew(name: String, factory: () -> T): DeferredHolder<MobEffect, T> where T : MobEffect, T : WitcheryBrewPotion {
        val effect = register(name, factory)

        WitcheryBrewPotion.register(effect, effect::get)

        return effect
    }
}

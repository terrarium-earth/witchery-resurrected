package net.msrandom.witchery.init

import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.potion.PotionEnslaved
import net.msrandom.witchery.potion.PotionFrogsTongue
import net.msrandom.witchery.potion.PotionGrotesque
import net.msrandom.witchery.potion.PotionInsanity
import net.msrandom.witchery.potion.PotionParalysis
import net.msrandom.witchery.potion.WitcheryPotion

object WitcheryMobEffects : ContentRegistrar<MobEffect>(Registries.MOB_EFFECT, WitcheryResurrected.MOD_ID) {
    @JvmField
    val PARALYZED =
        register("paralyzed") {
            PotionParalysis(0x8BB6D0).addAttributeModifier(
                Attributes.MOVEMENT_SPEED,
                WitcheryResurrected.identifier("effect.paralysis"),
                -40.0,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,
            )
        }

    @JvmField
    val GROTESQUE: Holder<MobEffect> = register("grotesque") { PotionGrotesque(0x6BC84E) }

    @JvmField
    val ENSLAVED: Holder<MobEffect> = register("enslaved") { PotionEnslaved(0x7CAEEB) }

    @JvmField
    val QUEASY: Holder<MobEffect> = register("queasy") { WitcheryPotion(MobEffectCategory.HARMFUL, 0x6F0CFB) }

    @JvmStatic
    val insanity: Holder<MobEffect> = register("insanity") { PotionInsanity(0x6BFFFF) }

    @JvmStatic
    val frogsTongue = register("frogs_tongue", ::PotionFrogsTongue)

    fun <A : MobEffect> register(name: String, potion: A) = register(name) { potion }
}

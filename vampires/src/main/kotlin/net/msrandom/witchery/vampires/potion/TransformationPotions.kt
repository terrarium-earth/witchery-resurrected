package net.msrandom.witchery.vampires.potion

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.core.registries.Registries
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.init.WitcheryMobEffects

object TransformationPotions :
    ContentRegistrar<MobEffect>(Registries.MOB_EFFECT, WitcheryVampires.MOD_ID) {
    @JvmStatic
    val mesmerized = register("mesmerized") {
        // Typically only applied to villagers
        PotionMesmerized(0x8BB6D0)
    }

    @JvmStatic
    val transfixed = register("transfixed") {
        // Typically only applied to players or villagers
        MesmerizedParalysisMobEffect(0x8BB6D0).addAttributeModifier(
            Attributes.MOVEMENT_SPEED,
            WitcheryVampires.identifier("effect.paralysis"),
            -40.0,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,
        )
    }

    fun LivingEntity.isMesmerized() = hasEffect(mesmerized) || hasEffect(transfixed)
    fun LivingEntity.isTransfixed() = isMesmerized() || hasEffect(WitcheryMobEffects.PARALYZED)
}

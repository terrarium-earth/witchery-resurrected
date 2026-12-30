package net.msrandom.witchery.mutations.effect

import net.msrandom.witchery.mutations.WitcheryMutations
import net.minecraft.world.effect.MobEffect
import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.animal.FrogVariant
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected

object MutationMobEffects : ContentRegistrar<MobEffect>(Registries.MOB_EFFECT, WitcheryMutations.MOD_ID) {
    val baseRegistrar = ContentRegistrar(Registries.MOB_EFFECT, WitcheryResurrected.MOD_ID)

    @JvmStatic
    val bodega = register("bodega", ::PotionBodega)

    @JvmStatic
    val poisonFrogs = baseRegistrar.register("poison_frogs") {
        PotionPoisonFrog(FrogVariant.TEMPERATE)
    }

    @JvmStatic
    val coldPoisonFrogs = baseRegistrar.register("cold_poison_frogs") {
        PotionPoisonFrog(FrogVariant.COLD)
    }

    @JvmStatic
    val warmPoisonFrogs = baseRegistrar.register("warm_poison_frogs") {
        PotionPoisonFrog(FrogVariant.WARM)
    }
}

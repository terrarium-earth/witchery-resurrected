package net.msrandom.witchery.data

import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.world.damagesource.DamageEffects
import net.minecraft.world.damagesource.DamageScaling
import net.minecraft.world.damagesource.DamageType
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.util.BoilDamage
import net.msrandom.witchery.util.WitcheryDamageTypes

fun provideDamageTypes(context: BootstrapContext<DamageType>) {
    context.register(WitcheryDamageTypes.DEMONIC, DamageType("magic", 0.0F))
    context.register(WitcheryDamageTypes.SILVER, DamageType("indirectMagic", 0.0F))

    context.register(
        BoilDamage.DAMAGE_TYPE,
        DamageType(
            "${WitcheryResurrected.MOD_ID}.boil",
            DamageScaling.NEVER,
            0f,
            DamageEffects.HURT,
            BoilDamage.BOIL_DEATH_MESSAGE_TYPE.value,
        )
    )
}

package net.msrandom.witchery.vampires.damage

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.damagesource.DamageType

object VampireDamageTypes {
    @JvmField
    val SUN: ResourceKey<DamageType> = ResourceKey.create(Registries.DAMAGE_TYPE, WitcheryVampires.identifier("sun"))

    @JvmField
    val VAMPIRE_FIRE: ResourceKey<DamageType> = ResourceKey.create(Registries.DAMAGE_TYPE, WitcheryVampires.identifier("fire"))

    @JvmField
    val STAKE: ResourceKey<DamageType> = ResourceKey.create(Registries.DAMAGE_TYPE, WitcheryVampires.identifier("stake"))
}

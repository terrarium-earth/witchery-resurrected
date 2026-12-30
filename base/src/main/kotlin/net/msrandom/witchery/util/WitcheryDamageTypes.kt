package net.msrandom.witchery.util

import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceKey
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.damagesource.DeathMessageType
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.util.enums.EnumExtension
import net.neoforged.fml.common.asm.enumextension.EnumProxy
import net.neoforged.neoforge.common.damagesource.IDeathMessageProvider

object WitcheryDamageTypes {
    val SILVER: ResourceKey<DamageType> = ResourceKey.create(Registries.DAMAGE_TYPE, WitcheryResurrected.identifier("silver"))
    val DEMONIC: ResourceKey<DamageType> = ResourceKey.create(Registries.DAMAGE_TYPE, WitcheryResurrected.identifier("demonic"))
}

object BoilDamage {
    @EnumExtension([String::class, IDeathMessageProvider::class])
    @JvmField
    val BOIL_DEATH_MESSAGE_TYPE = EnumProxy(DeathMessageType::class.java, WitcheryResurrected.identifier("boil").toString(), IDeathMessageProvider { entity, source, fall ->
        val fluidName = (source.source as Source).fluidName

        val attacker = entity.killCredit
        val descriptionId = "death.attack.${source.source().msgId}"

        if (attacker != null) {
            translationComponent("$descriptionId.player", entity.displayName!!, fluidName, attacker.displayName!!)
        } else {
            translationComponent(descriptionId, entity.displayName!!, fluidName)
        }
    })

    @JvmField
    val DAMAGE_TYPE: ResourceKey<DamageType> = ResourceKey.create(Registries.DAMAGE_TYPE, WitcheryResurrected.identifier("boil"))

    class Source(type: Holder<DamageType>, val fluidName: Component) : DamageSource(type)
}

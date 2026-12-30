package net.msrandom.witchery.vampires.brewing.action.effect

import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.init.hasTrait
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.vampires.extensions.bloodPower
import net.msrandom.witchery.vampires.traits.VampiresPlayerTraits

class WeakenVampiresBrewEffect(color: Int) : WitcheryPotion(color) {
    override val isDelegating get() = true

    override fun onDelegate(entity: LivingEntity, effect: MobEffectInstance) {
        if (entity is Player && entity.hasTrait(VampiresPlayerTraits.vampirism)) {
            entity.bloodPower -= effect.amplifier * 20 + 50
        }

        entity.addEffect(MobEffectInstance(MobEffects.WEAKNESS, effect.duration, effect.amplifier))
    }
}

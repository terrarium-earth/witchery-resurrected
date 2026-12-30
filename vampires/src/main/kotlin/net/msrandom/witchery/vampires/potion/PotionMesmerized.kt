package net.msrandom.witchery.vampires.potion

import net.minecraft.world.effect.MobEffectCategory
import net.msrandom.witchery.potion.WitcheryPotion

class PotionMesmerized(color: Int) : WitcheryPotion(MobEffectCategory.HARMFUL, color) {
    init {
        setIncurable()
    }
}

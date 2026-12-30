package net.msrandom.witchery.brewing.potions;

import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.msrandom.witchery.brewing.potion.BrewingPotions;
import net.msrandom.witchery.potion.WitcheryPotion;

public class PotionEnderInhibition extends WitcheryPotion {
    public PotionEnderInhibition(int color) {
        super(MobEffectCategory.HARMFUL, color);
    }

    public static boolean canTeleport(Entity entity, int amplifier) {
        if (entity instanceof LivingEntity living) {
            return !living.hasEffect(BrewingPotions.getEnderInhibition()) || living.getEffect(BrewingPotions.getEnderInhibition()).getAmplifier() < amplifier;
        }
        return true;
    }
}

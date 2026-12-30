package net.msrandom.witchery.brewing.potions;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.msrandom.witchery.potion.WitcheryPotion;

public class PotionStoutBelly extends WitcheryPotion {
    public PotionStoutBelly(int color) {
        super(color);
        this.setIncurable();
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 20 == 3;
    }

    // TODO Applicability check
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide && amplifier > 0 && entity.hasEffect(MobEffects.CONFUSION)) {
            entity.removeEffect(MobEffects.CONFUSION);
        }

        return true;
    }
}

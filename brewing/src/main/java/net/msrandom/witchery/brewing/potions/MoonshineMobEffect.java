package net.msrandom.witchery.brewing.potions;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.msrandom.witchery.brewing.potion.BrewingPotions;
import net.msrandom.witchery.potion.WitcheryPotion;

public class MoonshineMobEffect extends WitcheryPotion {
    public MoonshineMobEffect(int color) {
        super(color);
        this.setIncurable();
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 20 == 2;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        var level = entity.level();

        if (!level.isClientSide && amplifier > 0 && !entity.hasEffect(MobEffects.CONFUSION) && !entity.hasEffect(BrewingPotions.getStoutBelly()) && level.random.nextInt(5 - Math.min(amplifier, 3)) == 0) {
            entity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, (6 + amplifier * 2) * 20));
        }

        return true;
    }
}

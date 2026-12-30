package net.msrandom.witchery.brewing.potions;

import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.msrandom.witchery.potion.WitcheryPotion;

public class GruesPreyMobEffect extends WitcheryPotion {
    public GruesPreyMobEffect(int color) {
        super(MobEffectCategory.HARMFUL, color);
        this.setIncurable();
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 20 == 4;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity instanceof Player player && player.getAbilities().instabuild) {
            return false;
        }

        int lightLevel = entity.level().getLightEmission(entity.blockPosition());
        if (lightLevel < 2 + amplifier * 2) {
            entity.hurt(entity.damageSources().generic(), 1.0f);
        }

        return true;
    }
}

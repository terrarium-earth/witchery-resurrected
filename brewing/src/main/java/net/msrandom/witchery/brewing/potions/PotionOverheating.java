package net.msrandom.witchery.brewing.potions;

import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.msrandom.witchery.potion.WitcheryPotion;

public class PotionOverheating extends WitcheryPotion {
    public PotionOverheating(int color) {
        super(MobEffectCategory.HARMFUL, color);
        this.setPermanent();
        this.setIncurable();
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 5 == 3;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        var world = entity.level();

        if (!world.isClientSide && !entity.isOnFire() && world.random.nextInt((amplifier > 1) ? 20 : ((amplifier > 0) ? 25 : 30)) == 0) {
            var biome = world.getBiome(entity.blockPosition());
            if (biome.value().getTemperature(entity.blockPosition()) >= 1.5 && (!biome.value().hasPrecipitation() || !world.isRaining()) && !entity.isInWater()) {
                entity.igniteForSeconds(Math.min(world.random.nextInt((amplifier < 3) ? 2 : amplifier) + 1, 4));
            }
        }

        return true;
    }
}

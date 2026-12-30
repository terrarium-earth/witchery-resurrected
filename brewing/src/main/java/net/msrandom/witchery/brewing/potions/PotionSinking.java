package net.msrandom.witchery.brewing.potions;

import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.msrandom.witchery.potion.WitcheryPotion;

public class PotionSinking extends WitcheryPotion {
    public PotionSinking(int color) {
        super(MobEffectCategory.HARMFUL, color);
        this.setPermanent();
        this.setIncurable();
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity instanceof Player player) {
            if (player.isInWater()) {
                if (player.getDeltaMovement().y < -0.03 && !player.onGround()) {
                    player.setDeltaMovement(player.getDeltaMovement().multiply(1.0, Math.min(amplifier * 0.05, 0.2) + 1.5, 1.0));
                }
            } else if (!player.getAbilities().instabuild && player.mayFly() && player.getAbilities().flying) {
                player.setDeltaMovement(player.getDeltaMovement().x, -0.2, player.getDeltaMovement().z);
            }
        } else if (entity.level().getGameTime() % 20L == 3L && entity.isInWater()) {
            if (entity.getDeltaMovement().y < 0.0) {
                entity.setDeltaMovement(entity.getDeltaMovement().multiply(1.0, Math.min((amplifier + 2) * 0.1, 0.4) + 1.0, 1.0));
            } else if (entity.getDeltaMovement().y > 0.0) {
                entity.setDeltaMovement(entity.getDeltaMovement().multiply(1.0, 1.0 - Math.min((amplifier + 2) * 0.1, 0.4), 1.0));
            }
        }

        return true;
    }
}

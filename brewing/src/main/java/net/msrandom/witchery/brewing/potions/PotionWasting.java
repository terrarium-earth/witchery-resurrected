package net.msrandom.witchery.brewing.potions;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion;
import net.msrandom.witchery.brewing.potion.BrewingPotions;
import net.msrandom.witchery.potion.WitcheryPotion;
import org.jetbrains.annotations.NotNull;

public class PotionWasting extends WitcheryPotion implements WitcheryBrewPotion {
    public PotionWasting() {
        super(MobEffectCategory.HARMFUL, 0);
        setIncurable();
    }

    @Override
    public @NotNull MobEffect getEffect() {
        return this;
    }

    @Override
    public boolean isFilterable() {
        return false;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity target, int amplifier) {
        final MobEffectInstance effect = target.getEffect(BrewingPotions.getWasting());

        if (effect == null) {
            return true;
        }

        int duration = effect.getDuration();
        int poisonTicks = Math.max((duration * 3) / 20, 40);
        int strength = 1 + amplifier / 2;

        if (!(target instanceof Player victim)) {
            if (!target.hasEffect(MobEffects.WITHER) && !target.hasEffect(MobEffects.POISON)) {
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, duration, strength));
                target.addEffect(new MobEffectInstance(MobEffects.POISON, poisonTicks));
            }

            return true;
        }

        if (!target.hasEffect(MobEffects.HUNGER) && !target.hasEffect(MobEffects.POISON)) {
            int minLevel = 10 - amplifier;
            if (victim.getFoodData().getFoodLevel() > minLevel) {
                victim.getFoodData().eat(-minLevel, 2.0f);
            }
            victim.addEffect(new MobEffectInstance(MobEffects.HUNGER, duration, strength));
            victim.addEffect(new MobEffectInstance(MobEffects.POISON, poisonTicks, 0));
        }

        return true;
    }
}

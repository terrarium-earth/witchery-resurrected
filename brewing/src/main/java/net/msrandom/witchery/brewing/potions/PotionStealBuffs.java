package net.msrandom.witchery.brewing.potions;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.phys.AABB;
import net.msrandom.witchery.potion.WitcheryPotion;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class PotionStealBuffs extends MobEffect {
    public PotionStealBuffs() {
        super(MobEffectCategory.BENEFICIAL, 0);
    }

    @Override
    public void applyInstantenousEffect(@Nullable Entity source, @Nullable Entity thrower, LivingEntity targetEntity, int amplifier, double effectScale) {
        double radius = (amplifier + 1) * 8;
        double radiusSq = radius * radius;
        AABB bounds = targetEntity.getBoundingBox().inflate(radius, radius, radius);
        int maxBuffs = (int) Math.ceil((amplifier + 1.0) * 2.0 * effectScale);
        List<LivingEntity> entities = targetEntity.level().getEntitiesOfClass(LivingEntity.class, bounds);
        if (!(thrower instanceof LivingEntity receiver)) {
            return;
        }

        for (LivingEntity otherEntity : entities) {
            if (otherEntity == receiver || !(otherEntity.distanceToSqr(receiver) < radiusSq)) {
                continue;
            }

            Collection<MobEffectInstance> potionEffects = otherEntity.getActiveEffects();
            List<Holder<MobEffect>> effectsToRemove = new ArrayList<>();
            for (MobEffectInstance effect : potionEffects) {
                Holder<MobEffect> potion = effect.getEffect();
                if (
                    !WitcheryPotion.isGood(potion.value()) ||
                        !WitcheryPotion.isCurable(effect) ||
                        effect.getAmplifier() > amplifier
                ) {
                    continue;
                }

                MobEffectInstance effectInstance = receiver.getEffect(potion);

                if (effectInstance == null) {
                    receiver.addEffect(new MobEffectInstance(effect));
                    effectsToRemove.add(effect.getEffect());
                    --maxBuffs;
                } else {
                    if (effectInstance.getDuration() <= effect.getDuration() &&
                        effectInstance.getAmplifier() <= effect.getAmplifier()) {
                        receiver.addEffect(new MobEffectInstance(effect));
                        effectsToRemove.add(effect.getEffect());
                        --maxBuffs;
                    }
                }

                if (maxBuffs <= 0) {
                    break;
                }
            }
            for (var effect : effectsToRemove) {
                otherEntity.removeEffect(effect);
            }

            if (maxBuffs <= 0) {
                break;
            }
        }
    }

    @Override
    public boolean isInstantenous() {
        return true;
    }
}

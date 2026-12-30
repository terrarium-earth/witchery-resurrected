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

public class PotionSpreadDebuffs extends MobEffect {
    public PotionSpreadDebuffs() {
        super(MobEffectCategory.BENEFICIAL, 0);
    }

    @Override
    public void applyInstantenousEffect(@Nullable Entity source, @Nullable Entity thrower, LivingEntity targetEntity, int amplifier, double effectScale) {
        double radius = (amplifier + 1) * 4;
        double radiusSq = radius * radius;
        AABB bounds = targetEntity.getBoundingBox().inflate(radius, radius, radius);
        int maxBuffs = (int) Math.ceil((amplifier + 1.0) * effectScale);
        List<LivingEntity> entities = targetEntity.level().getEntitiesOfClass(LivingEntity.class, bounds);
        List<LivingEntity> others = new ArrayList<>();
        for (LivingEntity otherEntity : entities) {
            if (otherEntity != targetEntity && otherEntity.distanceToSqr(targetEntity) < radiusSq) {
                others.add(otherEntity);
            }
        }
        Collection<MobEffectInstance> effects = targetEntity.getActiveEffects();
        List<Holder<MobEffect>> effectsToRemove = new ArrayList<>();
        for (MobEffectInstance effect : effects) {
            var potion = effect.getEffect();
            if (WitcheryPotion.isBad(potion.value()) && WitcheryPotion.isCurable(effect) && effect.getAmplifier() <= Math.max(amplifier - 1, 1)) {
                effectsToRemove.add(potion);
                for (LivingEntity other : others) {
                    other.addEffect(new MobEffectInstance(effect));
                }
                if (--maxBuffs <= 0) {
                    break;
                }
            }
        }
        for (var effect : effectsToRemove) {
            targetEntity.removeEffect(effect);
        }
    }

    @Override
    public boolean isInstantenous() {
        return true;
    }
}

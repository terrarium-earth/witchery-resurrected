package net.msrandom.witchery.infusions.creature;

import com.mojang.serialization.MapCodec;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

// TODO Should probably make the system flexible enough that this is not needed
public class BlindTargetCreatureAbility extends CreatureAbility {
    private final int duration;

    public BlindTargetCreatureAbility(int duration) {
        this.duration = duration;
    }

    @Override
    public Type<?> getType() {
        return InfusionsCreatureAbilitySerializers.INSTANCE.getBlindTarget();
    }

    @Override
    public void onActivate(Level level, Player player, int elapsedTicks, HitResult hit) {
        if (hit instanceof EntityHitResult result && result.getEntity() instanceof LivingEntity target) {
            level.playSound(null, player.blockPosition(), SoundEvents.FIRE_EXTINGUISH, player.getSoundSource(), 1.0f, 1.0f / (level.random.nextFloat() * 0.4f + 1.2f) + 0.5f);
            target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, duration));
        }
    }

    public static class Serializer implements Type<BlindTargetCreatureAbility> {
        @Override
        public MapCodec<BlindTargetCreatureAbility> codec() {
            return ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("duration", 200).xmap(BlindTargetCreatureAbility::new, (it) -> it.duration);
        }
    }
}

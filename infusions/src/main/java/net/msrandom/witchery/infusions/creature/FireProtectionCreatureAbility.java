package net.msrandom.witchery.infusions.creature;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.msrandom.witchery.infusions.infusion.Infusion;
import net.msrandom.witchery.util.WitcheryWorldUtils;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

// TODO Merge with DrownPreventionCreatureAbility. Simply needs a damage source predicate and healing effect instance
public class FireProtectionCreatureAbility extends CreatureAbility {
    private final int cost;
    private final int duration;
    private final int amplifier;

    public FireProtectionCreatureAbility(int cost, int duration, int amplifier) {
        this.cost = cost;
        this.duration = duration;
        this.amplifier = amplifier;
    }

    @Override
    public Type<?> getType() {
        return InfusionsCreatureAbilitySerializers.INSTANCE.getFireProtection();
    }

    public int getCost() {
        return cost;
    }

    public int getDuration() {
        return duration;
    }

    public int getAmplifier() {
        return amplifier;
    }

    public static class Serializer implements Type<FireProtectionCreatureAbility> {
        @Override
        public MapCodec<FireProtectionCreatureAbility> codec() {
            return RecordCodecBuilder.mapCodec((instance) -> instance.group(
                    ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("cost", 3).forGetter((it) -> it.cost),
                    ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("duration", 200).forGetter((it) -> it.cost),
                    ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("amplifier", 0).forGetter((it) -> it.amplifier)
            ).apply(instance, FireProtectionCreatureAbility::new));
        }
    }
}

package net.msrandom.witchery.infusions.creature;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.msrandom.witchery.infusions.infusion.Infusion;
import net.msrandom.witchery.util.WitcheryWorldUtils;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

public class DrownPreventionCreatureAbility extends CreatureAbility {
    private final int cost;
    private final int duration;
    private final int amplifier;
    private final int air;

    public DrownPreventionCreatureAbility(int cost, int duration, int amplifier, int air) {
        this.cost = cost;
        this.duration = duration;
        this.amplifier = amplifier;
        this.air = air;
    }

    @Override
    public Type<?> getType() {
        return InfusionsCreatureAbilitySerializers.INSTANCE.getDrownPrevention();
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

    public int getAir() {
        return air;
    }

    public static class Serializer implements Type<DrownPreventionCreatureAbility> {
        @Override
        public MapCodec<DrownPreventionCreatureAbility> codec() {
            return RecordCodecBuilder.mapCodec((instance) ->
                    instance.group(
                            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("cost").forGetter((it) -> it.cost),
                            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("duration").forGetter((it) -> it.duration),
                            ExtraCodecs.UNSIGNED_BYTE.optionalFieldOf("amplifier", 0).forGetter((it) -> it.amplifier),
                            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("air").forGetter((it) -> it.air)
                    ).apply(instance, DrownPreventionCreatureAbility::new)
            );
        }
    }
}

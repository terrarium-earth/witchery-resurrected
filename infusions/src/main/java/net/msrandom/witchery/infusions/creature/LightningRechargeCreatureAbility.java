package net.msrandom.witchery.infusions.creature;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.msrandom.witchery.extensions.WitcheryExtendedData;
import net.msrandom.witchery.infusions.entity.InfusionsDataExtensions;
import net.msrandom.witchery.infusions.infusion.Infusion;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

public class LightningRechargeCreatureAbility extends CreatureAbility {
    private final int increase;

    public LightningRechargeCreatureAbility(int increase) {
        this.increase = increase;
    }

    @Override
    public Type<?> getType() {
        return InfusionsCreatureAbilitySerializers.INSTANCE.getLightningRecharge();
    }

    public int getIncrease() {
        return increase;
    }

    public static class Serializer implements Type<LightningRechargeCreatureAbility> {
        @Override
        public MapCodec<LightningRechargeCreatureAbility> codec() {
            return ExtraCodecs.POSITIVE_INT.optionalFieldOf("increase", 25)
                .xmap(LightningRechargeCreatureAbility::new, (it) -> it.increase);
        }
    }
}

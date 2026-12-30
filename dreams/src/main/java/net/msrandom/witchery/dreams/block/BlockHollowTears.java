package net.msrandom.witchery.dreams.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.msrandom.witchery.dreams.fluid.DreamFluids;
import net.msrandom.witchery.dreams.fluid.SpiritLiquid;
import net.msrandom.witchery.tags.CreatureTraits;
import net.msrandom.witchery.tags.WitcheryCreatureTraits;

public class BlockHollowTears extends SpiritLiquid {
    protected final MobEffectInstance normalEffect;
    protected final MobEffectInstance undeadEffect;

    public BlockHollowTears(Properties properties, MobEffectInstance normalEffect, MobEffectInstance undeadEffect) {
        super(DreamFluids.INSTANCE.getHollowTears(), properties);
        this.normalEffect = normalEffect;
        this.undeadEffect = undeadEffect;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide) {
            return;
        }

        if (!(entity instanceof LivingEntity livingEntity)) {
            return;
        }

        if (CreatureTraits.hasCreatureTrait(livingEntity, WitcheryCreatureTraits.INVERTED_HEALING_AND_HARM)) {
            if (!livingEntity.hasEffect(this.undeadEffect.getEffect())) {
                livingEntity.addEffect(new MobEffectInstance(this.undeadEffect));
            }
        } else if (!livingEntity.hasEffect(this.normalEffect.getEffect())) {
            livingEntity.addEffect(new MobEffectInstance(this.normalEffect));
        }
    }
}

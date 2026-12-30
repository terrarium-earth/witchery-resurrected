package net.msrandom.witchery.dreams.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.msrandom.witchery.dreams.WitcheryDreams;
import net.msrandom.witchery.dreams.entity.EntityNightmare;
import net.msrandom.witchery.dreams.fluid.DreamFluids;
import net.msrandom.witchery.dreams.fluid.SpiritLiquid;
import net.msrandom.witchery.dreams.item.DreamItems;
import net.msrandom.witchery.tags.CreatureTraits;
import net.msrandom.witchery.tags.WitcheryCreatureTraits;

public class BlockFlowingSpirit extends SpiritLiquid {
    private final MobEffectInstance beneficialEffect;
    private final MobEffectInstance harmfulEffect;

    public BlockFlowingSpirit(Properties properties, MobEffectInstance beneficialEffect, MobEffectInstance harmfulEffect) {
        super(DreamFluids.INSTANCE.getFlowingSpirit(), properties);
        this.beneficialEffect = beneficialEffect;
        this.harmfulEffect = harmfulEffect;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (
            level.dimension() != WitcheryDreams.SPIRIT_WORLD ||
                !BlockSpiritPortal.FRAME.test(level.getBlockState(pos.below())) ||
                state.getValue(getLevelProperty()) != 0 ||
                !BlockSpiritPortal.tryToCreatePortal(level, pos)
        ) {
            super.onPlace(state, level, pos, oldState, isMoving);
        }
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide) {
            return;
        }

        if (entity instanceof LivingEntity livingEntity) {
            if (CreatureTraits.hasCreatureTrait(livingEntity, WitcheryCreatureTraits.INVERTED_HEALING_AND_HARM) || livingEntity instanceof EntityNightmare) {
                if (!livingEntity.hasEffect(this.harmfulEffect.getEffect())) {
                    livingEntity.addEffect(new MobEffectInstance(this.harmfulEffect));
                }
            } else if (!livingEntity.hasEffect(this.beneficialEffect.getEffect())) {
                livingEntity.addEffect(new MobEffectInstance(this.beneficialEffect));
            }
        } else if (entity instanceof ItemEntity item) {
            ItemStack stack = item.getItem();

            if (stack.getItem() == DreamItems.getDisturbedCotton()) {
                item.setItem(stack.transmuteCopy(DreamBlocks.getWispyCotton()));
            }
        }
    }
}

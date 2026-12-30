package net.msrandom.witchery.brewing.potions;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.msrandom.witchery.potion.WitcheryPotion;
import net.msrandom.witchery.util.WitcheryWorldUtils;

public class PotionFloating extends WitcheryPotion {
    public PotionFloating(int color) {
        super(color);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        int depth = amplifier + 3;
        var level = entity.level();

        entity.fallDistance = 0.0f;

        boolean raised = false;

        for (int yOffset = 1; yOffset <= depth; ++yOffset) {
            if (!WitcheryWorldUtils.isAir(level, entity.blockPosition().below(yOffset))) {
                entity.setDeltaMovement(entity.getDeltaMovement().x, 0.25, entity.getDeltaMovement().z);
                raised = true;
                break;
            }
        }

        if (!raised) {
            entity.setDeltaMovement(entity.getDeltaMovement().x, (level.random.nextInt(5) == 0) ? -0.05 : 0.0, entity.getDeltaMovement().z);
        }

        return true;
    }
}

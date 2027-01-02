package net.msrandom.witchery.brewing.potions;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion;
import net.msrandom.witchery.item.brews.ItemSproutingBrew;
import net.msrandom.witchery.potion.WitcheryPotion;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PotionSprouting extends WitcheryPotion implements WitcheryBrewPotion {
    public PotionSprouting() {
        super(0xEAE6D4);
    }

    @Override
    public @NotNull MobEffect getEffect() {
        return this;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide && entity.level().random.nextInt(4) == 0) {
            ItemSproutingBrew.growBranch(
                entity.blockPosition().below(),
                entity.level(),
                Direction.UP,
                Math.min(amplifier, 10) + 1,
                entity.getBoundingBox().inflate(0.5),
                entity,
                true
            );
        }

        return true;
    }

    @Override
    public void affectBlock(@Nullable Entity source, @Nullable Entity thrower, boolean playerThrown, @Nullable Entity permissionEntity, @NotNull Level world, @NotNull BlockPos position, @NotNull Direction side, int radius, int amplifier, double effectScale, int strengthModifier) {
        AABB bounds = new AABB(position);
        ItemSproutingBrew.growBranch(position, world, side, amplifier * 2 + 8, bounds, permissionEntity, playerThrown);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 20 == 9;
    }
}

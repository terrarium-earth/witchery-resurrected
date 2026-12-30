package net.msrandom.witchery.brewing.potions;

import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.msrandom.witchery.potion.WitcheryPotion;

public class UndeadCurseMobEffect extends WitcheryPotion {
    public UndeadCurseMobEffect(int color) {
        super(MobEffectCategory.HARMFUL, color);
        this.setIncurable();
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 20 == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        var level = entity.level();

        if (level.isClientSide || !level.isDay()) {
            return true;
        }

        float f = entity.getLightLevelDependentMagicValue();
        if (f <= 0.5f || entity.isInWater() || level.random.nextFloat() >= f - 0.45f || !level.canSeeSky(entity.blockPosition())) {
            return true;
        }

        boolean burnEntity = true;

        ItemStack stack = entity.getItemBySlot(EquipmentSlot.HEAD);
        if (!stack.isEmpty() && !(entity instanceof Player)) {
            if (stack.isDamageableItem()) {
                stack.hurtAndBreak(level.random.nextInt(2), entity, EquipmentSlot.HEAD);
            }

            burnEntity = false;
        }

        if (burnEntity) {
            if (entity instanceof Player) {
                entity.hurt(level.damageSources().onFire(), (amplifier >= 3) ? 2.0f : 1.0f);
            } else {
                entity.igniteForSeconds(8);
            }
        }

        return true;
    }
}

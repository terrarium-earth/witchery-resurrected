package net.msrandom.witchery.brewing.potions;

import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.msrandom.witchery.potion.WitcheryPotion;

import java.util.List;

import static java.lang.Math.sqrt;

public class PotionAttractProjectiles extends WitcheryPotion {
    public PotionAttractProjectiles(int color) {
        super(MobEffectCategory.HARMFUL, color);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity target, int amplifier) {
        Level world = target.level();
        double radius = (1.0 + amplifier) * 3.0;
        AABB bounds = target.getBoundingBox().inflate(radius);

        for (Projectile projectile :  world.getEntitiesOfClass(Projectile.class, bounds)) {
            double velocitySq = projectile.getDeltaMovement().lengthSqr();
            double fastSpeedThreshold = 0.25;

            int projectileRequired = (velocitySq > fastSpeedThreshold) ? 1 : 10;

            if (projectile.tickCount < projectileRequired) {
                continue;
            }

            double x = target.getX() - projectile.getX();
            double y = target.getBoundingBox().minY + target.getBbHeight() * 0.75 - projectile.getY();
            double z = target.getZ() - projectile.getZ();
            double length = sqrt(x * x + z * z);

            if (length < 1.0E-7) {
                continue;
            }

            projectile.shoot(x, y, z, 1.0f, 1.0f);
        }

        return true;
    }
}

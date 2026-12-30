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
        List<Entity> projectileList = world.getEntitiesOfClass(Entity.class, bounds);
        for (Entity projetile : projectileList) {
            if (projetile instanceof Projectile) {
                double velocitySq = projetile.getDeltaMovement().lengthSqr();
                double fastSpeedThreshold = 0.25;

                int projectileRequired = (velocitySq > fastSpeedThreshold) ? 1 : 10;

                if (projetile.tickCount < projectileRequired) {
                    continue;
                }

                double x = target.getX() - projetile.getX();
                double y = target.getBoundingBox().minY + target.getBbHeight() * 0.75 - projetile.getY();
                double z = target.getZ() - projetile.getZ();
                double length = sqrt(x * x + z * z);
                if (length < 1.0E-7) {
                    continue;
                }
                ((Projectile) projetile).shoot(x, y, z, 1.0f, 1.0f);
            }
        }

        return true;
    }
}

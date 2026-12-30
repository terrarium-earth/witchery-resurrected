package net.msrandom.witchery.brewing.potions;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.msrandom.witchery.potion.WitcheryPotion;

import java.util.List;

import static java.lang.Math.abs;

public class PotionReflectProjectiles extends WitcheryPotion {
    public PotionReflectProjectiles(int color) {
        super(color);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        Level world = entity.level();
        double radius = 2.0;
        AABB bounds = entity.getBoundingBox().inflate(radius);
        List<Projectile> projectileList = world.getEntitiesOfClass(Projectile.class, bounds);
        for (Projectile projectile : projectileList) {
            if (projectile.getOwner() == entity) {
                continue;
            }

            var isMovingHorizontally = abs(projectile.getDeltaMovement().x) > 0.0 || abs(projectile.getDeltaMovement().z) > 0.0;
            var multiplier = (amplifier + 1.0) * -0.25;
            var yMultiplier = isMovingHorizontally ? multiplier : 1.0;

            projectile.setDeltaMovement(projectile.getDeltaMovement().multiply(multiplier, yMultiplier, multiplier));
        }

        return true;
    }
}

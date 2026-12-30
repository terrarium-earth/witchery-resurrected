package net.msrandom.witchery.rite.curse

import net.minecraft.util.Mth
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import kotlin.math.min

class SinkingCurse : Curse() {
    override fun affectEntity(level: Int, entity: LivingEntity) {
        if (entity !is Player) {
            if (!entity.level().isClientSide && entity.level().gameTime % 20L == 0L && entity.isInWater) {
                entity.setDeltaMovement(entity.deltaMovement.x, 1 + Mth.sign(entity.deltaMovement.y) * (level * 0.1).coerceAtMost(0.4), entity.deltaMovement.z)
            }
        } else {
            if (level > 0 && entity.isInWater) {
                if (entity.deltaMovement.y() < -0.02 && !entity.onGround()) {
                    entity.deltaMovement = entity.deltaMovement.multiply(1.0, 1.5 + min(0.05 * (level - 1), 0.2), 1.0)
                }
            } else if (level > 0) {
                if (!entity.abilities.instabuild && entity.mayFly() && entity.abilities.flying) {
                    entity.deltaMovement = entity.deltaMovement.subtract(0.0, 0.2, 0.0)
                }
            } else if (entity.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && !entity.abilities.instabuild && entity.mayFly() && entity.abilities.flying) {
                val effect = entity.getEffect(MobEffects.MOVEMENT_SLOWDOWN)
                if (effect != null && effect.amplifier > 4) {
                    entity.deltaMovement = entity.deltaMovement.subtract(0.0, 0.2, 0.0)
                }
            }
        }
    }
}

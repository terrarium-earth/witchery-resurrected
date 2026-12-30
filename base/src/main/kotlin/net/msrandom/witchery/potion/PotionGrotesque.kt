package net.msrandom.witchery.potion

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.animal.AbstractGolem
import net.minecraft.world.entity.monster.Witch
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.entity.EntityDemon
import net.msrandom.witchery.rite.effect.RiteEffectSanctity
import net.msrandom.witchery.util.isNotBoss

class PotionGrotesque(color: Int) : WitcheryPotion(color) {
    override fun isCurable(amplifier: Int): Boolean {
        return amplifier != SPECIAL_AMPLIFIER
    }

    override fun isPermanent(amplifier: Int): Boolean {
        return amplifier != SPECIAL_AMPLIFIER
    }

    override fun shouldApplyEffectTickThisTick(duration: Int, amplifier: Int): Boolean {
        return if (amplifier == SPECIAL_AMPLIFIER) {
            duration % 4 == 0
        } else {
            duration % 5 == 3
        }
    }

    override fun applyEffectTick(entity: LivingEntity, amplifier: Int): Boolean {
        val radius = 4.0f
        val bounds = AABB(entity.x - radius, entity.y - radius, entity.z - radius, entity.x + radius, entity.y + radius, entity.z + radius)
        val list: List<Mob> = entity.level().getEntitiesOfClass(Mob::class.java, bounds)
        for (victim in list) {
            if (entity !== victim && victim !is EntityDemon && victim.isNotBoss && victim !is AbstractGolem && (amplifier != SPECIAL_AMPLIFIER || victim !is Witch)) {
                RiteEffectSanctity.push(victim, entity.blockPosition())
            }
        }

        return true
    }

    companion object {
        const val SPECIAL_AMPLIFIER = Byte.MAX_VALUE * 2 + 1 // = 0xFF = 255
    }
}

package net.msrandom.witchery.entity.ai

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.target.TargetGoal
import net.minecraft.world.entity.ai.targeting.TargetingConditions
import net.msrandom.witchery.init.WitcheryMobEffects
import net.msrandom.witchery.potion.PotionEnslaved
import net.msrandom.witchery.util.getPlayer
import java.util.*

class EnslaverHurtByTargetGoal(val enslavedEntity: PathfinderMob) : TargetGoal(enslavedEntity, false) {
    var enslaversAttacker: LivingEntity? = null
    private var enslaversRevengeTimer = 0
    private val targetingConditions = TargetingConditions.forCombat().ignoreLineOfSight().ignoreInvisibilityTesting()

    init {
        this.flags = EnumSet.of(Flag.TARGET)
    }

    override fun canUse(): Boolean {
        if (!enslavedEntity.hasEffect(WitcheryMobEffects.ENSLAVED)) {
            return false
        }

        val owner = PotionEnslaved.getMobEnslaverId(enslavedEntity) ?: return false
        val enslaver: LivingEntity = enslavedEntity.level().getPlayer(owner) ?: return false
        enslaversAttacker = enslaver.lastHurtByMob

        val revengeTimer: Int = enslaver.lastHurtByMobTimestamp
        return revengeTimer != enslaversRevengeTimer && enslaversAttacker != null && this.canAttack(enslaversAttacker, targetingConditions)
    }

    override fun start() {
        mob.lastHurtByMob = enslaversAttacker!!
        mob.target = enslaversAttacker!!

        val enslaverId = PotionEnslaved.getMobEnslaverId(enslavedEntity)
        val enslaver = enslavedEntity.level().getPlayer(enslaverId)
        if (enslaver != null) {
            enslaversRevengeTimer = enslaver.lastHurtByMobTimestamp
        }

        super.start()
    }
}

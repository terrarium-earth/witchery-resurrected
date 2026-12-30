package net.msrandom.witchery.villages.entity

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.ai.goal.target.TargetGoal
import net.minecraft.world.entity.ai.targeting.TargetingConditions
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.entity.player.Player
import java.util.*

class DefendVillageTargetGoal(private val guard: EntityVillageGuard) : TargetGoal(guard, false, true) {
    private var potentialTarget: LivingEntity? = null
    private val attackTargeting: TargetingConditions = TargetingConditions.forCombat().range(64.0)

    init {
        this.flags = EnumSet.of(Flag.TARGET)
    }

    override fun canUse(): Boolean {
        val bounds = this.guard.boundingBox.inflate(10.0, 8.0, 10.0)
        val villagers = this.guard.level().getNearbyEntities(Villager::class.java, this.attackTargeting, this.guard, bounds)
        val candidatePlayers = this.guard.level().getNearbyPlayers(this.attackTargeting, this.guard, bounds)

        for (villager in villagers) {
            for (player in candidatePlayers) {
                if (villager.getPlayerReputation(player) <= -100) {
                    this.potentialTarget = player
                }
            }
        }

        val potentialTarget = this.potentialTarget
        return potentialTarget != null &&
                (potentialTarget !is Player || (!potentialTarget.isSpectator && !potentialTarget.isCreative))
    }

    override fun start() {
        this.guard.target = this.potentialTarget
        super.start()
    }
}

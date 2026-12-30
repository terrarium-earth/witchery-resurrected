package net.msrandom.witchery.entity.ai

import net.minecraft.world.entity.ai.goal.Goal
import net.msrandom.witchery.entity.EntityDemon
import java.util.*

class DemonTradeWithPlayerGoal(private val trader: EntityDemon) : Goal() {
    init {
        flags = EnumSet.of(Flag.MOVE, Flag.JUMP)
    }

    override fun canUse(): Boolean {
        if (!trader.isAlive) {
            return false
        }
        if (trader.isInWater) {
            return false
        }
        if (!trader.onGround()) {
            return false
        }
        if (trader.hurtMarked) {
            return false
        }

        val player = trader.tradingPlayer
        return player != null && trader.distanceToSqr(player) <= 16.0 && player.containerMenu != null
    }

    override fun start() {
        trader.navigation.stop()
    }

    override fun stop() {
        trader.tradingPlayer = null
    }
}

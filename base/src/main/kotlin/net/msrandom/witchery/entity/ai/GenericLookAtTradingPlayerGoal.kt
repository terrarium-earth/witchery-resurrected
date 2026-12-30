package net.msrandom.witchery.entity.ai

import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.trading.Merchant

class GenericLookAtTradingPlayerGoal<E>(private val merchant: E) : LookAtPlayerGoal(merchant, Player::class.java, 8.0f) where E : Merchant, E : Mob {
    override fun canUse(): Boolean {
        if (merchant.tradingPlayer != null) {
            this.lookAt = merchant.tradingPlayer
            return true
        }
        return false
    }
}

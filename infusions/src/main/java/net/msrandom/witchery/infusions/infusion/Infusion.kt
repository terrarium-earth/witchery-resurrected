package net.msrandom.witchery.infusions.infusion

import net.msrandom.witchery.infusions.WitcheryInfusions
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.msrandom.witchery.entity.familiar.hasFamiliarPower
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.infusions.InfusionsTags
import net.msrandom.witchery.infusions.entity.InfusionsDataExtensions
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.util.makeDescriptionId
import net.msrandom.witchery.util.playSoundAt
import net.msrandom.witchery.util.randomPitch
import java.util.*

abstract class Infusion {
    abstract val iconSpriteLocation: ResourceLocation

    val descriptionId: String
        get() = makeDescriptionId("infusion", REGISTRY.getKey(this))

    abstract fun onLeftClickEntity(level: Level, player: Player, otherEntity: Entity)
    abstract fun onUsingItemTick(stack: ItemStack, level: Level, player: Player, remainingUseDuration: Int)
    abstract fun releaseUsing(stack: ItemStack, level: Level, player: Player, countdown: Int)

    protected fun playSound(player: Player, sound: SoundEvent) {
        player.playSoundAt(sound, player.soundSource)
    }

    protected fun playFailSound(player: Player) {
        playSound(player, WitcherySounds.GENERIC_FAILURE.value())
    }

    fun infuse(player: Player) {
        InfusionsDataExtensions.INFUSION_CHARGES[player] = MAX_CHARGES
        InfusionsDataExtensions.INFUSION_TYPE[player] = Optional.of(this)
        InfusionsDataExtensions.CREATURE_POWER[player] = Optional.empty()
    }

    companion object {
        @JvmField
        val REGISTRY = WitcheryInfusions.REGISTRIES.builtIn<Infusion>(WitcheryInfusions.identifier("infusion"))

        @JvmField
        val DEFUSED_KEY: ResourceLocation = WitcheryInfusions.identifier("defused")

        const val FAMILIAR_COST_FACTOR: Int = 2
        const val NON_FAMILIAR_COST_FACTOR: Int = 3

        const val MAX_CHARGES: Int = NON_FAMILIAR_COST_FACTOR * 200

        @JvmStatic
        fun calculateIncrease(cost: Int): Int {
            return cost * NON_FAMILIAR_COST_FACTOR
        }

        @JvmStatic
        fun calculateCost(player: Player?, cost: Int): Int {
            val factor = if (player.hasFamiliarPower(InfusionsTags.FAMILIAR_INCREASES_INFUSION_CAPACITY)) {
                FAMILIAR_COST_FACTOR
            } else {
                NON_FAMILIAR_COST_FACTOR
            }

            return cost * factor
        }

        @JvmStatic
        @JvmOverloads
        fun consumeCharges(world: Level, player: Player, cost: Int, playFailSound: Boolean = true): Boolean {
            if (player.abilities.instabuild) {
                return true
            }

            val finalCost: Int = calculateCost(player, cost)

            val charges = InfusionsDataExtensions.INFUSION_CHARGES[player]

            if (charges - finalCost >= 0) {
                InfusionsDataExtensions.INFUSION_CHARGES[player] = charges - finalCost
                return true
            }

            if (playFailSound) {
                world.playSound(
                    null,
                    player.blockPosition(),
                    WitcherySounds.GENERIC_FAILURE.value(),
                    SoundSource.PLAYERS,
                    0.5f,
                    world.randomPitch,
                )
            }

            InfusionsDataExtensions.INFUSION_CHARGES[player] = 0
            return false
        }
    }
}

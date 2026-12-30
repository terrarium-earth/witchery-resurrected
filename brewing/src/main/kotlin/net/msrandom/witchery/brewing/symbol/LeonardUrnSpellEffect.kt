package net.msrandom.witchery.brewing.symbol

import net.minecraft.core.component.DataComponents
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.msrandom.witchery.brewing.entity.EntityBrewSpell
import net.msrandom.witchery.brewing.item.BrewingComponents
import net.msrandom.witchery.brewing.item.ItemLeonardUrn
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.spell.SpellEffect
import net.msrandom.witchery.util.forEach
import net.msrandom.witchery.util.playSoundAt
import net.msrandom.witchery.util.shootOffsetFromRotation

class LeonardUrnSpellEffect(private val spellSpot: Int) : SpellEffect(5) {
    override fun perform(world: Level, player: Player, level: Int) {
        fun apply(stack: ItemStack): Boolean {
            if ((stack.item as ItemLeonardUrn).slots < spellSpot + 1) {
                return false
            }

            val inv = stack.get(DataComponents.CONTAINER) ?: return false
            val potion = inv.getStackInSlot(spellSpot)

            if (potion.isEmpty) {
                return false
            }

            val brew = EntityBrewSpell(world, player, potion)
            brew.shootOffsetFromRotation(player, player.xRot, player.yRot, 0f, 2.375f, 1f)
            world.playSound(player, player.blockPosition(), SoundEvents.FENCE_GATE_OPEN, SoundSource.PLAYERS, 1.0F, player.random.nextFloat() * 0.1F + 0.9F)
            world.addFreshEntity(brew)

            return true
        }

        player.getItemInHand(getOppositeHand(player)).let {
            if (it.item is ItemLeonardUrn && apply(it)) {
                return
            }
        }

        for (i in 0 until player.inventory.containerSize) {
            val stack = player.inventory.getItem(i)
            if (stack.item is ItemLeonardUrn && apply(stack)) {
                return
            }
        }

        player.playSoundAt(WitcherySounds.GENERIC_FAILURE)
    }

    override fun getChargeCost(player: Player, level: Int): Int {
        fun apply(stack: ItemStack): Int {
            if ((stack.item as ItemLeonardUrn).slots >= spellSpot + 1) {
                val inv = stack.get(DataComponents.CONTAINER) ?: return super.getChargeCost(player, level)
                val potion = inv.getStackInSlot(spellSpot)
                val capacityUsed = potion.get(BrewingComponents.splashBrewData)?.capacityUsed ?: 0
                var baseLevel = capacityUsed * super.getChargeCost(player, level) / 5
                // TODO (goblins)
                /*val effect = player.getEffect(WitcheryMobEffects.WORSHIP)
                if (effect != null) {
                    if (effect.amplifier <= 0) {
                        baseLevel += baseLevel / 2
                    }
                } else {*/
                    baseLevel *= 2
                // }
                return baseLevel.coerceAtLeast(4)
            }
            return super.getChargeCost(player, level)
        }

        player.getItemInHand(getOppositeHand(player)).let { if (it.item is ItemLeonardUrn) return apply(it) }
        player.inventory.forEach { if (it.item is ItemLeonardUrn) return apply(it) }

        return super.getChargeCost(player, level)
    }

    private fun getOppositeHand(player: Player) = player.usedItemHand.let { if (it == InteractionHand.MAIN_HAND) InteractionHand.OFF_HAND else InteractionHand.MAIN_HAND }
}

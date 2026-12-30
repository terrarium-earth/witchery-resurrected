package net.msrandom.witchery.symbology.item

import net.msrandom.witchery.symbology.WitcherySymbology
import net.minecraft.ChatFormatting
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.UseAnim
import net.minecraft.world.level.Level
import net.msrandom.events.priority.CancellableEventArgs
import net.msrandom.events.priority.PriorityEventHandler
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.infusions.entity.InfusionsDataExtensions
import net.msrandom.witchery.infusions.infusion.Infusion
import net.msrandom.witchery.infusions.infusion.Infusions
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.spell.SpellEffect
import net.msrandom.witchery.symbology.WitcherySymbology.Companion.hasKnowledge
import net.msrandom.witchery.symbology.WitcherySymbology.Companion.popPreparedSpell
import net.msrandom.witchery.symbology.WitcherySymbology.Companion.requiresKnowledge
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.randomPitch
import kotlin.jvm.optionals.getOrNull

class ItemMysticBranch(properties: Properties) : Item(properties) {
    override fun getUseAnimation(stack: ItemStack) = UseAnim.BLOCK
    override fun getUseDuration(stack: ItemStack, entity: LivingEntity) = 36000
    override fun isFoil(stack: ItemStack) = true

    override fun use(world: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        val stack = player.getItemInHand(hand)

        if (world.isClientSide) {
            WitcherySymbology.mysticBranchHandler.reset()
        } else {
            player.popPreparedSpell()
        }

        player.startUsingItem(hand)
        return InteractionResultHolder(InteractionResult.SUCCESS, stack)
    }

    override fun onUseTick(level: Level, entity: LivingEntity, stack: ItemStack, remainingUseDuration: Int) {
        if (entity.level().isClientSide) {
            WitcherySymbology.mysticBranchHandler.draw()
        }
    }

    override fun releaseUsing(stack: ItemStack, world: Level, entity: LivingEntity, countdown: Int) {
        if (entity is Player) {
            if (world.isClientSide) {
                WitcherySymbology.mysticBranchHandler.reset()
            } else {
                val effect = entity.popPreparedSpell()

                fun fail(message: String) {
                    entity.displayClientMessage("$descriptionId.$message".asTranslated.withStyle(ChatFormatting.RED), true)
                    world.playSound(null, entity.blockPosition(), WitcherySounds.GENERIC_FAILURE.value(), entity.soundSource, 0.5f, entity.randomPitch)
                }

                val spell = effect?.result ?: return fail("unknown_symbol")

                val infusionType = InfusionsDataExtensions.INFUSION_TYPE[entity].getOrNull()
                val infusionCharges = InfusionsDataExtensions.INFUSION_CHARGES[entity]

                if (!entity.abilities.instabuild) {
                    if (infusionType == null || infusionCharges <= 0) {
                        return fail("no_infusion")
                    }

                    val hasKnowledge = spell.requiresKnowledge

                    if (spell.isCurse && !hasKnowledge && infusionType != Infusions.infernal) {
                        return fail("weak_infusion")
                    }

                    // TODO Event here where both knowledge & cooldowns can be checked in torment module
                    if (hasKnowledge && !entity.hasKnowledge(spell)) {
                        return fail("unknown_effect")
                    }

                    // if (!mysticBranchExtension[entity].canUse(spell)) return fail("cooldown")
                }

                val args = UseMysticBranchEventArgs(stack, spell, ::fail)
                USE_MYSTIC_BRANCH_EVENT.accept(entity, args)
                if (args.isCanceled) {
                    return
                }

                val level = if (effect.level > 1) {
                    /*
                    val worship = entity.getEffect(WitcheryMobEffects.WORSHIP)
                    if (worship != null) {
                        if (level <= worship.amplifier + 2) {
                            newLevel = level
                        }
                    }*/
                    1
                } else {
                    effect.level
                }

                val cost = spell.getChargeCost(entity, level)

                if (!Infusion.consumeCharges(world, entity, cost, false)) {
                    return fail("insufficient_infusion_power")
                }

                spell.perform(world, entity, level)
            }
        }
    }

    companion object {
        val USE_MYSTIC_BRANCH_EVENT = PriorityEventHandler<Player, UseMysticBranchEventArgs>()
    }

    class UseMysticBranchEventArgs(val stack: ItemStack, val spell: SpellEffect, private val failCallback: (String) -> Unit) : CancellableEventArgs() {
        fun fail(type: String) {
            failCallback(type)
            cancel()
        }
    }
}

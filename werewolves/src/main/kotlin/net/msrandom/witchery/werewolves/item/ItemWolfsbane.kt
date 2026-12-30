package net.msrandom.witchery.werewolves.item

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.level.Level
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.tags.contains
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.getEntityHitResult
import net.msrandom.witchery.util.playSoundAt
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.toolTipKey
import net.msrandom.witchery.werewolves.client.TransformationSounds

class ItemWolfsbane(properties: Properties) : Item(properties) {
    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag
    ) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)
        tooltipComponents.add(toolTipKey.asTranslated)
    }

    override fun use(world: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        if (world.isClientSide) {
            return super.use(world, player, hand)
        }

        val hit = player.getEntityHitResult(0.6667) ?: return super.use(world, player, hand)

        val stack = player.getItemInHand(hand)

        return if (hit.entity.let { it is LivingEntity && it in WitcheryWerewolves.LYCANTHROPE }) {
            hit.entity.playSound(TransformationSounds.ENTITY_WEREWOLF_HOWL, 0.5f, hit.entity.randomPitch)
            world.addNewParticles(ParticleTypes.FLAME, hit.entity.x, hit.entity.y, hit.entity.z, xOffset = 0.5, yOffset = 1.5)
            if (!player.abilities.instabuild) {
                stack.shrink(1)
            }
            InteractionResultHolder.success(stack)
        } else {
            player.playSoundAt(WitcherySounds.GENERIC_FAILURE)
            if (!player.abilities.instabuild) {
                stack.shrink(1)
            }
            InteractionResultHolder.fail(stack)
        }
    }
}

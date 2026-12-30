package net.msrandom.witchery.werewolves.item

import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionHand
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.item.UseAnim
import net.minecraft.world.level.Level
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.werewolves.client.TransformationSounds
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.summonEntity

class ItemHuntsHorn(properties: Properties) : Item(properties) {
    override fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltip: MutableList<Component>, tooltipFlag: TooltipFlag) {
        super.appendHoverText(stack, context, tooltip, tooltipFlag)
        tooltip.add("$descriptionId.tip".asTranslated)
    }

    override fun getUseAnimation(stack: ItemStack) = UseAnim.BOW
    override fun getUseDuration(stack: ItemStack, entity: LivingEntity) = 40

    override fun onUseTick(level: Level, player: LivingEntity, stack: ItemStack, countdown: Int) {
        if (player is Player && !level.isClientSide && countdown == 1) {
            level.playSound(null, player.blockPosition(), TransformationSounds.ITEM_HORN_USE, player.soundSource, 1.0f, 1.0f)
            val huntsman = level.summonEntity(WitcheryEntities.hornedHuntsman, MobSpawnType.TRIGGERED, player.blockPosition(), 2, 8) {
                level().playSound(null, x, y, z, SoundEvents.WITHER_SPAWN, soundSource, 0.5f, randomPitch)
                level().addNewParticles(ParticleTypes.POOF, x, y, z, yOffset = bbHeight.toDouble())
            }
            if (huntsman != null) {
                huntsman.causeExplosiveEntrance()
                huntsman.setPersistenceRequired()
                huntsman.ignite()
                stack.hurtAndBreak(2, player, LivingEntity.getSlotForHand(player.usedItemHand))
            }
        }
    }

    override fun use(world: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        player.startUsingItem(hand)
        return InteractionResultHolder(InteractionResult.SUCCESS, player.getItemInHand(hand))
    }
}

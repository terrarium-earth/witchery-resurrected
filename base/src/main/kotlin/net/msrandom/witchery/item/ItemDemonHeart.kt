package net.msrandom.witchery.item

import net.minecraft.core.Direction
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.StandingAndWallBlockItem
import net.minecraft.world.item.UseAnim
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.init.WitcheryBlocks

class ItemDemonHeart(block: Block, properties: Properties) :
    StandingAndWallBlockItem(block, WitcheryBlocks.WALL_DEMON_HEART, properties, Direction.DOWN) {
    companion object {
        private val EFFECTS = arrayOf(
            MobEffectInstance(MobEffects.HEALTH_BOOST, 1200 * 2, 4),
            MobEffectInstance(MobEffects.REGENERATION, 1200 * 2, 1),
            MobEffectInstance(MobEffects.DAMAGE_BOOST, 1200 * 2, 2),
            MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200 * 2, 2),
            MobEffectInstance(MobEffects.FIRE_RESISTANCE, 1200 * 2, 2),
            MobEffectInstance(MobEffects.CONFUSION, 1200 * 2),
            MobEffectInstance(MobEffects.HUNGER, 1200 * 3, 1)
        )
    }

    override fun getUseDuration(stack: ItemStack, entity: LivingEntity) = 32
    override fun getUseAnimation(stack: ItemStack) = UseAnim.EAT

    override fun useOn(useOnContext: UseOnContext): InteractionResult {
        if (useOnContext.player?.isShiftKeyDown == true) {
            return super.useOn(useOnContext)
        }

        return InteractionResult.PASS
    }

    override fun use(world: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        if (!player.isShiftKeyDown) {
            player.startUsingItem(hand)
            return InteractionResultHolder(InteractionResult.SUCCESS, player.getItemInHand(hand))
        }
        return super.use(world, player, hand)
    }

    override fun finishUsingItem(stack: ItemStack, level: Level, entity: LivingEntity): ItemStack {
        if (entity is Player && !entity.abilities.instabuild) {
            stack.shrink(1)
        }

        for (effect in EFFECTS) {
            entity.addEffect(MobEffectInstance(effect))
        }

        entity.igniteForSeconds(2640f)
        return super.finishUsingItem(stack, level, entity)
    }
}

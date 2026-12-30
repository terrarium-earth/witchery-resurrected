package net.msrandom.witchery.item

import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.UseAnim
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.getRelativeBlockHitResult
import net.msrandom.witchery.util.randomPitch

class ItemDiviner(private val blockToDetect: Block, properties: Properties) : Item(properties) {
    override fun getUseAnimation(stack: ItemStack) = UseAnim.BOW
    override fun getUseDuration(stack: ItemStack, entity: LivingEntity) = 400

    override fun onUseTick(level: Level, entity: LivingEntity, stack: ItemStack, remainingUseDuration: Int) {
        if (entity !is Player || level.isClientSide) {
            return
        }

        val stack = entity.getItemInHand(entity.swingingArm)
        val elapsedTicks = getUseDuration(stack, entity) - remainingUseDuration
        val hit = entity.getRelativeBlockHitResult(1.2)
        if (hit == null || hit.direction != Direction.UP) {
            level.playSound(null, entity.blockPosition(), WitcherySounds.GENERIC_FAILURE.value(), entity.soundSource, 0.5f, level.randomPitch)
            entity.stopUsingItem()
            return
        }

        val block = level.getBlockState(hit.blockPos.below(elapsedTicks)).block
        var foundBlock = false
        var foundSomething = false
        if (block === blockToDetect) {
            foundBlock = true
            foundSomething = true
        } else if (block === Blocks.BEDROCK) {
            foundSomething = true
        }

        if (!foundSomething && (hit.blockPos.y - elapsedTicks) > 1) {
            return
        }

        val (particle, sound) = if (foundBlock) {
            ParticleTypes.ENCHANTED_HIT to SoundEvents.EXPERIENCE_ORB_PICKUP
        } else {
            ParticleTypes.SMOKE to WitcherySounds.GENERIC_FAILURE.value()
        }

        level.playSound(null, hit.blockPos, sound, SoundSource.PLAYERS, 0.5f, level.randomPitch)
        level.addNewParticles(particle, hit.blockPos.x + 0.5, hit.blockPos.y.toDouble(), hit.blockPos.z + 0.5, xOffset = 0.5, yOffset = 0.5)
        entity.stopUsingItem()
        stack.hurtAndBreak(DAMAGE_PER_USE, entity, LivingEntity.getSlotForHand(entity.swingingArm))
    }

    override fun use(world: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        player.startUsingItem(hand)
        return InteractionResultHolder(InteractionResult.SUCCESS, player.getItemInHand(hand))
    }

    companion object {
        private const val DAMAGE_PER_USE = 1
    }
}

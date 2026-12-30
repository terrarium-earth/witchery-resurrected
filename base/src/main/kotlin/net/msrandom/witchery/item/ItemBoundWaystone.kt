package net.msrandom.witchery.item

import net.minecraft.core.GlobalPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.makeDescriptionId
import net.msrandom.witchery.util.toolTipKey
import net.msrandom.witchery.util.translationComponent

class ItemBoundWaystone(properties: Properties) : Item(properties) {
    // TODO (foresight)
/*
    override fun onItemUseFirst(player: Player, world: Level, pos: BlockPos, side: Direction, hitX: Float, hitY: Float, hitZ: Float, hand: InteractionHand): InteractionResult {
        val state = world.getBlockState(pos)
        val stack = player.getItemInHand(hand)
        if (state.isOf(WitcheryBlocks.CRYSTAL_BALL)) {
            if (!world.isClientSide && net.msrandom.witchery.foresight.block.BlockCrystalBall.tryConsumePower(world, player, pos)) {
                val tag = stack.tag
                if (tag != null) {
                    // If the same dimension and the distance is less than 150 blocks, we start using the item
                    if (
                        tag.getInt("Dimension") == player.dimension &&
                        player.distanceToSqr(
                            tag.getInt("X").toDouble(),
                            tag.getInt("Y").toDouble(),
                            tag.getInt("Z").toDouble()
                        ) <= 22500
                    ) {
                        player.usedItemHand = hand
                    } else {
                        // Else fail
                        world.playSound(
                            null,
                            player.position,
                            WitcherySounds.GENERIC_FAILURE,
                            player.soundSource,
                            0.5f,
                            world.randomPitch
                        )
                    }
                } else {
                    world.playSound(
                        null,
                        player.position,
                        WitcherySounds.GENERIC_FAILURE,
                        player.soundSource,
                        0.5f,
                        world.randomPitch
                    )
                }
            } else if (world.isClientSide) {
                player.usedItemHand = hand
            }
            return if (!world.isClientSide) InteractionResult.SUCCESS else InteractionResult.PASS
        }
        return super.onItemUseFirst(player, world, pos, side, hitX, hitY, hitZ, hand)
    }

    override fun onUseTick(stack: ItemStack, player: LivingEntity, countdown: Int) {
        super.onUseTick(stack, player, countdown)
        val elapsedTicks = stack.useDuration - countdown
        if (player is ServerPlayer) {
            if (elapsedTicks == 0) {
                val tag = stack.getOrCreateTag()
                val eye = net.msrandom.witchery.foresight.entity.EntityEye(player.world)
                eye.moveTo(
                    tag.getInt("X").toDouble(),
                    tag.getInt("Y").toDouble(),
                    tag.getInt("Z").toDouble(),
                    player.yRot,
                    90.0f
                )
                player.world.addFreshEntity(eye)
                sendTo(
                    PacketEyePosition(eye, true),
                    player
                )
            }
        }
    }

    override fun releaseUsing(stack: ItemStack, level: Level, entity: LivingEntity, timeLeft: Int) {
        super.releaseUsing(stack, level, entity, timeLeft)
        stop(entity)
    }

    override fun finishUsingItem(stack: ItemStack, level: Level, entity: LivingEntity): ItemStack {
        stop(entity)
        return super.finishUsingItem(stack, level, entity)
    }

    private fun stop(entity: LivingEntity) {
        if (entity is ServerPlayer) {
            sendTo(PacketEyePosition(null, false), entity)
        }
    }

    override fun getUseDuration(stack: ItemStack, entity: LivingEntity) = 1200*/

    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag,
    ) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)

        stack.get(WitcheryComponents.locationBinding)?.locationComponent(stack.item)?.let(tooltipComponents::add)
    }

    companion object {
        fun GlobalPos.locationComponent(item: Item) = translationComponent(
            item.toolTipKey,
            makeDescriptionId("dimension", dimension().location()).asTranslated,
            pos().x,
            pos().y,
            pos().z,
        )
    }
}

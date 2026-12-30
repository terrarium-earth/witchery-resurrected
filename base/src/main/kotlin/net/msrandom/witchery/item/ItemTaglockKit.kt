package net.msrandom.witchery.item

import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemUtils
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BedBlock
import net.minecraft.world.level.block.state.properties.BedPart
import net.minecraft.world.phys.Vec2
import net.msrandom.witchery.config.WitcheryConfigOptions
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.tags.WitcheryTags
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.util.EntityBinding
import net.msrandom.witchery.util.asRadians
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.boundEntity
import net.msrandom.witchery.util.entityName
import net.msrandom.witchery.util.playSoundAt
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.sendOverlayMessage
import java.util.*
import kotlin.math.cos
import kotlin.math.sin

class ItemTaglockKit(private val bound: Boolean, properties: Properties) : Item(properties) {
    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag
    ) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)
        if (bound) {
            val bound = getBoundEntityName(stack, context.level())
            if (bound != null) {
                tooltipComponents.add(bound.copy().withStyle(ChatFormatting.DARK_PURPLE))
            }
        } else {
            tooltipComponents.add("$descriptionId.unbound".asTranslated)
        }
    }

    override fun onItemUseFirst(stack: ItemStack, context: UseOnContext): InteractionResult {
        val player = context.player ?: return super.onItemUseFirst(stack, context)

        val hand = context.hand
        val level = context.level
        var pos = context.clickedPos
        val state = level.getBlockState(pos)
        val block = state.block

        if (!block.isBed(state, level, pos, player)) {
            return super.onItemUseFirst(stack, context)
        }

        if (state.getValue(BedBlock.PART) != BedPart.HEAD) {
            pos = pos.relative(state.getValue(BedBlock.FACING))
            if (level.getBlockState(pos).block !is BedBlock) {
                level.playSound(null, player.blockPosition(), WitcherySounds.GENERIC_FAILURE.value(), player.soundSource, 0.5f, level.randomPitch)
                return InteractionResult.sidedSuccess(level.isClientSide())
            }
        }

        if (player.isShiftKeyDown) {
            if (!level.isClientSide) {
                setPlayerTaglock(player, stack, player, hand)
                return InteractionResult.CONSUME
            } else {
                return InteractionResult.SUCCESS
            }
        }

        if (!level.isClientSide) {
            if (bindPlayerBed(stack, player, level, pos, hand)) {
                return InteractionResult.CONSUME
            }

            level.playSound(null, player.blockPosition(), WitcherySounds.GENERIC_FAILURE.value(), player.soundSource, 0.5f, level.randomPitch)
        }

        return InteractionResult.sidedSuccess(level.isClientSide())
    }

    override fun interactLivingEntity(
        stack: ItemStack,
        player: Player,
        target: LivingEntity,
        hand: InteractionHand
    ): InteractionResult {
        if (target.type.`is`(WitcheryTags.NOT_TAGLOCKABLE)) {
            return InteractionResult.PASS
        }

        if (player.level().isClientSide()) {
            return InteractionResult.SUCCESS
        }

        if (target is Player && !canTaglockPlayer(player, target)) {
            player.sendOverlayMessage("${WitcheryGeneralItems.TAGLOCK_KIT.descriptionId}.player_noticed_taglock".asTranslated.withStyle(ChatFormatting.RED))
            target.sendOverlayMessage("${WitcheryGeneralItems.TAGLOCK_KIT.descriptionId}.noticed_taglock".asTranslated.withStyle(ChatFormatting.GREEN))

            return InteractionResult.CONSUME
        }

        val newStack = ItemStack(WitcheryGeneralItems.BOUND_TAGLOCK_KIT)
        setEntityTaglock(newStack, player, target)
        player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, newStack))

        return InteractionResult.CONSUME
    }

    // TODO (release) Test if this works
    private fun bindPlayerBed(stack: ItemStack, player: Player, level: Level, pos: BlockPos, hand: InteractionHand): Boolean {
        var boundId: UUID? = null
        val boundEntity = getBoundEntity(level, stack)

        if (boundEntity is Player) {
            boundId = boundEntity.getUUID()
        }

        val players = level.players().filter {
            (it as ServerPlayer).respawnPosition == pos
        }

        if (players.isEmpty()) {
            return false
        }

        if (boundId == null) {
            return setPlayerTaglock(player, stack, players.first(), hand)
        }

        var taglockSaved = false

        var found = false
        var i = 0
        while (i < players.size && !found) {
            if (players[i].uuid == boundId) {
                val nextIndex = if (i == players.lastIndex) {
                    0
                } else {
                    i + 1
                }

                taglockSaved = setPlayerTaglock(player, stack, players[nextIndex], hand)
                found = true
            }
            ++i
        }

        if (!found) {
            taglockSaved = setPlayerTaglock(player, stack, players.first(), hand)
        }

        return taglockSaved
    }

    private fun setPlayerTaglock(player: Player, stack: ItemStack, victim: Player, hand: InteractionHand): Boolean {
        if (!isTaglockRestricted(player, victim)) {
            setEntityTaglock(player, stack, victim, hand)
            return true
        }
        return false
    }

    companion object {
        fun isTaglockRestricted(collector: Player, target: LivingEntity): Boolean {
            if (target !is Player || collector == target) {
                return false
            }

            if (WitcheryConfigOptions.noPvpTaglock && !collector.canHarmPlayer(target)) {
                return true
            }

            return WitcheryConfigOptions.noOpTaglock && target.server!!.playerList.isOp(target.gameProfile)
        }

        fun setEntityTaglock(world: Level, player: Player, stack: ItemStack, victim: UUID, hand: InteractionHand?) {
            if (!world.isClientSide) {
                val entity = (world as ServerLevel).getEntity(victim) as? LivingEntity

                if (entity != null) {
                    setEntityTaglock(player, stack, entity, hand)
                }
            }
        }

        fun setEntityTaglock(player: Player, stack: ItemStack, victim: LivingEntity, hand: InteractionHand?) {
            val newStack = ItemStack(WitcheryGeneralItems.BOUND_TAGLOCK_KIT)
            newStack.set(WitcheryComponents.entityBinding, EntityBinding.from(victim))
            player.playSoundAt(SoundEvents.EXPERIENCE_ORB_PICKUP)
            if (stack.count == 1) {
                player.setItemInHand(hand, newStack)
            } else {
                stack.shrink(1)
                if (!player.addItem(newStack)) {
                    player.spawnAtLocation(newStack)
                }
            }
        }

        private fun canTaglockPlayer(taglockHolder: Player, victim: LivingEntity): Boolean {
            if (isTaglockRestricted(taglockHolder, victim)) {
                return false
            }

            val sourceFacing = taglockHolder.yHeadRot.asRadians().let {
                Vec2(cos(it), sin(it))
            }

            val targetFacing = victim.yHeadRot.asRadians().let {
                Vec2(cos(it), sin(it))
            }

            val chance = if (sourceFacing.dot(targetFacing) > 0.5) {
                if (taglockHolder.isShiftKeyDown) {
                    0.6
                } else {
                    0.3
                }
            } else if (taglockHolder.isInvisible) {
                0.11
            } else {
                0.01
            }

            return taglockHolder.level().random.nextDouble() < chance
        }

        fun setEntityTaglock(stack: ItemStack, player: Player?, entity: LivingEntity) {
            stack.set(WitcheryComponents.entityBinding, EntityBinding.from(entity))

            player?.playSoundAt(SoundEvents.EXPERIENCE_ORB_PICKUP)
        }

        fun getBoundEntityName(stack: ItemStack, level: Level?) = stack.get(WitcheryComponents.entityBinding)?.entityName(level)

        fun containsTaglockForEntity(stack: ItemStack, entity: Entity) = stack.get(WitcheryComponents.entityBinding)?.id == entity.uuid

        @JvmStatic
        fun getBoundEntity(level: Level, stack: ItemStack) =
            stack.get(WitcheryComponents.entityBinding)?.boundEntity(level)
    }
}

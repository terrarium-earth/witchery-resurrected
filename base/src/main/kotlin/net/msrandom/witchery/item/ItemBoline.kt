package net.msrandom.witchery.item

import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.tags.BlockTags
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.EquipmentSlotGroup
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.SwordItem
import net.minecraft.world.item.Tier
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.component.ItemAttributeModifiers
import net.minecraft.world.item.component.Tool
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.gameevent.GameEvent
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.tags.WitcheryTags
import net.msrandom.witchery.util.translationComponent
import net.neoforged.neoforge.common.IShearable
import net.neoforged.neoforge.common.ItemAbilities
import net.neoforged.neoforge.common.ItemAbility
import java.util.List

class ItemBoline(tier: Tier, properties: Properties) : SwordItem(tier, properties, TOOL) {
    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag
    ) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)
        tooltipComponents.add(translationComponent("$descriptionId.tip", "\n"))
    }

    override fun mineBlock(stack: ItemStack, world: Level, state: BlockState, pos: BlockPos, entity: LivingEntity): Boolean {
        val block = state.block

        // The blocks that shears can mine typically do not harm the boline (except for magical leaves)
        // The blocks that can be instantly destroyed also do not harm the boline
        if (
            (state.`is`(BlockTags.LEAVES) && !state.`is`(WitcheryTags.MAGICAL_LEAVES)) ||
            state.`is`(Blocks.COBWEB) ||
            block == Blocks.SHORT_GRASS ||
            block == Blocks.FERN ||
            block == Blocks.DEAD_BUSH ||
            block == Blocks.HANGING_ROOTS ||
            block == Blocks.VINE ||
            block == Blocks.TRIPWIRE ||
            state.`is`(BlockTags.WOOL) ||
            state.getDestroySpeed(world, pos) == 0.0f
        ) {
            return true
        }

        stack.hurtAndBreak(2, entity, EquipmentSlot.MAINHAND)

        return true
    }

    override fun interactLivingEntity(stack: ItemStack, player: Player, entity: LivingEntity, hand: InteractionHand): InteractionResult {
        if (entity !is IShearable) {
            return InteractionResult.PASS
        }

        val pos = entity.blockPosition()

        if (!entity.isShearable(player, stack, entity.level(), pos)) {
            return InteractionResult.PASS
        }

        val drops = entity.onSheared(player, stack, entity.level(), pos)

        if (!entity.level().isClientSide) {
            for (drop in drops) {
                entity.spawnShearedDrop(entity.level(), pos, drop)
            }
        }

        entity.gameEvent(GameEvent.SHEAR, player)

        if (!entity.level().isClientSide) {
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand))
        }

        return InteractionResult.sidedSuccess(entity.level().isClientSide)
    }

    override fun canPerformAction(stack: ItemStack, itemAbility: ItemAbility) =
        itemAbility in ItemAbilities.DEFAULT_SHEARS_ACTIONS

    companion object {
        val TOOL = Tool(
            listOf(
                Tool.Rule.minesAndDrops(listOf(Blocks.COBWEB), 15.0f),
                Tool.Rule.minesAndDrops(BlockTags.LEAVES, 15.0f),
                Tool.Rule.overrideSpeed(BlockTags.WOOL, 5.0f),
                Tool.Rule.minesAndDrops(listOf(Blocks.VINE, Blocks.GLOW_LICHEN, WitcheryBlocks.SPANISH_MOSS, WitcheryBlocks.EMBER_MOSS), 2.0f),
                Tool.Rule.minesAndDrops(WitcheryTags.REQUIRES_BOLINE_FOR_DROPS, 1f),
            ),
            1f,
            1,
        )

        fun createAttributes(tier: Tier, attackDamage: Double): ItemAttributeModifiers = ItemAttributeModifiers.builder().add(
            Attributes.ATTACK_DAMAGE,
            AttributeModifier(
                BASE_ATTACK_DAMAGE_ID,
                attackDamage + tier.attackDamageBonus.toDouble(),
                AttributeModifier.Operation.ADD_VALUE,
            ),
            EquipmentSlotGroup.MAINHAND,
        ).build()
    }
}

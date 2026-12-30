package net.msrandom.witchery.item

import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.EquipmentSlotGroup
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.*
import net.minecraft.world.item.component.ItemAttributeModifiers
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.util.translationComponent
import net.neoforged.neoforge.common.ItemAbilities
import net.neoforged.neoforge.common.ItemAbility

class ItemHuntsmanSpear(tier: Tier, properties: Properties) : SwordItem(tier, properties) {
    override fun getUseAnimation(stack: ItemStack) = UseAnim.BLOCK

    override fun getUseDuration(stack: ItemStack, entity: LivingEntity): Int {
        return 72000
    }

    override fun isFoil(stack: ItemStack): Boolean {
        return true
    }

    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag,
    ) {
        tooltipComponents.add(translationComponent("$descriptionId.tip", "\n"))
    }

    override fun canAttackBlock(state: BlockState, level: Level, pos: BlockPos, player: Player) = false

    override fun use(level: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        player.startUsingItem(hand)
        return InteractionResultHolder.success(player.getItemInHand(hand))
    }

    override fun canPerformAction(stack: ItemStack, itemAbility: ItemAbility) =
        itemAbility == ItemAbilities.SHIELD_BLOCK

    companion object {
        private val BASE_KNOCKBACK_RESISTANCE_ID = WitcheryResurrected.identifier("base_knockback_resistance")

        fun createAttributes(effectiveTier: Tier, attackDamage: Float): ItemAttributeModifiers {
            return ItemAttributeModifiers.builder()
                .add(
                    Attributes.ATTACK_DAMAGE,
                    AttributeModifier(
                        BASE_ATTACK_DAMAGE_ID,
                        (attackDamage + effectiveTier.attackDamageBonus).toDouble(),
                        AttributeModifier.Operation.ADD_VALUE
                    ),
                    EquipmentSlotGroup.MAINHAND,
                )
                .add(
                    Attributes.KNOCKBACK_RESISTANCE,
                    AttributeModifier(BASE_KNOCKBACK_RESISTANCE_ID, 1.0, AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.MAINHAND,
                )
                .build()
        }
    }
}

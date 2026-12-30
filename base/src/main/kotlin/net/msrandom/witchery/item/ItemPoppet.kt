package net.msrandom.witchery.item

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.SlotAccess
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.ClickAction
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.util.asComponent
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.entityName
import net.msrandom.witchery.util.playSoundAt
import net.msrandom.witchery.util.translationComponent

open class ItemPoppet(properties: Properties) : Item(properties), Taglockable {
    override fun overrideOtherStackedOnMe(
        stack: ItemStack,
        other: ItemStack,
        slot: Slot,
        action: ClickAction,
        player: Player,
        access: SlotAccess,
    ): Boolean {
        if (action == ClickAction.SECONDARY) {
            return false
        }

        if (!other.`is`(WitcheryGeneralItems.BOUND_TAGLOCK_KIT)) {
            return false
        }

        if (hasTargetTaglock && stack.has(WitcheryComponents.targetEntityBinding)) {
            return false
        }

        val hasBaseBinding = stack.has(WitcheryComponents.entityBinding)

        if (!hasTargetTaglock && hasBaseBinding) {
            return false
        }

        val binding = other.get(WitcheryComponents.entityBinding) ?: return false

        if (hasBaseBinding) {
            stack.set(WitcheryComponents.targetEntityBinding, binding)
        } else {
            stack.set(WitcheryComponents.entityBinding, binding)
        }

        other.consume(1, player)

        player.playSoundAt(SoundEvents.EXPERIENCE_ORB_PICKUP)

        return true
    }

    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag,
    ) {
        val entityBindingName = ItemTaglockKit.getBoundEntityName(stack, context.level())

        if (entityBindingName == null) {
            tooltipComponents.add("${WitcheryGeneralItems.TAGLOCK_KIT.descriptionId}.unbound".asTranslated)

            tooltipComponents.add(
                translationComponent(
                    "${WitcheryGeneralItems.TAGLOCK_KIT.descriptionId}.taglock_merge",
                    WitcheryGeneralItems.BOUND_TAGLOCK_KIT.description
                        .copy()
                        .withStyle(ChatFormatting.ITALIC)
                        .withStyle(ChatFormatting.BOLD)
                )
            )
        } else {
            tooltipComponents.add(entityBindingName.copy().withStyle(ChatFormatting.DARK_PURPLE))
        }
    }
}

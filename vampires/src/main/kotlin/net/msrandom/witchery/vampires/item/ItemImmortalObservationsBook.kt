package net.msrandom.witchery.vampires.item

import net.minecraft.network.chat.Component
import net.minecraft.world.entity.SlotAccess
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.ClickAction
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.item.WitcheryItemBook
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.translationComponent

class ItemImmortalObservationsBook(properties: Properties) : WitcheryItemBook(properties) {
    override fun overrideOtherStackedOnMe(
        stack: ItemStack,
        other: ItemStack,
        slot: Slot,
        action: ClickAction,
        player: Player,
        access: SlotAccess,
    ): Boolean {
        if (!other.`is`(VampireItems.tornPage)) {
            return false
        }

        val level = stack.getOrDefault(VampireComponents.level, 0)
        val needed = 9 - level

        if (needed <= 0) {
            return false
        }

        val toTake = other.count.coerceAtMost(needed)

        other.shrink(toTake)

        stack.set(VampireComponents.level, level + toTake)

        return true
    }

    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag,
    ) {
        tooltipComponents.add("$descriptionId.tip".asTranslated)

        if (stack.getOrDefault(VampireComponents.level, 0) < 9) {
            tooltipComponents.add(
                translationComponent(
                    "$descriptionId.torn_page_merge",
                    VampireItems.tornPage.description,
                ),
            )
        }
    }

    companion object {
        const val BASE_PAGES = 5
        const val UNIMPORTANT_TORN_PAGES = 2
        const val EXTRA_PAGE_LEVEL_THRESHOLD = 7

        fun maxPage(bookLevel: Int): Int {
            val extraPages = if (bookLevel > EXTRA_PAGE_LEVEL_THRESHOLD) {
                // Level 8 has an extra page, so account for that
                1
            } else {
                0
            }

            return BASE_PAGES + bookLevel + extraPages
        }
    }
}

package net.msrandom.witchery.brewing.item

import net.minecraft.core.component.DataComponents
import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.MenuProvider
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.tooltip.TooltipComponent
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.component.ItemContainerContents
import net.minecraft.world.level.Level
import net.msrandom.witchery.brewing.inventory.ContainerLeonardsUrn
import net.msrandom.witchery.util.translationComponent
import java.util.Optional

class ItemLeonardUrn(properties: Properties, val slots: Int) : Item(properties) {
    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component?>,
        tooltipFlag: TooltipFlag
    ) {
        tooltipComponents.add(translationComponent("${BrewingItems.leonardsUrns[0].descriptionId}.tip"))
    }

    override fun use(world: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack?> {
        val stack = player.getItemInHand(hand)
        player.startUsingItem(hand)
        if (!world.isClientSide) {
            player.openMenu(object : MenuProvider {
                override fun getDisplayName() = stack.hoverName

                override fun createMenu(
                    containerId: Int,
                    playerInventory: Inventory,
                    player: Player
                ) = ContainerLeonardsUrn(containerId, playerInventory)
            })
        }

        return InteractionResultHolder<ItemStack?>(InteractionResult.SUCCESS, stack)
    }

    override fun isFoil(stack: ItemStack) = true

    override fun getTooltipImage(stack: ItemStack): Optional<TooltipComponent> {
        val container = stack[DataComponents.CONTAINER]?.takeIf { it.slots > 0 }
        val component = container?.let {
            ComponentPouchItem.PouchTooltipComponent(it, -1)
        }

        return Optional.ofNullable(component)
    }
}

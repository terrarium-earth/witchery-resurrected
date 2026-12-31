package net.msrandom.witchery.brewing.item

import net.minecraft.core.component.DataComponentType
import net.minecraft.network.chat.Component
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.SlotAccess
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.ClickAction
import net.minecraft.world.inventory.Slot
import net.minecraft.world.inventory.tooltip.TooltipComponent
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.component.ItemContainerContents
import net.minecraft.world.level.Level
import net.msrandom.witchery.util.asComponent
import java.util.*
import kotlin.streams.asSequence

class ComponentPouchItem(properties: Properties) : Item(properties) {
    override fun use(level: Level, player: Player, usedHand: InteractionHand): InteractionResultHolder<ItemStack> {
        val stack = player.getItemInHand(usedHand)
        val component = activeContainerComponent(stack)

        val container = stack.getOrDefault(component, ItemContainerContents.EMPTY)

        if (container.slots <= 0) {
            return super.use(level, player, usedHand)
        }

        val targetIndex = stack.getOrDefault(BrewingComponents.activePouchSlot, 0)

        val updatedItem = container.getStackInSlot(targetIndex)

        player.drop(updatedItem.split(1), true)

        if (!updatedItem.isEmpty) {
            val items = container
                .nonEmptyStream()
                .asSequence()
                .mapIndexed { index, stack ->
                    if (index == targetIndex) {
                        updatedItem
                    } else {
                        stack
                    }
                }
                .toList()

            val updatedContainer = ItemContainerContents.fromItems(items)

            stack[component] = updatedContainer

            if (targetIndex >= items.size - 1) {
                stack[BrewingComponents.activePouchSlot] = 0
            } else {
                stack[BrewingComponents.activePouchSlot] = targetIndex + 1
            }
        } else {
            val items = container
                .nonEmptyStream()
                .asSequence()
                .filterIndexed { index, _ ->
                    index != targetIndex
                }
                .toList()

            val updatedContainer = ItemContainerContents.fromItems(items)

            stack[component] = updatedContainer

            if (targetIndex >= items.size - 1) {
                stack[BrewingComponents.activePouchSlot] = 0
            }
        }

        player.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8f, player.level().getRandom().nextFloat() * 0.4f + 0.8f)

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide)
    }

    private fun add(stack: ItemStack, other: ItemStack, entity: Entity, action: ClickAction): Boolean {
        if (other.isEmpty) {
            return false
        }

        val component = activeContainerComponent(stack)
        val container = stack.getOrDefault(component, ItemContainerContents.EMPTY)

        if (container.slots >= 256) {
            return false
        }

        val take = if (action == ClickAction.PRIMARY) {
            8.coerceAtMost(other.count)
        } else {
            1
        }

        stack[component] = ItemContainerContents.fromItems((container.stream().asSequence() + other.split(take)).toList())

        entity.playSound(SoundEvents.BUNDLE_INSERT, 0.8f, entity.level().getRandom().nextFloat() * 0.4f + 0.8f)

        return true
    }

    override fun overrideStackedOnOther(stack: ItemStack, slot: Slot, action: ClickAction, player: Player): Boolean {
        return add(stack, slot.item, player, action)
    }

    override fun overrideOtherStackedOnMe(
        stack: ItemStack,
        other: ItemStack,
        slot: Slot,
        action: ClickAction,
        player: Player,
        access: SlotAccess,
    ): Boolean {
        return add(stack, other, player, action)
    }

    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag,
    ) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)
        val index = stack.getOrDefault(BrewingComponents.activePouchBrew, 0)

        // TODO allow multiple prepared brews
        // tooltipComponents.add("Set ${index + 1}".asComponent)
    }

    override fun getTooltipImage(stack: ItemStack): Optional<TooltipComponent> {
        val container = activeContainer(stack)

        return if (container.slots > 0) {
            val index = stack.getOrDefault(BrewingComponents.activePouchSlot, 0)

            Optional.of(PouchTooltipComponent(container, index))
        } else {
            Optional.empty()
        }
    }

    companion object {
        fun activeContainerComponent(stack: ItemStack): DataComponentType<ItemContainerContents> {
            val index = stack.getOrDefault(BrewingComponents.activePouchBrew, 0)
            val component = BrewingComponents.POUCH_COMPONENTS[index]

            return component.value()
        }

        fun activeContainer(stack: ItemStack): ItemContainerContents {
            return stack.getOrDefault(activeContainerComponent(stack), ItemContainerContents.EMPTY)
        }
    }

    class PouchTooltipComponent(
        val container: ItemContainerContents,
        val selectedSlot: Int,
    ) : TooltipComponent
}

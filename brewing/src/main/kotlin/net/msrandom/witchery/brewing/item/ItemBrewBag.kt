package net.msrandom.witchery.brewing.item

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.core.component.DataComponents
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.MenuProvider
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.tooltip.TooltipComponent
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.ItemContainerContents
import net.minecraft.world.level.Level
import net.msrandom.witchery.brewing.WitcheryBrewing.Companion.popPreparedSlot
import net.msrandom.witchery.brewing.entity.EntityBrew
import net.msrandom.witchery.brewing.inventory.ContainerBrewBag
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.item.brews.ItemKettleBrew
import net.msrandom.witchery.util.randomPitch
import java.util.Optional
import kotlin.streams.asSequence

// TODO Move to base module
class ItemBrewBag(properties: Properties) : Item(properties) {
    override fun getUseDuration(stack: ItemStack, entity: LivingEntity) = 36000

    override fun use(world: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        val stack = player.getItemInHand(hand)
        player.startUsingItem(hand)
        if (!player.isShiftKeyDown) {
            if (world.isClientSide) {
                WitcheryBrewing.brewBagHandler.reset()
            } else {
                player.popPreparedSlot()
            }
        } else {
            player.openMenu(object : MenuProvider {
                override fun getDisplayName() = stack.hoverName

                override fun createMenu(
                    containerId: Int,
                    playerInventory: Inventory,
                    player: Player
                ) = ContainerBrewBag(containerId, playerInventory)
            })
        }

        return InteractionResultHolder<ItemStack>(InteractionResult.SUCCESS, stack)
    }

    override fun onUseTick(level: Level, entity: LivingEntity, stack: ItemStack, remainingUseDuration: Int) {
        if (entity !is Player) {
            return
        }

        if (level.isClientSide) {
            WitcheryBrewing.brewBagHandler.draw()
        } else if (entity.isShiftKeyDown) {
            entity.popPreparedSlot()
        }
    }

    override fun releaseUsing(stack: ItemStack, world: Level, entity: LivingEntity, timeLeft: Int) {
        if (entity !is Player) {
            return
        }

        val slot: BrewBagSlot? = entity.popPreparedSlot()

        if (world.isClientSide) {
            WitcheryBrewing.brewBagHandler.reset()
            return
        }

        if (slot == null || entity.isShiftKeyDown) {
            return
        }

        if (slot.index <= -1) {
            entity.level().playSound(
                null,
                entity.blockPosition(),
                WitcherySounds.GENERIC_FAILURE.value(),
                entity.soundSource,
                0.5f,
                entity.randomPitch,
            )

            return
        }

        val contents = stack.get(DataComponents.CONTAINER) ?: return

        val brew = contents.getStackInSlot(slot.index)

        if (brew.isEmpty) {
            return
        }

        if (brew.item === BrewingItems.splashBrew || brew.item === BrewingItems.lingeringBrew) {
            brew.consume(1, entity)

            world.playSound(
                null,
                entity.blockPosition(),
                SoundEvents.ARROW_SHOOT,
                entity.soundSource,
                0.5f,
                entity.randomPitch
            )

            val brewEntity = EntityBrew(world, entity, brew)

            brewEntity.shootFromRotation(
                entity,
                entity.xRot,
                entity.yRot,
                -20f,
                0.75f,
                1f,
            )

            world.addFreshEntity(brewEntity)
        } else {
            ItemKettleBrew.throwStack(world, entity, brew)
            stack.consume(1, entity)
        }

        val updatedContents = ItemContainerContents.fromItems(contents.stream().asSequence().withIndex().map { (index, stack) ->
            if (index == slot.index) {
                brew
            } else {
                stack
            }
        }.toList())

        stack[DataComponents.CONTAINER] = updatedContents
    }

    override fun getTooltipImage(stack: ItemStack): Optional<TooltipComponent> {
        val container = stack[DataComponents.CONTAINER]?.takeIf { it.slots > 0 }
        val component = container?.let {
            ComponentPouchItem.PouchTooltipComponent(it, -1)
        }

        return Optional.ofNullable(component)
    }
}

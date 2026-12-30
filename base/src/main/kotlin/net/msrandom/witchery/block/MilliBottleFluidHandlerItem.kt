package net.msrandom.witchery.block

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.component.DataComponents
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.stats.Stats
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemUtils
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.item.alchemy.Potions
import net.minecraft.world.level.Level
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.level.material.Fluids
import net.msrandom.witchery.WitcheryResurrected
import net.neoforged.neoforge.capabilities.BlockCapability
import net.neoforged.neoforge.capabilities.Capabilities
import net.neoforged.neoforge.fluids.FluidStack
import net.neoforged.neoforge.fluids.FluidType
import net.neoforged.neoforge.fluids.FluidUtil
import net.neoforged.neoforge.fluids.capability.IFluidHandler
import net.neoforged.neoforge.fluids.capability.templates.FluidTank
import java.util.function.Predicate

// Units that are the same as millibuckets, except based on bottles instead of buckets
//  The reason these are used instead of droplets/storage units is to avoid longs, which don't play nice with IFluidHandler
const val MILLI_BOTTLES_PER_WATER_BOTTLE = FluidType.BUCKET_VOLUME
const val MILLI_BOTTLES_PER_MILLI_BUCKET = 3
const val MILLI_BOTTLES_PER_BUCKET = MILLI_BOTTLES_PER_WATER_BOTTLE * MILLI_BOTTLES_PER_MILLI_BUCKET
const val MILLI_BOTTLES_PER_HONEY_BOTTLE = MILLI_BOTTLES_PER_BUCKET / 4

private val ID = WitcheryResurrected.identifier("milli_bottle_fluid_handler")

// Meant to be identical to IFluidHandler, except the units used are millibottles instead of millibuckets for accuracy when using bottles
interface MilliBottleFluidHandler : IFluidHandler {
    companion object {
        @JvmField
        val CAPABILITY: BlockCapability<MilliBottleFluidHandler, Direction?> = BlockCapability.createSided(
            ID,
            MilliBottleFluidHandler::class.java,
        )

        @JvmStatic
        fun handleInteraction(
            stack: ItemStack,
            player: Player,
            hand: InteractionHand,
            level: Level,
            pos: BlockPos,
            side: Direction?,
        ): Boolean {
            var handler: IFluidHandler? = level.getCapability(CAPABILITY, pos, side)
            var amount = MILLI_BOTTLES_PER_WATER_BOTTLE

            if (handler == null) {
                handler = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, side)

                // TODO Do some rounding to ensure behavior is always correct
                amount = MILLI_BOTTLES_PER_WATER_BOTTLE / MILLI_BOTTLES_PER_MILLI_BUCKET
            }

            if (handler == null) {
                return false
            }

            val fluidStack = FluidStack(Fluids.WATER, amount)

            if (stack.`is`(Items.POTION) && stack.get(DataComponents.POTION_CONTENTS)?.`is`(Potions.WATER) == true) {
                val fillAbility =
                    handler.fill(fluidStack, IFluidHandler.FluidAction.SIMULATE)

                if (fillAbility == amount) {
                    val item = stack.item

                    player.setItemInHand(
                        hand,
                        ItemUtils.createFilledResult(stack, player, ItemStack(Items.GLASS_BOTTLE)),
                    )

                    player.awardStat(Stats.ITEM_USED.get(item))
                    handler.fill(fluidStack, IFluidHandler.FluidAction.EXECUTE)
                    level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);

                    return true
                }

                return false
            } else if (stack.`is`(Items.GLASS_BOTTLE)) {
                val drainAble = handler.drain(fluidStack, IFluidHandler.FluidAction.SIMULATE)

                if (drainAble.`is`(Fluids.WATER) && drainAble.amount == amount && drainAble.isComponentsPatchEmpty) {
                    val item = stack.item

                    player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, PotionContents.createItemStack(Items.POTION, Potions.WATER)))
                    player.awardStat(Stats.ITEM_USED.get(item))
                    handler.drain(fluidStack, IFluidHandler.FluidAction.EXECUTE)
                    level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F)
                    level.gameEvent(null, GameEvent.FLUID_PICKUP, pos)
                }
            }

            return FluidUtil.interactWithFluidHandler(player, hand, level, pos, side)
        }
    }
}

fun toMilliBucketFluidHandler(handler: MilliBottleFluidHandler) = ScaleDelegatingFluidHandler(handler, MILLI_BOTTLES_PER_MILLI_BUCKET)

class ScaleDelegatingFluidHandler(
    private val delegate: MilliBottleFluidHandler,
    private val scale: Int,
) : IFluidHandler {
    private fun scaleUp(stack: FluidStack): FluidStack = stack.copyWithAmount(stack.amount * scale)
    private fun scaleDown(stack: FluidStack): FluidStack = stack.copyWithAmount(stack.amount / scale)

    override fun getTanks() = delegate.tanks

    override fun getFluidInTank(tank: Int) = scaleDown(delegate.getFluidInTank(tank))

    override fun getTankCapacity(tank: Int) = delegate.getTankCapacity(tank) / scale

    override fun isFluidValid(tank: Int, stack: FluidStack) =
        delegate.isFluidValid(tank, scaleUp(stack))

    override fun fill(
        stack: FluidStack,
        fluidAction: IFluidHandler.FluidAction,
    ) = delegate.fill(scaleUp(stack), fluidAction) / scale

    override fun drain(
        stack: FluidStack,
        fluidAction: IFluidHandler.FluidAction?
    ) = scaleDown(delegate.drain(scaleUp(stack), fluidAction))

    override fun drain(
        amount: Int,
        fluidAction: IFluidHandler.FluidAction,
    ) = scaleDown(delegate.drain(amount * scale, fluidAction))
}

class MilliBottleFluidTank(capacity: Int, validator: Predicate<FluidStack> = Predicate { true }) : FluidTank(capacity, validator), MilliBottleFluidHandler

package net.msrandom.witchery.brewing.item

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.network.chat.Component
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.material.Fluids
import net.msrandom.witchery.util.checkPlayerPermissions
import net.msrandom.witchery.util.isAir
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.translationComponent
import net.neoforged.neoforge.common.NeoForgeMod
import net.neoforged.neoforge.fluids.FluidStack
import net.neoforged.neoforge.fluids.FluidType
import net.neoforged.neoforge.fluids.FluidUtil
import net.neoforged.neoforge.fluids.capability.IFluidHandler
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem
import java.text.DecimalFormat
import kotlin.jvm.optionals.getOrNull
import kotlin.math.max
import kotlin.math.roundToInt

class ItemEndlessWaterBrew(properties: Properties) : Item(properties) {
    override fun isFoil(stack: ItemStack) = true

    override fun useOn(context: UseOnContext) =
        use(context.level, context.clickedPos, context.player, context.itemInHand, context.clickedFace, true)

    override fun isBarVisible(stack: ItemStack) = getUsedAmount(stack) > 0

    override fun getBarWidth(stack: ItemStack) = ((1f - (getUsedAmount(stack) / CAPACITY.toFloat())) * 13).roundToInt()

    override fun getBarColor(stack: ItemStack): Int {
        val f = max(0.0f, (CAPACITY - getUsedAmount(stack)) / CAPACITY.toFloat())
        return Mth.hsvToRgb(f / 3.0f, 1.0f, 1.0f)
    }

    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltip: MutableList<Component>,
        tooltipFlag: TooltipFlag
    ) {
        super.appendHoverText(stack, context, tooltip, tooltipFlag)

        val remaining = getRemaining(stack)

        tooltip.add(
            translationComponent(
                "$descriptionId.bucket_tip",
                decimalFormat.format(remaining / FluidType.BUCKET_VOLUME.toDouble()),
                decimalFormat.format(CAPACITY / FluidType.BUCKET_VOLUME.toDouble()),
                decimalFormat.format((remaining * 100) / CAPACITY.toDouble()),
            )
        )
    }

    fun use(player: Player?, stack: ItemStack, amount: Int) {
        if (player == null || !player.abilities.instabuild) {
            val newAmount = getUsedAmount(stack) + amount

            stack[BrewingComponents.endlessWaterAmount] = newAmount

            if (newAmount >= CAPACITY) {
                stack.shrink(1)
            }
        }
    }

    fun getRemaining(stack: ItemStack) = CAPACITY - getUsedAmount(stack)
    fun getUsedAmount(stack: ItemStack): Int = stack.getOrDefault(BrewingComponents.endlessWaterAmount, 0)

    companion object {
        const val CAPACITY = FluidType.BUCKET_VOLUME * 300

        private val decimalFormat = DecimalFormat("0.###")

        fun use(
            world: Level,
            pos: BlockPos,
            player: Player?,
            stack: ItemStack,
            side: Direction,
            offset: Boolean
        ): InteractionResult {
            var placementPosition = pos
            val brew = stack.item as ItemEndlessWaterBrew
            val remaining = brew.getRemaining(stack)

            if (remaining <= 0) {
                return InteractionResult.PASS
            }

            val fluidHandler = FluidUtil.getFluidHandler(world, pos, side).getOrNull()

            if (fluidHandler != null) {
                val used = fluidHandler.fill(FluidStack(Fluids.WATER, remaining), IFluidHandler.FluidAction.EXECUTE)

                return if (used > 0) {
                    brew.use(player, stack, used)
                    world.playSound(null, pos, SoundEvents.PLAYER_SWIM, SoundSource.BLOCKS, 0.5f, world.randomPitch)
                    InteractionResult.SUCCESS
                } else {
                    InteractionResult.FAIL
                }
            } else if (remaining > FluidType.BUCKET_VOLUME) {
                placementPosition = if (offset) placementPosition.relative(side) else placementPosition
                val existingBlock = world.getBlockState(placementPosition)

                if (!world.checkPlayerPermissions(player, placementPosition)) {
                    return InteractionResult.FAIL
                }

                val notSolid = !existingBlock.isSolid
                val replaceable = existingBlock.canBeReplaced()

                if (!world.isAir(placementPosition) && !notSolid && !replaceable) {
                    return InteractionResult.FAIL
                }

                if (NeoForgeMod.WATER_TYPE.value().isVaporizedOnPlacement(
                        world,
                        placementPosition,
                        FluidStack(Fluids.WATER, FluidType.BUCKET_VOLUME)
                    )
                ) {
                    world.playSound(
                        player,
                        placementPosition,
                        SoundEvents.FIRE_EXTINGUISH,
                        SoundSource.BLOCKS,
                        0.5f,
                        2.6f + (world.random.nextFloat() - world.random.nextFloat()) * 0.8f
                    )
                    repeat(8) {
                        world.addParticle(
                            ParticleTypes.LARGE_SMOKE,
                            placementPosition.x.toDouble() + world.random.nextDouble(),
                            placementPosition.y.toDouble() + world.random.nextDouble(),
                            placementPosition.z.toDouble() + world.random.nextDouble(),
                            0.0,
                            0.0,
                            0.0
                        )
                    }
                } else {
                    if (!world.isClientSide && (notSolid || replaceable) && !existingBlock.liquid()) {
                        world.destroyBlock(placementPosition, true)
                    }
                    brew.use(player, stack, FluidType.BUCKET_VOLUME)
                    world.playSound(
                        player,
                        placementPosition,
                        SoundEvents.PLAYER_SPLASH,
                        SoundSource.BLOCKS,
                        1.0f,
                        1.0f
                    )
                    world.setBlock(placementPosition, Blocks.WATER.defaultBlockState(), 11)
                }
                return InteractionResult.SUCCESS
            } else {
                return InteractionResult.PASS
            }
        }
    }

    private class FluidHandler(private var container: ItemStack) : IFluidHandlerItem {
        private val item = container.item as ItemEndlessWaterBrew

        override fun getContainer(): ItemStack = container

        override fun getTanks() = 1

        override fun getTankCapacity(tank: Int) = if (tank == 0) {
            CAPACITY
        } else {
            0
        }

        override fun isFluidValid(tank: Int, stack: FluidStack) = stack.`is`(Fluids.WATER)

        override fun getFluidInTank(tank: Int): FluidStack = if (tank == 0) {
            FluidStack(Fluids.WATER, item.getRemaining(container))
        } else {
            FluidStack.EMPTY
        }

        override fun fill(stack: FluidStack, fluidAction: IFluidHandler.FluidAction) = 0

        override fun drain(stack: FluidStack, fluidAction: IFluidHandler.FluidAction): FluidStack =
            if (stack.fluid != Fluids.WATER) {
                FluidStack.EMPTY
            } else {
                drain(stack.amount, fluidAction)
            }

        override fun drain(maxDrain: Int, fluidAction: IFluidHandler.FluidAction): FluidStack {
            val drainAmount = item.getRemaining(container).coerceAtMost(maxDrain)
            if (fluidAction == IFluidHandler.FluidAction.EXECUTE) {
                item.use(null, container, drainAmount)
            }
            return FluidStack(Fluids.WATER, drainAmount)
        }
    }
}

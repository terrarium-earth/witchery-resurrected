package net.msrandom.witchery.block.entity

import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.block.MILLI_BOTTLES_PER_BUCKET
import net.msrandom.witchery.block.MilliBottleFluidTank
import net.msrandom.witchery.cauldron.HeatSource
import net.msrandom.witchery.init.WitcheryTileEntities
import net.neoforged.neoforge.fluids.FluidStack
import net.neoforged.neoforge.fluids.capability.IFluidHandler

class FluidTileEntityWitchCauldron(
    pos: BlockPos,
    state: BlockState,
) : AbstractTileEntityWitchCauldron(WitcheryTileEntities.fluidCauldron, pos, state) {
    internal val tank = MilliBottleFluidTank(CAPACITY_MILLI_BOTTLES)

    private var burningTicks = 0
    private var boilingTicks = 100

    override val isFull get() = tank.fluidAmount == tank.capacity
    override val fillPercentage get() = tank.fluidAmount / tank.capacity.toFloat()

    override val isReady: Boolean
        get() = burningTicks >= boilingTicks

    override var color = 0xFFFFFF
    var lastColor = 0xFFFFFF
    var lastColorTime = 0L
    var colorComponents = 0
    var removeBaseColor = false
    var smoke = false

    val fluid: FluidStack
        get() = tank.fluid

    override fun setItem(index: Int, stack: ItemStack) {
        // TODO Add item to fluid component
        super.setItem(index, stack)
    }

    fun canDrain(amount: Int) = amount <= tank.fluidAmount

    fun drain(amount: Int) {
        tank.drain(amount, IFluidHandler.FluidAction.EXECUTE)

        if (tank.isEmpty) {
            clearCauldron()
        }
    }

    override fun clearCauldron() {
        color = 0xFFFFFF
        lastColor = 0xFFFFFF
        lastColorTime = 0L
        colorComponents = 0
        removeBaseColor = false
        tank.fluid = FluidStack.EMPTY
        burningTicks = 0

        super.clearCauldron()
    }

    override fun writeExtra(tag: CompoundTag, registries: HolderLookup.Provider, client: Boolean) {
        super.writeExtra(tag, registries, client)

        if (client) {
            tag.put("Color", CompoundTag().apply {
                putInt("Value", color)
                putInt("Components", colorComponents)
                putBoolean("Forced", removeBaseColor)
            })

            tag.putBoolean("Smoke", smoke)
        }

        tank.writeToNBT(registries, tag)
    }

    override fun readExtra(tag: CompoundTag, registries: HolderLookup.Provider, client: Boolean) {
        super.readExtra(tag, registries, client)

        if (client) {
            tag.getCompound("Color").let {
                color = it.getInt("Value")
                lastColor = color
                colorComponents = it.getInt("Components")
                removeBaseColor = it.getBoolean("Forced")
            }

            smoke = tag.getBoolean("Smoke")
        }

        tank.readFromNBT(registries, tag)
    }

    override fun update() {
        super.update()

        val heatSourceState = level!!.getBlockState(blockPos.below())
        val heatSource = heatSourceState.blockHolder.getData(HeatSource.DATA_MAP)

        if (heatSource != null && isFull) {
            boilingTicks = heatSource.boilTicks

            ++burningTicks
        } else {
            burningTicks = 0
        }
    }

    override fun size() = items.size

    companion object {
        const val CAPACITY_MILLI_BOTTLES = MILLI_BOTTLES_PER_BUCKET * CAPACITY_PER_BUCKET
    }
}

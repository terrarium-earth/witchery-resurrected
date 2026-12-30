package net.msrandom.witchery.block.entity

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.HolderLookup
import net.minecraft.core.NonNullList
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.tags.TagKey
import net.minecraft.world.ContainerHelper
import net.minecraft.world.WorldlyContainer
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.material.Fluids
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.MILLI_BOTTLES_PER_BUCKET
import net.msrandom.witchery.block.MilliBottleFluidTank
import net.msrandom.witchery.init.WitcheryTileEntities
import net.msrandom.witchery.init.data.recipes.WitcheryCustomRecipeTypes.kettle
import net.msrandom.witchery.recipe.KettleRecipe
import net.msrandom.witchery.util.sendBlockUpdated
import net.msrandom.witchery.util.getColor
import net.neoforged.neoforge.fluids.FluidStack
import net.neoforged.neoforge.items.wrapper.InvWrapper
import net.neoforged.neoforge.items.wrapper.RecipeWrapper

//TODO no need for WorldlyContainer
class TileEntityKettle(pos: BlockPos, state: BlockState) : BlockEntity(WitcheryTileEntities.KETTLE, pos, state), WorldlyContainer {
    private var items = NonNullList.withSize(8, ItemStack.EMPTY)
    internal val tank = MilliBottleFluidTank(MILLI_BOTTLES_PER_BUCKET, { it.`is`(Fluids.WATER) })

    private var ticks = 0L

    var isRuined = false
        private set

    val isFilled: Boolean
        get() = tank.fluidAmount == tank.capacity

    val isBrewing: Boolean
        get() = isFilled && someFilled() && !isRuined

    val isReady: Boolean
        get() = !isRuined && recipe != null

    val color: Int
        get() = getColor(items)

    var lastColor = 0xFFFFFF
    var lastColorTime = 0L

    @JvmField
    var isPowered = false
    private var lastExtractionQuantity = 0

    var recipe: KettleRecipe? = null
        private set

    fun serverTick() {
        if (isRuined || ticks % 20L != 0L || !isFilled || !(someFilled() || !items[RESULT_SLOT].isEmpty)) {
            ++ticks
            return
        }

        var send = false
        val heatSourceBlock = level!!.getBlockState(blockPos.below())
        if (!heatSourceBlock.`is`(HEAT_SOURCE)) {
            isRuined = true
            items[RESULT_SLOT] = ItemStack.EMPTY
        } else if (items[RESULT_SLOT].isEmpty) {
            val recipe = getLevel()!!.recipeManager.getAllRecipesFor(kettle).firstOrNull { it.value().partiallyMatches(this) }?.value()

            if (allFilled()) {
                val result = recipe?.assemble(RecipeWrapper(InvWrapper(this)), level!!.registryAccess())
                if (result == null || result.isEmpty) {
                    isRuined = true
                } else if (!recipe.sufficientHeating(heatSourceBlock)) {
                    isRuined = true
                } else {
                    val wasPowered = isPowered
                    val powerNeeded = recipe.requirements.altarPower
                    isPowered = if (powerNeeded.toFloat() == 0.0f) {
                        true
                    } else {
                        val powerSource = PowerSources.findClosestPowerSource(this)
                        powerSource != null && powerSource.tryUse(powerNeeded)
                    }

                    if (isPowered) {
                        items[RESULT_SLOT] = result
                        this.recipe = recipe
                    }

                    send = isPowered || wasPowered
                }
            } else {
                if (recipe == null) {
                    isRuined = true
                    items[RESULT_SLOT] = ItemStack.EMPTY
                }
                if (!isRuined) {
                    val recipe = recipe!!
                    val wasPowered = isPowered
                    val powerNeeded = recipe.requirements.altarPower.toFloat()
                    isPowered = if (powerNeeded == 0.0f) {
                        true
                    } else {
                        val powerSource = PowerSources.findClosestPowerSource(this)
                        powerSource != null && powerSource.power >= powerNeeded
                    }
                    send = wasPowered != isPowered
                }
            }
        }
        if (isRuined || send) {
            sendBlockUpdated(level!!, blockPos)
        }

        ++ticks
    }

    fun clearKettle() {
        if (level!!.isClientSide) {
            return
        }

        tank.fluid = FluidStack.EMPTY

        isRuined = false
        isPowered = false
        recipe = null

        for (i in 0 until items.size - 1) {
            items[i] = ItemStack.EMPTY
        }

        sendBlockUpdated(level!!, blockPos)
        setChanged()
    }

    fun allFilled(): Boolean {
        for (i in 0 until items.size - 2) {
            if (items[i].isEmpty) {
                return false
            }
        }
        return true
    }

    fun someFilled(): Boolean {
        for (i in 0 until items.size - 2) {
            if (!items[i].isEmpty) {
                return true
            }
        }
        return false
    }

    override fun getContainerSize(): Int {
        return items.size
    }

    override fun isEmpty(): Boolean {
        for (stack in items) {
            if (!stack.isEmpty) {
                return false
            }
        }
        return true
    }

    override fun canPlaceItem(slot: Int, stack: ItemStack): Boolean {
        val stackInSlot = getItem(slot)

        if (slot == RESULT_SLOT) {
            return true
        }

        return if (slot == BOTTLE_SLOT) {
            stack.item === Items.GLASS_BOTTLE && stackInSlot.count + stack.count <= this.maxStackSize
        } else {
            getItem(RESULT_SLOT).isEmpty && stackInSlot.count + stack.count <= this.maxStackSize
        }
    }

    override fun clearContent() {
        items.clear()
    }

    override fun getSlotsForFace(direction: Direction): IntArray {
        return SLOTS
    }

    override fun canPlaceItemThroughFace(slot: Int, stack: ItemStack, side: Direction?): Boolean {
        val stackInSlot = getItem(slot)
        if (slot == RESULT_SLOT) {
            return false
        }

        if (slot == BOTTLE_SLOT) {
            return stack.item === Items.GLASS_BOTTLE && stackInSlot.count + stack.count <= this.maxStackSize
        }

        return stack.item !== Items.GLASS_BOTTLE && getItem(RESULT_SLOT).isEmpty && isFilled
    }

    override fun canTakeItemThroughFace(slot: Int, stack: ItemStack, side: Direction): Boolean {
        val bottles = getItem(BOTTLE_SLOT)
        val canExtract = slot == RESULT_SLOT && isFilled && isReady && !bottles.isEmpty && bottles.count >= stack.count

        if (canExtract) {
            val recipe = level!!.recipeManager.getRecipeFor(kettle, RecipeWrapper(InvWrapper(this)), level).orElse(null)?.value()
            if (recipe != null && recipe.requirements.familiarPower.isPresent) {
                return false
            }
            lastExtractionQuantity = stack.count
        }

        return canExtract
    }

    override fun getItem(slot: Int): ItemStack {
        return items[slot]
    }

    override fun setItem(slot: Int, stack: ItemStack) {
        if (slot == RESULT_SLOT) {
            val resultStack = getItem(RESULT_SLOT)
            val bottleStack = getItem(BOTTLE_SLOT)

            if (stack.isEmpty && !resultStack.isEmpty && !bottleStack.isEmpty) {
                bottleStack.shrink(resultStack.count)
            } else if (!stack.isEmpty && !resultStack.isEmpty && !bottleStack.isEmpty) {
                var reduction = resultStack.count - stack.count
                if (reduction == 0) {
                    reduction = lastExtractionQuantity
                }
                lastExtractionQuantity = 0
                bottleStack.shrink(reduction)
            }
        }

        sendBlockUpdated(level!!, blockPos)
        items[slot] = stack
        if (!stack.isEmpty && stack.count > this.maxStackSize) {
            stack.count = this.maxStackSize
        } else if (stack.isEmpty && slot == RESULT_SLOT) {
            clearKettle()
            return
        }
        if (!level!!.isClientSide) {
            setChanged()
        }
    }

    override fun removeItem(slot: Int, quantity: Int): ItemStack {
        if (items[slot].isEmpty) {
            return ItemStack.EMPTY
        }

        val bottles = getItem(BOTTLE_SLOT)
        if (!bottles.isEmpty) {
            bottles.shrink(quantity)
        }

        return takeItem(slot, quantity)
    }

    fun bottle(): ItemStack {
        if (items[RESULT_SLOT].isEmpty) {
            return ItemStack.EMPTY
        }

        return removeItem(RESULT_SLOT, 1)
    }

    fun takeItem(slot: Int, quantity: Int): ItemStack {
        if (items[slot].count <= quantity) {
            val stack = items[slot].copyAndClear()

            if (slot == RESULT_SLOT) {
                clearKettle()
            } else if (!level!!.isClientSide) {
                sendBlockUpdated(level!!, blockPos)
            }

            return stack
        }

        val stack = items[slot].split(quantity)
        if (items[slot].isEmpty) {
            if (slot == RESULT_SLOT) {
                clearKettle()
            } else if (!level!!.isClientSide) {
                sendBlockUpdated(level!!, blockPos)
            }
        } else if (!level!!.isClientSide) {
            sendBlockUpdated(level!!, blockPos)
        }

        return stack
    }

    override fun removeItemNoUpdate(slot: Int): ItemStack {
        sendBlockUpdated(level!!, blockPos)
        return ContainerHelper.takeItem(items, slot)
    }

    override fun loadAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(tag, registries)
        isRuined = tag.getBoolean("Ruined")
        isPowered = tag.getBoolean("Powered")

        ContainerHelper.loadAllItems(tag, items, registries)
        tank.readFromNBT(registries, tag)
    }

    override fun saveAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(tag, registries)
        tag.putBoolean("Ruined", isRuined)
        tag.putBoolean("Powered", isPowered)

        ContainerHelper.saveAllItems(tag, items, registries)
        tank.writeToNBT(registries, tag)
    }

    override fun startOpen(player: Player) {}
    override fun stopOpen(player: Player) {}

    override fun stillValid(player: Player) = level!!.getBlockEntity(blockPos) == this && blockPos.distToCenterSqr(player.position()) <= 64.0

    fun setRuined() {
        isRuined = true
        sendBlockUpdated(level!!, blockPos)
    }

    override fun getUpdateTag(registries: HolderLookup.Provider): CompoundTag = saveWithoutMetadata(registries)
    override fun getUpdatePacket(): ClientboundBlockEntityDataPacket = ClientboundBlockEntityDataPacket.create(this)

    companion object {
        const val RESULT_SLOT = 6
        const val BOTTLE_SLOT = 7
        private val SLOTS = intArrayOf(0, 1, 2, 3, 4, 5, RESULT_SLOT, BOTTLE_SLOT)

        @JvmField
        val HEAT_SOURCE: TagKey<Block> = TagKey.create(Registries.BLOCK, WitcheryResurrected.identifier("heat_sources/any"))
    }
}

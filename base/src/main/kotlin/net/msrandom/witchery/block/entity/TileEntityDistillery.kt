package net.msrandom.witchery.block.entity

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.HolderLookup
import net.minecraft.core.NonNullList
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.world.ContainerHelper
import net.minecraft.world.WorldlyContainer
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.ContainerData
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.block.BlockDistillery
import net.msrandom.witchery.tags.WitcheryTags
import net.msrandom.witchery.init.WitcheryTileEntities
import net.msrandom.witchery.init.data.recipes.WitcheryCustomRecipeTypes
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.menu.DistilleryMenu
import net.msrandom.witchery.recipe.DistilleryRecipe
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.sendBlockUpdated
import net.neoforged.neoforge.items.wrapper.InvWrapper
import net.neoforged.neoforge.items.wrapper.RecipeWrapper

class TileEntityDistillery(pos: BlockPos, state: BlockState) :
    BaseContainerBlockEntity(WitcheryTileEntities.DISTILLERY, pos, state), WorldlyContainer {
    @JvmField
    var distillingTime = 0

    @JvmField
    var powerLevel = 0
    var powerSourcePos: BlockPos? = null

    private var contents: NonNullList<ItemStack>
    private var ticks = 0L
    private var lastUpdate = 0L
    private var needUpdate = false

    private val dataAccess = object : ContainerData {
        override fun get(id: Int): Int {
            return when (id) {
                0 -> distillingTime
                1 -> powerLevel
                else -> 0
            }
        }

        override fun set(id: Int, value: Int) {
            when (id) {
                0 -> distillingTime = value
                1 -> powerLevel = value
            }
        }

        override fun getCount() = 2
    }

    val powerSource: PowerSource?
        get() {
            if (powerSourcePos == null || ticks % 100L == 0L) {
                return PowerSources.findClosestPowerSource(this)
            }

            val source = level!!.getCapability(PowerSource.CAPABILITY, powerSourcePos!!)

            return source ?: PowerSources.findClosestPowerSource(this)
        }

    private val recipeOutputs: List<DistilleryRecipe>
        get() {
            val recipes: List<DistilleryRecipe> = activeRecipe
            if (recipes.isEmpty()) {
                return emptyList()
            }

            var jars = 0
            val stacks = recipes.associate { it.slot to it.assemble(RecipeWrapper(InvWrapper(this)), level!!.registryAccess()) }

            for ((slot, value) in stacks) {
                val current = contents[slot + 3]
                if (ItemStack.isSameItem(current, value)) {
                    val newSize = current.count + value.count
                    if (newSize > this.maxStackSize || newSize > current.maxStackSize) {
                        return emptyList()
                    }
                }

                if (value.`is`(WitcheryTags.FUMES)) {
                    jars += value.count
                }
            }

            val jarsStack = getItem(2)

            return if (jarsStack.item != WitcheryGeneralItems.CLAY_JAR || jarsStack.count < jars) {
                emptyList()
            } else {
                recipes
            }
        }

    val activeRecipe: List<DistilleryRecipe>
        get() =
            if (contents[0].isEmpty && contents[1].isEmpty) {
                emptyList()
            } else {
                level!!.recipeManager.getRecipesFor(WitcheryCustomRecipeTypes.distillery, RecipeWrapper(InvWrapper(this)), level).map { it.value }
            }

    init {
        contents = NonNullList.withSize(7, ItemStack.EMPTY)
    }

    override fun getContainerSize(): Int {
        return contents.size
    }

    override fun isEmpty(): Boolean {
        for (stack in contents) if (!stack.isEmpty) return false
        return true
    }

    override fun getItem(slot: Int): ItemStack {
        return contents[slot]
    }

    override fun removeItem(slot: Int, amount: Int): ItemStack {
        return ContainerHelper.removeItem(contents, slot, amount)
    }

    override fun removeItemNoUpdate(slot: Int): ItemStack {
        return ContainerHelper.takeItem(contents, slot)
    }

    override fun setItem(index: Int, stack: ItemStack) {
        contents[index] = stack
        if (!stack.isEmpty && stack.count > this.maxStackSize) {
            stack.count = this.maxStackSize
        }
        sendBlockUpdated(level!!, blockPos)
    }

    override fun getUpdateTag(registries: HolderLookup.Provider): CompoundTag = saveCustomOnly(registries)

    override fun loadAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(tag, registries)
        distillingTime = tag.getShort("CookTime").toInt()
        ContainerHelper.loadAllItems(tag, items, registries)
    }

    override fun saveAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(tag, registries)
        tag.putShort("CookTime", distillingTime.toShort())
        ContainerHelper.saveAllItems(tag, items, registries)
    }

    fun getCookProgressScaled(scale: Int): Int {
        return distillingTime * scale / COOK_TIME
    }

    fun serverTick() {
        var update = false

        val distilling = distillingTime > 0
        val powered = powerLevel > 0
        if (recipeOutputs.isNotEmpty()) {
            val powerSource = powerSource

            powerSourcePos = if (powerSource != null && powerSource.pos != powerSourcePos) {
                powerSource.pos
            } else {
                null
            }

            powerLevel = if (powerSource != null) 1 else 0
            if (powerSource != null) {
                if (ticks % 5 != 0L || powerSource.tryUse(POWER_DRAW)) {
                    ++distillingTime
                    if (distillingTime == COOK_TIME) {
                        distillingTime = 0
                        distillItem()
                        update = true
                    }
                }
            } else {
                powerLevel = 0
            }
        } else {
            if (ticks % 40L == 0L) {
                val powerSource = powerSource
                if (powerSource != null && powerSource.pos != powerSourcePos) {
                    powerSourcePos = powerSource.pos
                }
                powerLevel = if (powerSource != null) 1 else 0
            }
            distillingTime = 0
        }
        if (distilling != distillingTime > 0) {
            BlockDistillery.updateDistilleryBlockState(distillingTime > 0 && powerLevel > 0, this.level!!, blockPos)
            lastUpdate = ticks
            needUpdate = false
        } else if (powered != powerLevel > 0) {
            if (ticks - lastUpdate > THROTTLE) {
                BlockDistillery.updateDistilleryBlockState(distillingTime > 0 && powerLevel > 0, this.level!!, blockPos)
                lastUpdate = ticks
                needUpdate = false
            } else {
                needUpdate = true
            }
        } else if (needUpdate && ticks - lastUpdate > THROTTLE) {
            BlockDistillery.updateDistilleryBlockState(distillingTime > 0 && powerLevel > 0, this.level!!, blockPos)
            lastUpdate = ticks
            needUpdate = false
        }
        if (update) {
            sendBlockUpdated(level!!, blockPos)
        }

        ++ticks
    }

    private fun distillItem() {
        val recipes: List<DistilleryRecipe> = recipeOutputs

        if (recipes.isNotEmpty()) {
            var jars = 0
            for (recipe in recipes) {
                val furnaceIndex: Int = recipe.slot + 3
                val resultStack: ItemStack = recipe.assemble(RecipeWrapper(InvWrapper(this)), level!!.registryAccess())
                if (!resultStack.isEmpty) {
                    if (contents[furnaceIndex].isEmpty) {
                        contents[furnaceIndex] = resultStack.copy()
                    } else if (ItemStack.isSameItem(contents[furnaceIndex], resultStack)) {
                        val stack = contents[furnaceIndex]
                        stack.grow(resultStack.count)
                    }
                    if (resultStack.`is`(WitcheryTags.FUMES)) {
                        jars += resultStack.count
                    }
                }
            }
            if (!contents[0].isEmpty) {
                val firstIngredient = contents[0]
                firstIngredient.shrink(1)
            }
            if (!contents[1].isEmpty) {
                val secondIngredient = contents[1]
                secondIngredient.shrink(1)
            }
            if (!contents[2].isEmpty) {
                val jarStack = contents[2]
                jarStack.shrink(jars)
            }
        }
    }

    override fun stillValid(player: Player): Boolean {
        return this.level!!.getBlockEntity(blockPos) === this && blockPos.distToCenterSqr(player.position()) <= 64.0
    }

    override fun startOpen(player: Player) {}

    override fun stopOpen(player: Player) {}

    override fun canPlaceItem(slot: Int, stack: ItemStack): Boolean {
        if (slot > OUTPUT_SLOTS.first()) {
            return false
        }

        // TODO Handle based on recipe jarIngredient
        return if (slot == JARS_SLOT) {
            stack.item === WitcheryGeneralItems.CLAY_JAR
        } else {
            stack.item !== WitcheryGeneralItems.CLAY_JAR
        }
    }

    override fun createMenu(containerId: Int, inventory: Inventory): AbstractContainerMenu {
        return DistilleryMenu(containerId, inventory, this, dataAccess)
    }

    override fun getDefaultName() = blockState.block.descriptionId.asTranslated

    override fun getItems() = contents

    override fun setItems(items: NonNullList<ItemStack>) {
        contents = items
    }

    override fun clearContent() {
        contents.clear()
    }

    override fun getSlotsForFace(side: Direction) = if (side.axis == Direction.Axis.Y) {
        SLOTS_VERTICAL
    } else {
        SLOTS_HORIZONTAL
    }

    override fun canPlaceItemThroughFace(slot: Int, stack: ItemStack, direction: Direction?): Boolean {
        return canPlaceItem(slot, stack)
    }

    override fun canTakeItemThroughFace(slot: Int, stack: ItemStack, side: Direction): Boolean {
        return side != Direction.DOWN && side != Direction.UP && (slot == 3 || slot == 4 || slot == 5 || slot == 6)
    }

    override fun getUpdatePacket(): ClientboundBlockEntityDataPacket = ClientboundBlockEntityDataPacket.create(this)

    companion object {
        const val COOK_TIME = 800
        const val POWER_DRAW = 3
        private const val THROTTLE = 20

        const val PRIMARY_INPUT_SLOT = 0
        const val SECONDARY_INPUT_SLOT = 1
        const val JARS_SLOT = 2

        @JvmField
        val INPUT_SLOTS = intArrayOf(PRIMARY_INPUT_SLOT, SECONDARY_INPUT_SLOT, JARS_SLOT)

        @JvmField
        val OUTPUT_SLOTS = IntArray(4) { it + 3 }

        private val SLOTS_VERTICAL = INPUT_SLOTS
        private val SLOTS_HORIZONTAL = intArrayOf(*SLOTS_VERTICAL, *OUTPUT_SLOTS)
    }
}

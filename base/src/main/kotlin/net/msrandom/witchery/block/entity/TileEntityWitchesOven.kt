package net.msrandom.witchery.block.entity

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.NonNullList
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.ContainerHelper
import net.minecraft.world.WorldlyContainer
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.*
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.AbstractFurnaceBlock
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.block.BlockFumeFunnel
import net.msrandom.witchery.config.WitcheryConfigOptions
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryTileEntities
import net.msrandom.witchery.init.data.recipes.WitcheryCustomRecipeTypes
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.menu.WitchesOvenMenu
import net.msrandom.witchery.recipe.OvenCookingByproduct
import net.msrandom.witchery.recipe.OvenCookingRecipe
import net.msrandom.witchery.util.asTranslated
import java.util.*
import kotlin.jvm.optionals.getOrNull
import kotlin.math.min

class TileEntityWitchesOven(
    pos: BlockPos,
    state: BlockState,
) : AbstractFurnaceBlockEntity(WitcheryTileEntities.WITCHES_OVEN, pos, state, WitcheryCustomRecipeTypes.ovenCooking), WorldlyContainer {
    private val fumeFunnels: Int
        get() {
            var funnels = 0
            val facing: Direction = this.level!!.getBlockState(blockPos).getValue(AbstractFurnaceBlock.FACING)
            when (facing.axis) {
                Direction.Axis.Z -> {
                    funnels += if (isFumeFunnel(blockPos.west(), facing)) 1 else 0
                    funnels += if (isFumeFunnel(blockPos.east(), facing)) 1 else 0
                }

                Direction.Axis.X -> {
                    funnels += if (isFumeFunnel(blockPos.north(), facing)) 1 else 0
                    funnels += if (isFumeFunnel(blockPos.south(), facing)) 1 else 0
                }

                else -> {}
            }
            funnels += if (isFumeFunnel(blockPos.above(), facing)) 1 else 0
            return funnels
        }

    private val fumeFunnelsChance: Double
        get() {
            var funnels = 0.0
            when (blockState.getValue(AbstractFurnaceBlock.FACING)) {
                Direction.NORTH -> {
                    funnels += getFumeFunnelChance(blockPos.east(), Direction.NORTH)
                    funnels += getFumeFunnelChance(blockPos.west(), Direction.NORTH)
                }

                Direction.SOUTH -> {
                    funnels += getFumeFunnelChance(blockPos.east(), Direction.SOUTH)
                    funnels += getFumeFunnelChance(blockPos.west(), Direction.SOUTH)
                }

                Direction.WEST -> {
                    funnels += getFumeFunnelChance(blockPos.south(), Direction.WEST)
                    funnels += getFumeFunnelChance(blockPos.north(), Direction.WEST)
                }

                Direction.EAST -> {
                    funnels += getFumeFunnelChance(blockPos.south(), Direction.EAST)
                    funnels += getFumeFunnelChance(blockPos.north(), Direction.EAST)
                }

                else -> {}
            }
            return funnels
        }

    init {
        var lastRecipeId: ResourceLocation? = null
        var isLastRecipeSmoking = false

        items = NonNullList.withSize(containerSize, ItemStack.EMPTY)

        @Suppress("UNCHECKED_CAST")
        quickCheck = RecipeManager.CachedCheck { input, level ->
            val ovenId = if (isLastRecipeSmoking) null else lastRecipeId
            val smokingId = if (isLastRecipeSmoking) lastRecipeId else null

            val ovenRecipe = level.recipeManager
                .getRecipeFor(WitcheryCustomRecipeTypes.ovenCooking, input, level, ovenId)
                .getOrNull()

            if (ovenRecipe != null) {
                lastRecipeId = ovenRecipe.id
                isLastRecipeSmoking = false

                return@CachedCheck Optional.of(ovenRecipe as RecipeHolder<AbstractCookingRecipe>)
            }

            val smokingRecipe = level.recipeManager.getRecipeFor(RecipeType.SMOKING, input, level, smokingId).getOrNull()

            if (smokingRecipe != null) {
                lastRecipeId = smokingRecipe.id
                isLastRecipeSmoking = true

                return@CachedCheck Optional.of(smokingRecipe as RecipeHolder<AbstractCookingRecipe>)
            }

            Optional.empty()
        }
    }

    override fun getContainerSize() = 5

    override fun isEmpty(): Boolean {
        for (stack in items) if (!stack.isEmpty) return false
        return true
    }

    override fun getItem(slot: Int): ItemStack {
        return items[slot]
    }

    override fun removeItem(slot: Int, count: Int): ItemStack = ContainerHelper.removeItem(items, slot, count)

    override fun removeItemNoUpdate(slot: Int): ItemStack = ContainerHelper.takeItem(items, slot)

    override fun getDefaultName() = blockState.block.descriptionId.asTranslated

    override fun getMaxStackSize() = 64

    private fun isFumeFunnel(pos: BlockPos, facing: Direction): Boolean {
        val state: BlockState = this.level!!.getBlockState(pos)
        val block = state.block
        return block === WitcheryBlocks.FUME_FUNNEL && state.getValue(AbstractFurnaceBlock.FACING) == facing
    }

    private fun getFumeFunnelChance(pos: BlockPos, facing: Direction): Double {
        val state: BlockState = this.level!!.getBlockState(pos)
        val block = state.block
        return if (block is BlockFumeFunnel && state.getValue(AbstractFurnaceBlock.FACING) == facing) {
            if (block == WitcheryBlocks.FILTERED_FUME_FUNNEL) {
                if (WitcheryConfigOptions.doubleFumeFilterChance) {
                    DOUBLED_FILTERED_FUNNEL_CHANCE
                } else {
                    FILTERED_FUNNEL_CHANCE
                }
            } else {
                FUNNEL_CHANCE
            }
        } else {
            0.0
        }
    }

    override fun setRecipeUsed(recipe: RecipeHolder<*>?) {
        super.setRecipeUsed(recipe)

        val byproduct = (recipe?.value as? OvenCookingRecipe)?.byproduct ?: OvenCookingByproduct.default

        val funnels = fumeFunnelsChance
        if (this.level!!.random.nextDouble() <= min(FILTERED_FUNNEL_CHANCE + funnels, 1.0) && byproduct.jars.test(items[SLOT_JARS])) {
            createByProduct(byproduct.result)
        }
    }

    private fun createByProduct(byProduct: ItemStack) {
        val byProductIndex = SLOT_BY_PRODUCT

        if (items[byProductIndex].isEmpty) {
            items[byProductIndex] = byProduct.copy()
            items[SLOT_JARS].shrink(byProduct.count)
        } else if (
            ItemStack.isSameItemSameComponents(items[byProductIndex], byProduct) &&
            items[byProductIndex].count + byProduct.count < items[byProductIndex].maxStackSize
        ) {
            items[byProductIndex].grow(byProduct.count)
            items[SLOT_JARS].shrink(byProduct.count)
        }
    }

    override fun stillValid(player: Player): Boolean {
        return this.level!!.getBlockEntity(blockPos) == this && blockPos.distToCenterSqr(player.position()) <= 64.0
    }

    override fun startOpen(player: Player) {}
    override fun stopOpen(player: Player) {}

    override fun canPlaceItem(slot: Int, stack: ItemStack): Boolean {
        if (slot == SLOT_RESULT || slot == SLOT_BY_PRODUCT) {
            return false
        }
        if (slot == SLOT_FUEL) {
            return isFuel(stack)
        }

        return if (slot == SLOT_JARS) {
            // TODO Allow any jars used in recipes
            stack.item == WitcheryGeneralItems.CLAY_JAR
        } else {
            slot != SLOT_INPUT || stack.item != WitcheryGeneralItems.CLAY_JAR
        }
    }

    override fun createMenu(containerId: Int, inventory: Inventory) =
        WitchesOvenMenu(containerId, inventory, this, dataAccess)

    override fun clearContent() {
        items.clear()
    }

    override fun getSlotsForFace(side: Direction) = when (side) {
        Direction.DOWN -> SLOTS_BOTTOM
        Direction.UP -> SLOTS_TOPS
        else -> SLOTS_SIDES
    }

    override fun canPlaceItemThroughFace(slot: Int, stack: ItemStack, side: Direction?) =
        canPlaceItem(slot, stack)

    override fun canTakeItemThroughFace(slot: Int, stack: ItemStack, side: Direction): Boolean {
        if (side == Direction.UP) {
            return false
        }

        return if (side == Direction.DOWN) {
            slot == SLOT_FUEL && super.canTakeItemThroughFace(slot, stack, side)
        } else {
            slot == SLOT_RESULT || slot == SLOT_BY_PRODUCT
        }
    }

    private fun furnaceBaseline(recipe: OvenCookingRecipe) = recipe.cookingTime / (1 - OVEN_COOK_TIME_BOOST)
    private fun furnaceBaseline(recipe: SmokingRecipe) = recipe.cookingTime * 2f

    private fun furnaceBaseline(recipe: AbstractCookingRecipe): Float {
        if (recipe is OvenCookingRecipe) {
            return furnaceBaseline(recipe)
        }

        if (recipe is SmokingRecipe) {
            return furnaceBaseline(recipe)
        }

        return recipe.cookingTime.toFloat()
    }

    fun getCookingTime(level: Level): Int {
        val recipeInput = SingleRecipeInput(getItem(SLOT_INPUT))

        return quickCheck
            .getRecipeFor(recipeInput, level)
            .map { getCookingTime(it.value, fumeFunnels) }
            .orElse(BASELINE_COOK_TIME)!!
    }

    fun getCookingTime(recipe: AbstractCookingRecipe, fumeFunnels: Int): Int {
        val furnaceBaseline = furnaceBaseline(recipe)
        val reduction = furnaceBaseline * ((fumeFunnels + 1) * OVEN_COOK_TIME_BOOST)

        return (furnaceBaseline - reduction).toInt()
    }

    companion object {
        private const val FUNNEL_CHANCE = 0.25
        private const val FILTERED_FUNNEL_CHANCE = 0.3
        private const val DOUBLED_FILTERED_FUNNEL_CHANCE = 0.8
        const val SLOT_JARS = 3
        const val SLOT_BY_PRODUCT = 4
        const val SLOT_COUNT = 5
        private val SLOTS_TOPS = intArrayOf(SLOT_INPUT, SLOT_JARS)
        private val SLOTS_BOTTOM = intArrayOf(SLOT_JARS, SLOT_FUEL)
        private val SLOTS_SIDES = intArrayOf(SLOT_BY_PRODUCT, SLOT_RESULT, SLOT_JARS, SLOT_FUEL)

        const val OVEN_COOK_TIME_BOOST = 0.125f
        const val BASELINE_COOK_TIME = (BURN_TIME_STANDARD * (1 - OVEN_COOK_TIME_BOOST)).toInt()
    }
}

package net.msrandom.witchery.infusions.infusion

import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.item.crafting.SingleRecipeInput
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.rite.effect.RiteEffectTransposeOres
import net.msrandom.witchery.util.checkPlayerPermissions
import net.neoforged.neoforge.common.Tags
import kotlin.jvm.optionals.getOrNull

object EarthItemHandler {
    private fun getOreProcessingResults(player: Player, state: BlockState, pos: BlockPos, blockEntity: BlockEntity?): List<ItemStack> {
        val level = player.level()

        // TODO Vanilla-specific fallbacks
        val drops = Block.getDrops(state, level as ServerLevel, pos, blockEntity, player, ItemStack.EMPTY)

        return drops.map {
            val result = getBlastingResult(level, it)

            if (result.isEmpty) {
                it.copyWithCount(it.count * 2)
            } else {
                result.copyWithCount(result.count * 2)
            }
        }
    }

    // TODO Vanilla-specific fallbacks
    fun getBlastingResult(level: Level, stack: ItemStack): ItemStack {
        val input = SingleRecipeInput(stack.copyWithCount(1))
        val recipe = level.recipeManager
            .getRecipeFor(RecipeType.BLASTING, input, level)
            .getOrNull()
            ?.value
            ?: return ItemStack.EMPTY

        val result = recipe.assemble(input, level.registryAccess())

        return result.copyWithCount(result.count * stack.count)
    }

    fun getItemProcessingResult(player: Player, entity: ItemEntity): List<ItemStack> {
        if (entity.item.`is`(Tags.Items.ORES)) {
            val block = Block.byItem(entity.item.item)

            if (block == Blocks.AIR) {
                return emptyList()
            }

            return getOreProcessingResults(player, block.defaultBlockState(), entity.blockPosition(), null)
        }

        if (entity.item.`is`(Tags.Items.RAW_MATERIALS)) {
            val result = getBlastingResult(entity.level(), entity.item)

            if (result.isEmpty) {
                return emptyList()
            }

            return listOf(result.copyWithCount(result.count * 2))
        }

        return emptyList()
    }

    fun getBlockProcessingResult(player: Player, state: BlockState, pos: BlockPos): List<ItemStack> {
        if (state.`is`(Tags.Blocks.ORES)) {
            return getOreProcessingResults(player, state, pos, player.level().getBlockEntity(pos))
        }

        return emptyList()
    }

    fun replaceBlock(player: Player, state: BlockState, pos: BlockPos, items: List<ItemStack>) {
        val level = player.level()

        if (!level.checkPlayerPermissions(player, pos)) {
            return
        }

        RiteEffectTransposeOres.replaceOreBlock(level, pos, state)

        for (item in items) {
            level.addFreshEntity(
                ItemEntity(
                    level,
                    player.x,
                    player.y,
                    player.z,
                    item,
                )
            )
        }
    }
}

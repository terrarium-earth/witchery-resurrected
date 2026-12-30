package net.msrandom.witchery.block

import net.minecraft.core.BlockPos
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.shapes.BooleanOp
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.init.WitcheryBlocks

abstract class AbstractBlockWitchCauldron(properties: Properties) : Block(properties) {
    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape =
        SHAPE

    protected fun getFillHeight(world: Level, pos: BlockPos) =
        ((world.getBlockEntity(pos) as? AbstractTileEntityWitchCauldron)?.fillPercentage ?: 0f) * 0.625 + 0.125

    protected open fun isEntityInsideContent(pos: BlockPos, entity: Entity): Boolean {
        val extent = 16.0
        val start = 3.0
        val end = extent - start

        return entity.y < pos.y + getFillHeight(entity.level(), pos) &&
                entity.boundingBox.maxY > pos.y + 0.25 &&
                entity.x in (pos.x + start / extent..pos.x + end / extent) &&
                entity.z in (pos.z + start / extent..pos.z + end / extent)
    }

    override fun getInteractionShape(state: BlockState, level: BlockGetter, pos: BlockPos): VoxelShape = INSIDE

    override fun entityInside(state: BlockState, level: Level, pos: BlockPos, entity: Entity) {
        if (entity is ItemEntity && isEntityInsideContent(pos, entity)) {
            val cauldron = level.getBlockEntity(pos)
            if (cauldron is AbstractTileEntityWitchCauldron) {
                cauldron.tryAddStack(entity)
            }
        }
    }

    override fun getCloneItemStack(
        state: BlockState,
        target: HitResult,
        level: LevelReader,
        pos: BlockPos,
        player: Player
    ) = ItemStack(WitcheryBlocks.fluidCauldron)

    companion object {
        private val INSIDE = box(3.0, 1.0, 3.0, 13.0, 14.0, 13.0)
        private val SHAPE = Shapes.join(box(0.0, 0.0, 0.0, 16.0, 14.0, 16.0), INSIDE, BooleanOp.ONLY_FIRST)
    }
}

package net.msrandom.witchery.block

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.*
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.msrandom.witchery.block.entity.TileEntityPlacedItem
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryTileEntities
import net.msrandom.witchery.util.isAir

class BlockPlacedItem(properties: Properties) : BaseEntityBlock(properties) {
    init {
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH))
    }

    override fun codec(): MapCodec<BlockPlacedItem> = simpleCodec(::BlockPlacedItem)

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        super.createBlockStateDefinition(builder)
        builder.add(FACING)
    }

    override fun rotate(state: BlockState, rot: Rotation): BlockState = state.setValue(FACING, rot.rotate(state.getValue(FACING)))

    override fun mirror(state: BlockState, mirror: Mirror): BlockState = state.rotate(mirror.getRotation(state.getValue(FACING)))

    override fun getShape(state: BlockState, blockGetter: BlockGetter, pos: BlockPos, collisionContext: CollisionContext) = AABB

    override fun playerDestroy(world: Level?, player: Player, pos: BlockPos?, state: BlockState?, blockEntity: BlockEntity?, stack: ItemStack?) {
        player.causeFoodExhaustion(0.005f)
        if (blockEntity is TileEntityPlacedItem) {
            popResource(world, pos, blockEntity.stack)
        }
    }

    override fun getCloneItemStack(
        state: BlockState,
        target: HitResult,
        level: LevelReader,
        pos: BlockPos,
        player: Player
    ): ItemStack {
        val item = WitcheryTileEntities.PLACED_ITEM.getBlockEntity(level, pos)

        return if (item == null) {
            ItemStack.EMPTY
        } else {
            item.stack.copy().apply { count = 1 }
        }
    }

    override fun canSurvive(state: BlockState, level: LevelReader, pos: BlockPos): Boolean {
        val below = pos.below()
        val state = level.getBlockState(below)
        return !level.isAir(below) && state.isFaceSturdy(level, below, Direction.UP, SupportType.CENTER) && state.isSolid
    }

    override fun newBlockEntity(pos: BlockPos, state: BlockState) = WitcheryTileEntities.PLACED_ITEM.create(pos, state)

    companion object {
        val AABB = Shapes.box(0.2, 0.0, 0.2, 0.8, 0.05, 0.8)
        private val FACING = HorizontalDirectionalBlock.FACING

        fun placeInWorld(player: Player, stack: ItemStack, world: Level, pos: BlockPos?) {
            val existingState = world.getBlockState(pos)
            val state = WitcheryBlocks.PLACED_ITEM.defaultBlockState().setValue(FACING, player.direction.opposite)

            if (world.setBlock(pos, state, 0)) {
                val item = stack.copy()
                item.count = 1

                if (!player.abilities.instabuild) {
                    stack.shrink(1)
                }

                WitcheryTileEntities.PLACED_ITEM.getBlockEntity(world, pos)?.initialize(item)
                world.sendBlockUpdated(pos, existingState, state, UPDATE_ALL)
                world.updateNeighborsAt(pos, state.block)
            }
        }
    }
}

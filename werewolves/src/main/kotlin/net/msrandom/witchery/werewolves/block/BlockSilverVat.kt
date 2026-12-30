package net.msrandom.witchery.werewolves.block

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.registries.Registries
import net.minecraft.tags.TagKey
import net.minecraft.world.Container
import net.minecraft.world.InteractionResult
import net.minecraft.world.WorldlyContainer
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.util.sendBlockUpdated
import net.msrandom.witchery.werewolves.block.entity.TransformationTileEntities.silverVat
import net.neoforged.neoforge.capabilities.Capabilities
import net.neoforged.neoforge.common.extensions.ILevelExtension
import net.neoforged.neoforge.items.wrapper.InvWrapper
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper

class BlockSilverVat(properties: Properties) : BaseEntityBlock(properties) {
    init {
        registerDefaultState(
            getStateDefinition()
                .any()
                .setValue(BlockStateProperties.NORTH, false)
                .setValue(BlockStateProperties.SOUTH, false)
                .setValue(BlockStateProperties.WEST, false)
                .setValue(BlockStateProperties.EAST, false)
        )
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block?, BlockState?>) {
        super.createBlockStateDefinition(builder)
        builder.add(BlockStateProperties.NORTH)
        builder.add(BlockStateProperties.SOUTH)
        builder.add(BlockStateProperties.WEST)
        builder.add(BlockStateProperties.EAST)
    }

    override fun codec(): MapCodec<BlockSilverVat> = simpleCodec(::BlockSilverVat)

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape = AABB
    override fun hasAnalogOutputSignal(state: BlockState) = true
    override fun getAnalogOutputSignal(state: BlockState, world: Level, pos: BlockPos) = AbstractContainerMenu.getRedstoneSignalFromContainer(silverVat.getBlockEntity(world, pos))

    override fun useWithoutItem(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hitResult: BlockHitResult,
    ): InteractionResult {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS
        }

        val blockEntity = silverVat.getBlockEntity(level, pos) ?: return InteractionResult.CONSUME

        val stack = blockEntity.removeItemNoUpdate(0)

        if (stack.isEmpty) {
            return InteractionResult.CONSUME
        }

        val entity = ItemEntity(level, player.x, player.y + 1.0, player.z, stack)
        entity.deltaMovement = Vec3.ZERO
        level.addFreshEntity(entity)
        sendBlockUpdated(level, pos)
        level.updateNeighborsAt(pos, this)

        return InteractionResult.CONSUME
    }

    override fun getStateForPlacement(context: BlockPlaceContext): BlockState {
        var state = defaultBlockState()

        for (direction in Direction.Plane.HORIZONTAL) {
            val pos = context.clickedPos.relative(direction)

            if (context.level.getBlockState(pos).`is`(SILVER_VAT_ATTACHMENT_BASE)) {
                state = state.setValue(directionProperty(direction)!!, true)
            }
        }

        return state
    }

    private fun directionProperty(direction: Direction) = when (direction) {
        Direction.NORTH -> BlockStateProperties.NORTH
        Direction.SOUTH -> BlockStateProperties.SOUTH
        Direction.WEST -> BlockStateProperties.WEST
        Direction.EAST -> BlockStateProperties.EAST
        else -> null
    }

    override fun updateShape(
        state: BlockState,
        direction: Direction,
        neighborState: BlockState,
        level: LevelAccessor,
        pos: BlockPos,
        neighborPos: BlockPos
    ): BlockState {
        val property = directionProperty(direction) ?: return state

        return state.setValue(property, neighborState.`is`(SILVER_VAT_ATTACHMENT_BASE))
    }

    override fun getRenderShape(state: BlockState): RenderShape {
        return RenderShape.MODEL
    }

    override fun onNeighborChange(state: BlockState, level: LevelReader, pos: BlockPos, neighbor: BlockPos) {
        if (pos.y != neighbor.y || (pos.x != neighbor.x && pos.z != neighbor.z)) {
            return
        }

        val vat = silverVat.getBlockEntity(level, pos) ?: return

        if (!level.getBlockState(neighbor).`is`(SILVER_VAT_ATTACHMENT_BASE)) {
            return
        }

        val directionX = pos.x - neighbor.z
        val directionZ = pos.z - neighbor.z

        val direction = when {
            directionZ > 0 -> Direction.SOUTH
            directionZ < 0 -> Direction.NORTH
            directionX > 0 -> Direction.EAST
            else -> Direction.WEST
        }

        val handler = if (level is ILevelExtension) {
            level.getCapability(Capabilities.ItemHandler.BLOCK, neighbor, null)
        } else {
            when (val blockEntity = level.getBlockEntity(neighbor)) {
                is WorldlyContainer -> SidedInvWrapper(blockEntity, null)
                is Container -> InvWrapper(blockEntity)
                else -> null
            }
        } ?: return

        for (slot in 0 until handler.slots) {
            if (handler.extractItem(slot, 1, true).`is`(Items.GOLD_INGOT) && handler.insertItem(slot, GOLD_INGOT_STACK.copy(), true).count == GOLD_INGOT_STACK.count) {
                val stack = handler.getStackInSlot(slot)

                if (stack.item != Items.GOLD_INGOT) {
                    continue
                }

                if (vat.canGenerateSilver(stack.count, direction) && vat.level!!.random.nextInt(5) == 0) {
                    vat.generateSilver()
                }

                vat.setLastObservedGoldCount(direction, stack.count)

                break
            }
        }
    }

    override fun newBlockEntity(pos: BlockPos, state: BlockState) = silverVat.create(pos, state)

    companion object {
        private val GOLD_INGOT_STACK = ItemStack(Items.GOLD_INGOT)
        private val AABB = Shapes.box(0.0, 0.0, 0.0, 1.0, 0.64, 1.0)

        @JvmField
        val SILVER_VAT_ATTACHMENT_BASE: TagKey<Block> =
            TagKey.create(Registries.BLOCK, WitcheryWerewolves.identifier("silver_vat_attachment_base"))
    }
}

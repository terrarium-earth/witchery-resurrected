package net.msrandom.witchery.block

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.*
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.msrandom.witchery.block.entity.TileEntityAreaRiteProtection
import net.msrandom.witchery.init.WitcheryTileEntities

// TODO activate on right click, instead of being passive?
class BlockAreaMarker(properties: Properties) : BaseEntityBlock(properties) {
    init {
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH))
    }

    override fun codec(): MapCodec<BlockAreaMarker> = simpleCodec(::BlockAreaMarker)

    override fun newBlockEntity(pos: BlockPos, state: BlockState) =
        WitcheryTileEntities.AREA_RITE_PROTECTION.create(pos, state)

    override fun getShape(
        state: BlockState,
        blockGetter: BlockGetter,
        pos: BlockPos,
        collisionContext: CollisionContext,
    ) = AABB

    override fun getStateForPlacement(blockPlaceContext: BlockPlaceContext): BlockState =
        defaultBlockState().setValue(FACING, blockPlaceContext.horizontalDirection)

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        super.createBlockStateDefinition(builder)
        builder.add(FACING)
    }

    override fun rotate(state: BlockState, rot: Rotation): BlockState =
        state.setValue(FACING, rot.rotate(state.getValue(FACING)))

    override fun mirror(state: BlockState, mirror: Mirror): BlockState =
        state.rotate(mirror.getRotation(state.getValue(FACING)))

    override fun setPlacedBy(world: Level, pos: BlockPos, state: BlockState, entity: LivingEntity?, stack: ItemStack) {
        if (!world.isClientSide && entity is Player) {
            val blockEntity = world.getBlockEntity(pos) as? TileEntityAreaRiteProtection

            blockEntity?.ownerUUID = entity.uuid
        }
    }

    override fun attack(state: BlockState, world: Level, pos: BlockPos, player: Player) {
        if (world.isClientSide) {
            return
        }

        val entity = (world.getBlockEntity(pos) as? TileEntityAreaRiteProtection) ?: return

        if (!player.abilities.instabuild && !(player.uuid == entity.ownerUUID && player.isShiftKeyDown)) {
            return
        }

        var position = pos
        while (world.getBlockState(position).`is`(this)) {
            world.removeBlock(position, false)
            world.addFreshEntity(
                ItemEntity(
                    world,
                    position.x + 0.5,
                    position.y + 0.5,
                    position.z + 0.5,
                    ItemStack(this)
                )
            )
            position = position.above()
        }
    }

    private companion object {
        private val FACING = HorizontalDirectionalBlock.FACING
        private val AABB = Shapes.box(0.15, 0.0, 0.15, 0.85, 0.5, 0.85)
    }
}

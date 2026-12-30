package net.msrandom.witchery.mutations.block

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.world.InteractionHand
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.block.BloodTrap
import net.msrandom.witchery.block.handleItem
import net.msrandom.witchery.init.WitcheryTileEntities.bloodTrap
import java.util.function.Function

class BlockBloodPoppy(properties: Properties) : BaseEntityBlock(properties) {
    init {
        this.registerDefaultState(getStateDefinition().any().setValue(FULL, false))
    }

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape {
        return AABB
    }

    override fun codec(): MapCodec<BlockBloodPoppy> = simpleCodec(::BlockBloodPoppy)

    public override fun getRenderShape(state: BlockState): RenderShape {
        return RenderShape.MODEL
    }

    override fun entityInside(state: BlockState, level: Level, pos: BlockPos, entity: Entity) {
        if (level.isClientSide || entity !is Player) {
            return
        }

        val rose = level.getCapability(BloodTrap.CAPABILITY, pos, null) ?: return

        rose.storePlayer(entity)

        if (!state.getValue(FULL)) {
            level.setBlock(pos, state.setValue(FULL, true), UPDATE_ALL)
        }
    }

    override fun useItemOn(
        stack: ItemStack,
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hand: InteractionHand,
        hitResult: BlockHitResult
    ): ItemInteractionResult {
        if (handleItem(level, pos, player, hand, false)) {
            return ItemInteractionResult.sidedSuccess(level.isClientSide)
        }

        return super.useItemOn(stack, state, level, pos, player, hand, hitResult)
    }

    override fun newBlockEntity(pos: BlockPos, state: BlockState): BlockEntity? {
        return bloodTrap.create(pos, state)
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block?, BlockState?>) {
        super.createBlockStateDefinition(builder)
        builder.add(FULL)
    }

    companion object {
        val FULL: BooleanProperty = BooleanProperty.create("full")
        private val AABB: VoxelShape = Shapes.box(0.3, 0.0, 0.3, 0.7, 0.6, 0.7)
    }
}

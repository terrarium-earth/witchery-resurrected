package net.msrandom.witchery.block.wood

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.DoorBlock
import net.minecraft.world.level.block.EntityBlock
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.BlockSetType
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.init.WitcheryTileEntities
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.toolTipKey
import net.msrandom.witchery.util.translationComponent

class BlockAlderDoor(
    blockSetType: BlockSetType,
    private val disguised: Boolean,
    properties: Properties,
) : DoorBlock(blockSetType, properties), EntityBlock {
    override fun setPlacedBy(level: Level, pos: BlockPos, state: BlockState, placer: LivingEntity?, stack: ItemStack) {
        super.setPlacedBy(level, pos, state, placer, stack)

        val blockEntity = level.getBlockEntity(pos.above())

        if (blockEntity != null) {
            blockEntity.applyComponentsFromItemStack(stack)
            blockEntity.setChanged()
        }
    }

    override fun getSignal(state: BlockState, blockAccess: BlockGetter, pos: BlockPos, side: Direction) =
        if (isOpen(state)) 15 else 0

    override fun getDirectSignal(state: BlockState, blockAccess: BlockGetter, pos: BlockPos, side: Direction) =
        if (side == Direction.UP) getSignal(state, blockAccess, pos, side) else 0

    override fun isSignalSource(state: BlockState) = true

    @Suppress("DEPRECATION")
    override fun getRenderShape(state: BlockState): RenderShape =
        if (disguised) RenderShape.INVISIBLE else super.getRenderShape(state)

    override fun triggerEvent(state: BlockState, world: Level, pos: BlockPos, id: Int, param: Int) =
        world.getBlockEntity(pos)?.triggerEvent(id, param) ?: false

    override fun newBlockEntity(pos: BlockPos, state: BlockState) = if (disguised) {
        WitcheryTileEntities.ALDER_DOOR.create(pos, state)
    } else {
        null
    }

    override fun appendHoverText(
        stack: ItemStack,
        context: Item.TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag,
    ) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)

        val itemBinding = stack.get(WitcheryComponents.itemBinding)

        if (itemBinding == null) {
            tooltipComponents.add(asItem().toolTipKey.asTranslated)
        } else {
            tooltipComponents.add(
                translationComponent(
                    "$descriptionId.disguise",
                    itemBinding.descriptionId.asTranslated
                )
            )
        }
    }
}

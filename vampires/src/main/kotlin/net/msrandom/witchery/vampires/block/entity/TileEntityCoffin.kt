package net.msrandom.witchery.vampires.block.entity

import net.minecraft.core.BlockPos
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.item.DyeColor
import net.minecraft.world.level.block.BedBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.BedPart
import net.msrandom.witchery.vampires.block.BlockCoffin

class TileEntityCoffin(pos: BlockPos, state: BlockState) :
    BlockEntity(TransformationTileEntities.coffin, pos, state) {
    var lidAngle = 0f
    var prevLidAngle = 0f

    fun update() {
        // If foot part
        if (blockState.getValue(BedBlock.PART) == BedPart.FOOT) {
            val isOpen = blockState.getValue(BlockCoffin.OPEN)
            updateAngle(isOpen, true)
            TransformationTileEntities.coffin.getBlockEntity(level!!, blockPos.relative(blockState.getValue(BedBlock.FACING)))?.updateAngle(isOpen, false)
        }
    }

    private fun updateAngle(isOpen: Boolean, playSound: Boolean) {
        prevLidAngle = lidAngle
        if (playSound && isOpen && lidAngle == 0.0f) {
            level!!.playSound(null, blockPos, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 0.5f, level!!.random.nextFloat() * 0.1f + 0.9f)
        }
        if (!isOpen && lidAngle > 0.0f || isOpen && lidAngle < 1.0f) {
            val oldAngle = lidAngle
            if (isOpen) {
                lidAngle += 0.1f
            } else {
                lidAngle -= 0.1f
            }
            lidAngle = lidAngle.coerceAtMost(1f)
            if (playSound && lidAngle < 0.5f && oldAngle >= 0.5f) {
                level!!.playSound(null, blockPos, SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.5f, level!!.random.nextFloat() * 0.1f + 0.9f)
            }
            lidAngle = lidAngle.coerceAtLeast(0f)
        }
    }
}

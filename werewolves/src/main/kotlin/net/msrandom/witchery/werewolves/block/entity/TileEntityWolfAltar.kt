package net.msrandom.witchery.werewolves.block.entity

import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState

// TODO Is this needed other than for rendering? We can probably use a normal block model
class TileEntityWolfAltar(pos: BlockPos, state: BlockState) :
    BlockEntity(TransformationTileEntities.wolfAltar, pos, state)

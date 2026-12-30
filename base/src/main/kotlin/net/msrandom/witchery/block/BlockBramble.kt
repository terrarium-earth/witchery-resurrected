package net.msrandom.witchery.block

import net.minecraft.core.BlockPos
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.msrandom.witchery.util.isAir

abstract class BlockBramble(properties: Properties) : Block(properties) {
    override fun getShape(state: BlockState, source: BlockGetter, pos: BlockPos, collisionContext: CollisionContext) = AABB

    override fun canSurvive(state: BlockState, levelReader: LevelReader, pos: BlockPos) = !levelReader.isAir(pos.below())

    abstract override fun entityInside(state: BlockState, world: Level, pos: BlockPos, entity: Entity)

    companion object {
        private val AABB = Shapes.box(0.05, 0.0, 0.05, 0.95, 1.0, 0.95)
    }
}

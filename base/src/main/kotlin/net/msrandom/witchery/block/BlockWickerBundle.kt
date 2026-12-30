package net.msrandom.witchery.block

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.BaseFireBlock
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.RotatedPillarBlock
import net.minecraft.world.level.block.Rotation
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.init.data.world.WitcheryStructures
import net.msrandom.witchery.util.addNewParticles
import kotlin.jvm.optionals.getOrNull

class BlockWickerBundle(properties: Properties) : RotatedPillarBlock(properties) {
    init {
        registerDefaultState(getStateDefinition().any().setValue(AXIS, Direction.Axis.X))
    }

    override fun getFlammability(state: BlockState, level: BlockGetter, pos: BlockPos, direction: Direction) = 20
    override fun getFireSpreadSpeed(state: BlockState, level: BlockGetter, pos: BlockPos, direction: Direction) = 20

    companion object {
        private var reentry = false

        private fun tryIgnite(world: Level, pos: BlockPos, yRot: Float): Boolean {
            val west = world.getBlockState(pos.west()).block == WitcheryBlocks.BLOODIED_WICKER_BUNDLE
            val east = world.getBlockState(pos.east()).block == WitcheryBlocks.BLOODIED_WICKER_BUNDLE
            val north = world.getBlockState(pos.north()).block == WitcheryBlocks.BLOODIED_WICKER_BUNDLE
            val south = world.getBlockState(pos.south()).block == WitcheryBlocks.BLOODIED_WICKER_BUNDLE

            if ((west || east) && (north || south)) {
                return false
            }

            if (world.isClientSide) {
                return true
            }

            val structureTemplate =
                world.server!!.structureManager[WitcheryStructures.STANDARD_STRAW_MAN_STRUCTURE_NBT].getOrNull()
                    ?: return false

            var height = 1
            var lowestPosCandidate = pos.below()

            while (world.getBlockState(lowestPosCandidate).`is`(WitcheryBlocks.BLOODIED_WICKER_BUNDLE)) {
                ++height
                lowestPosCandidate = lowestPosCandidate.below()
            }

            val lowestPos = lowestPosCandidate.above()

            var highestPosCandidate = pos.above()

            while (world.getBlockState(highestPosCandidate).`is`(WitcheryBlocks.BLOODIED_WICKER_BUNDLE)) {
                ++height

                highestPosCandidate = highestPosCandidate.above()
            }

            val directionLengths = Direction.Plane.HORIZONTAL.associateWith { direction ->
                var length = 1
                var candidatePos = lowestPos.relative(direction)

                while (world.getBlockState(candidatePos).`is`(WitcheryBlocks.BLOODIED_WICKER_BUNDLE)) {
                    ++length
                    candidatePos = candidatePos.relative(direction)
                }

                length
            }

            val (matchDirection, matchLength) = directionLengths.maxBy { it.value }

            val blocks =
                structureTemplate.filterBlocks(BlockPos.ZERO, StructurePlaceSettings(), Blocks.HAY_BLOCK, false)
            val groupedPositions = blocks.groupBy(StructureTemplate.StructureBlockInfo::pos)

            val potentialColumns = blocks.filter {
                if (it.pos().below() in groupedPositions) {
                    return@filter false
                }

                var count = 1
                var pos = it.pos().above()

                while (pos in groupedPositions) {
                    ++count
                    pos = pos.above()
                }

                count == height
            }

            if (potentialColumns.isEmpty()) {
                return false
            }

            var relativeLowestBlock: Pair<BlockPos, Direction>? = null

            for (columnStart in potentialColumns) {
                if (relativeLowestBlock != null) {
                    break
                }

                for (direction in Direction.Plane.HORIZONTAL) {
                    var length = 1
                    var candidatePos = columnStart.pos().relative(direction)

                    while (candidatePos in groupedPositions) {
                        ++length
                        candidatePos = candidatePos.relative(direction)
                    }

                    if (length == matchLength) {
                        relativeLowestBlock = columnStart.pos() to direction
                        break
                    }
                }
            }

            if (relativeLowestBlock == null) {
                return false
            }

            val matchRotation = Rotation.entries.first {
                it.rotate(relativeLowestBlock.second) == matchDirection
            }

            for (block in blocks) {
                val worldPos = block.pos()
                    .subtract(relativeLowestBlock.first)
                    .rotate(matchRotation)
                    .offset(lowestPos)

                if (!world.getBlockState(worldPos).`is`(WitcheryBlocks.BLOODIED_WICKER_BUNDLE)) {
                    return false
                }
            }

            var spawnBlockY = Integer.MAX_VALUE
            val spawnBlocks = mutableListOf<BlockPos>()

            for (block in blocks) {
                val nbt = block.nbt()

                if (nbt == null || !nbt.getBoolean("Burns")) {
                    continue
                }

                val worldPos = block.pos()
                    .subtract(relativeLowestBlock.first)
                    .rotate(matchRotation)
                    .offset(lowestPos)

                if (worldPos.y < spawnBlockY) {
                    spawnBlockY = worldPos.y
                    spawnBlocks.clear()
                    spawnBlocks.add(worldPos)
                } else if (worldPos.y == spawnBlockY) {
                    spawnBlocks.add(worldPos)
                }

                try {
                    reentry = true
                    world.setBlockAndUpdate(worldPos, Blocks.FIRE.defaultBlockState())
                } finally {
                    reentry = false
                }
            }

            var spawnPosX = 0.0
            var spawnPosZ = 0.0

            for (blockPos in spawnBlocks) {
                spawnPosX += blockPos.x
                spawnPosZ += blockPos.z
            }

            spawnPosX = spawnPosX / spawnBlocks.size + 0.5
            spawnPosZ = spawnPosZ / spawnBlocks.size + 0.5

            val entity = WitcheryEntities.hornedHuntsman.create(world)!!
            entity.moveTo(spawnPosX, spawnBlockY + 0.1, spawnPosZ, yRot + 180.0f, 0.0f)
            entity.finalizeSpawn(world as ServerLevelAccessor, world.getCurrentDifficultyAt(entity.blockPosition()), MobSpawnType.TRIGGERED, null)
            entity.yHeadRot = entity.yRot
            entity.yBodyRot = entity.yRot
            entity.setPersistenceRequired()
            entity.ignite()
            entity.playAmbientSound()
            world.addFreshEntity(entity)

            world.addNewParticles(
                ParticleTypes.ITEM_SNOWBALL,
                spawnPosX,
                spawnBlockY.toDouble(),
                spawnPosZ,
                count = 120,
                xOffset = 2.0,
                yOffset = entity.bbHeight.toDouble(),
            )

            return true
        }

        private fun connectsTo(state: BlockState, level: Level, pos: BlockPos, property: BooleanProperty, direction: Direction): Boolean {
            return property in state.properties &&
                state.getValue(property) &&
                level.getBlockState(pos.relative(direction)).`is`(WitcheryBlocks.BLOODIED_WICKER_BUNDLE)
        }

        private fun tryIgniteHorizontally(state: BlockState, level: Level, pos: BlockPos, property: BooleanProperty, direction: Direction): Boolean {
            if (!connectsTo(state, level, pos, property, direction)) {
                return false
            }

            val wickerPos = pos.relative(direction)

            tryIgnite(level, wickerPos, direction.toYRot())

            return true
        }

        fun handleBlockPlaced(state: BlockState, level: Level, pos: BlockPos, oldState: BlockState) {
            if (reentry) {
                return
            }

            if (state.block !is BaseFireBlock || state.`is`(oldState.block)) {
                return
            }

            if (tryIgniteHorizontally(state, level, pos, BlockStateProperties.SOUTH, Direction.SOUTH)) {
                return
            }

            if (tryIgniteHorizontally(state, level, pos, BlockStateProperties.NORTH, Direction.NORTH)) {
                return
            }

            if (tryIgniteHorizontally(state, level, pos, BlockStateProperties.EAST, Direction.EAST)) {
                return
            }

            if (tryIgniteHorizontally(state, level, pos, BlockStateProperties.WEST, Direction.WEST)) {
                return
            }

            if (connectsTo(state, level, pos, BlockStateProperties.UP, Direction.UP)) {
                tryIgnite(level, pos.above(), 0f)
            }

            if (level.getBlockState(pos.below()).`is`(WitcheryBlocks.BLOODIED_WICKER_BUNDLE)) {
                tryIgnite(level, pos.below(), 0f)
            }
        }
    }
}

package net.msrandom.witchery.world.gen.feature

import com.google.common.collect.Lists
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.util.Mth
import net.minecraft.util.RandomSource
import net.minecraft.world.level.LevelSimulatedReader
import net.minecraft.world.level.block.RotatedPillarBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer
import java.util.function.BiConsumer
import kotlin.math.*

class FancyWitchTrunkPlacer(
    baseHeight: Int,
    heightRandA: Int,
    heightRandB: Int,
    private val scale: Double = 1.0,
    private val foliageAttachmentDensity: Double = 1.0
) : TrunkPlacer(baseHeight, heightRandA, heightRandB) {
    override fun type() = WitcheryTrunkPlacerTypes.fancyTrunkPlacer

    override fun placeTrunk(
        level: LevelSimulatedReader,
        blockSetter: BiConsumer<BlockPos, BlockState>,
        random: RandomSource,
        freeTreeHeight: Int,
        pos: BlockPos,
        config: TreeConfiguration,
    ): List<FoliagePlacer.FoliageAttachment?> {
        val heightOffset = freeTreeHeight + 2
        val height = Mth.floor(heightOffset * 0.618)
        setDirtAt(level, blockSetter, random, pos.below(), config)

        val d = foliageAttachmentDensity * heightOffset / 13.0
        val m = min(1, Mth.floor(((d * d) + 1.382)))
        val y = pos.y + height
        var offset = heightOffset - 5

        val coords: MutableList<FoliageCoords> = Lists.newArrayList()

        coords.add(FoliageCoords(pos.above(offset), y))

        while (offset >= 0) {
            val f = treeShape(heightOffset, offset)

            if (f >= 0.0f) {
                repeat(m) {
                    val distance = scale * f * (random.nextDouble() + 0.328)
                    val randomAngle = random.nextDouble() * 2.0 * Math.PI
                    val q = distance * sin(randomAngle) + 0.5
                    val r = distance * cos(randomAngle) + 0.5
                    val start = pos.offset(Mth.floor(q), offset - 1, Mth.floor(r))
                    val end = start.above(5)
                    if (makeLimb(level, blockSetter, random, start, end, false, config)) {
                        val x = pos.x - start.x
                        val z = pos.z - start.z
                        val yDistance = start.y.toDouble() - sqrt((x * x + z * z).toDouble()) * 0.381
                        val foliageY = if (yDistance > y.toDouble()) y else yDistance.toInt()
                        val blockPos4 = BlockPos(pos.x, foliageY, pos.z)
                        if (makeLimb(level, blockSetter, random, blockPos4, start, false, config)) {
                            coords.add(FoliageCoords(start, blockPos4.y))
                        }
                    }
                }
            }

            --offset
        }
        makeLimb(level, blockSetter, random, pos, pos.above(height), true, config)
        makeBranches(level, blockSetter, random, heightOffset, pos, coords, config)
        val list2: MutableList<FoliagePlacer.FoliageAttachment> = Lists.newArrayList()
        val foliageIterator: Iterator<*> = coords.iterator()
        while (foliageIterator.hasNext()) {
            val foliageCoords = foliageIterator.next() as FoliageCoords
            if (trimBranches(heightOffset, foliageCoords.branchBase - pos.y)) {
                list2.add(foliageCoords.attachment)
            }
        }
        return list2
    }

    private fun makeLimb(
        levelSimulatedRW: LevelSimulatedReader,
        blockSetter: BiConsumer<BlockPos, BlockState>,
        random: RandomSource,
        start: BlockPos,
        end: BlockPos,
        modifyWorld: Boolean,
        treeConfiguration: TreeConfiguration,
    ): Boolean {
        return if (!modifyWorld && start == end) {
            true
        } else {
            val offset = end.offset(-start.x, -start.y, -start.z)
            val steps = getSteps(offset)
            val x = offset.x / steps.toDouble()
            val y = offset.y / steps.toDouble()
            val z = offset.z / steps.toDouble()
            for (step in 0..steps) {
                val position = start.offset(Mth.floor(step * x + 0.5), Mth.floor(step * y + 0.5), Mth.floor(step * z + 0.5))
                if (modifyWorld) {
                    placeLog(
                        levelSimulatedRW,
                        blockSetter,
                        random,
                        position,
                        treeConfiguration
                    ) {
                        it.setValue(RotatedPillarBlock.AXIS, getLogAxis(start, position))
                    }
                } else if (!isFree(levelSimulatedRW, position)) {
                    return false
                }
            }
            true
        }
    }

    private fun getSteps(pos: BlockPos) = max(abs(pos.x), max(abs(pos.y), abs(pos.z)))

    private fun getLogAxis(start: BlockPos, end: BlockPos): Direction.Axis {
        var axis = Direction.Axis.Y
        val x = abs(end.x - start.x)
        val z = abs(end.z - start.z)
        val maxDistance = max(x, z)

        if (maxDistance > 0) {
            axis = if (x == maxDistance) {
                Direction.Axis.X
            } else {
                Direction.Axis.Z
            }
        }
        return axis
    }

    private fun trimBranches(treeHeight: Int, branchHeight: Int) = branchHeight >= treeHeight * 0.2

    private fun makeBranches(
        levelSimulatedRW: LevelSimulatedReader,
        blockSetter: BiConsumer<BlockPos, BlockState>,
        random: RandomSource,
        maxHeight: Int,
        pos: BlockPos,
        list: List<FoliageCoords>,
        treeConfiguration: TreeConfiguration,
    ) {
        for (foliageCoords in list) {
            val j = foliageCoords.branchBase
            val blockPos2 = BlockPos(pos.x, j, pos.z)
            if (blockPos2 != foliageCoords.attachment.pos() && trimBranches(maxHeight, j - pos.y)) {
                makeLimb(levelSimulatedRW, blockSetter, random, blockPos2, foliageCoords.attachment.pos(), true, treeConfiguration)
            }
        }
    }

    private fun treeShape(treeHeight: Int, layerHeight: Int): Double {
        return if (layerHeight < treeHeight * 0.3) {
            -1.0
        } else {
            val f = treeHeight / 2.0
            val g = f - layerHeight
            var h = sqrt(f * f - g * g)
            if (g == 0.0) {
                h = f
            } else if (abs(g) >= f) {
                return 0.0
            }
            h * 0.5f
        }
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<FancyWitchTrunkPlacer> = RecordCodecBuilder.mapCodec {
            trunkPlacerParts(it).and(
                it.group(
                    Codec.DOUBLE.optionalFieldOf("scale", 1.0).forGetter(FancyWitchTrunkPlacer::scale),
                    Codec.DOUBLE.optionalFieldOf("foliage_attachment_density", 1.0).forGetter(FancyWitchTrunkPlacer::foliageAttachmentDensity)
                )
            ).apply(it, ::FancyWitchTrunkPlacer)
        }
    }

    private class FoliageCoords(pos: BlockPos, val branchBase: Int) {
        val attachment = FoliagePlacer.FoliageAttachment(pos, 0, false)
    }
}

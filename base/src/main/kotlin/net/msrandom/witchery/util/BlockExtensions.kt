@file:JvmName("WitcheryBlockUtils")

package net.msrandom.witchery.util

import net.minecraft.core.BlockPos
import net.minecraft.core.Vec3i
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.util.FastColor
import net.minecraft.util.RandomSource
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.Property
import net.msrandom.witchery.cauldron.BrewItemDataManager

fun BlockState.isOf(block: Block) = `is`(block)

// Helper operators
operator fun BlockPos.plus(addition: Vec3i): BlockPos = offset(addition)
operator fun BlockPos.plus(addition: Int): BlockPos = offset(addition, addition, addition)
operator fun BlockPos.minus(removal: Vec3i): BlockPos = offset(-removal.x, -removal.y, -removal.z)
operator fun BlockPos.minus(removal: Int): BlockPos = this + -removal
operator fun BlockPos.rangeTo(other: BlockPos): Iterable<BlockPos> = BlockPos.betweenClosed(this, other)

operator fun Vec3i.plus(addition: Vec3i): Vec3i = offset(addition)
operator fun Vec3i.plus(addition: Int): Vec3i = offset(addition, addition, addition)
operator fun Vec3i.minus(removal: Vec3i): Vec3i = offset(-removal.x, -removal.y, -removal.z)
operator fun Vec3i.minus(removal: Int): Vec3i = this + -removal

operator fun Vec3i.div(vector: Vec3i): Vec3i = Vec3i(x / vector.x, y / vector.y, z / vector.z)
operator fun Vec3i.div(scalar: Int): Vec3i = Vec3i(x / scalar, y / scalar, z / scalar)
operator fun Vec3i.times(vector: Vec3i): Vec3i = Vec3i(x * vector.x, y * vector.y, z * vector.z)
operator fun Vec3i.times(scalar: Int): Vec3i = multiply(scalar)

fun getColor(items: Collection<ItemStack>): Int {
    val color = 0x385DC6
    if (items.isEmpty()) {
        return color
    }
    var red = color ushr 16 and 255
    var green = color ushr 8 and 255
    var blue = color and 255
    var size = 1

    for (item in items) {
        if (!item.isEmpty) {
            val itemColor = BrewItemDataManager.getColor(item.item)
            red += (itemColor ushr 16 and 255)
            green += (itemColor ushr 8 and 255)
            blue += (itemColor and 255)
            ++size
        }
    }

    red /= size
    green /= size
    blue /= size
    return red shl 16 or (green shl 8) or blue
}

fun isCircleGlyph(world: BlockGetter, position: BlockPos, size: Int, glyph: Block) =
    getCircleGlyph(world, position, size) { it != glyph } == glyph

@JvmOverloads
inline fun getCircleGlyph(
    world: BlockGetter,
    position: BlockPos,
    size: Int,
    crossinline breakCondition: (glyph: Block) -> Boolean = { false }
): Block? {
    var block: Block? = null

    findCircleBlocks(position, size) {
        val state = world.getBlockState(it)
        if (world.isAir(it)) {
            false
        } else {
            if (block == null) {
                if (breakCondition(state.block)) {
                    false
                } else {
                    block = state.block
                    true
                }
            } else {
                if (block == state.block) {
                    true
                } else {
                    block = null
                    false
                }
            }
        }
    }
    return block
}

fun findCircleBlocks(position: BlockPos, size: Int, action: (position: BlockPos) -> Boolean) {
    val mutable = position.mutable()
    fun pos(x: Int, z: Int) = mutable.set(position.x + x, position.y, position.z + z)

    val cornerCount = size / 2
    val extra = size % 2
    val radius = size + 1

    for (i in -extra until radius) {
        if (!action(pos(-radius, i - cornerCount))) break
        if (!action(pos(i - cornerCount, -radius))) break
        if (!action(pos(radius, i - cornerCount))) break
        if (!action(pos(i - cornerCount, radius))) break
    }

    if (size == 0) {
        if (!action(pos(-1, 1))) return
        if (!action(pos(1, -1))) return
        if (!action(pos(1, 1))) return
        if (!action(pos(-1, -1))) return

        return
    }

    for (corner in 1..cornerCount) {
        if (!action(pos(corner - radius, size - cornerCount + corner))) return
        if (!action(pos(size - cornerCount + corner, corner - radius))) return
        if (!action(pos(radius - corner, size - cornerCount + corner))) return
        if (!action(pos(cornerCount - corner - size, corner - radius))) return
    }
}

fun copyStateProperties(oldState: BlockState, newState: BlockState): BlockState {
    var newState = newState

    fun <T : Comparable<T>> setProperty(property: Property<T>) =
        newState.setValue(property, oldState.getValue(property))

    for (property in oldState.properties) {
        if (newState.hasProperty(property)) {
            newState = setProperty(property)
        }
    }

    return newState
}

fun spreadPlant(level: LevelAccessor, block: Block, pos: BlockPos, random: RandomSource, canSpread: (pos: BlockPos) -> Boolean) {
    val radius = 4
    var remaining = 4

    for (blockPos in BlockPos.betweenClosed(pos.offset(-radius, -1, -radius), pos.offset(radius, 1, radius))) {
        if (level.getBlockState(blockPos).`is`(block) && remaining-- <= 0) {
            return
        }
    }

    var otherPos = pos.offset(random.nextInt(3) - 1, random.nextInt(3) - 1, random.nextInt(3) - 1)
    repeat(4) {
        val base = if (level.isAir(otherPos) && canSpread(otherPos)) {
            otherPos
        } else {
            pos
        }

        otherPos = base.offset(random.nextInt(3) - 1, random.nextInt(3) - 1, random.nextInt(3) - 1)
    }

    if (level.isAir(otherPos) && canSpread(otherPos)) {
        level.setBlock(otherPos, block.defaultBlockState(), Block.UPDATE_CLIENTS)
    }
}

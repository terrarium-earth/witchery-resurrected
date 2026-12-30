package net.msrandom.witchery.block

import com.google.common.collect.BiMap
import com.google.common.collect.HashBiMap
import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.tags.BlockTags
import net.minecraft.util.RandomSource
import net.minecraft.util.StringRepresentable
import net.minecraft.world.InteractionHand
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.EnumProperty
import net.minecraft.world.phys.BlockHitResult
import net.msrandom.witchery.WitcheryResurrected.Companion.openAltarScreen
import net.msrandom.witchery.block.entity.TileEntityAltar
import net.msrandom.witchery.common.AltarPowerEntry
import net.msrandom.witchery.init.WitcheryParticles
import net.msrandom.witchery.init.WitcheryTileEntities
import net.msrandom.witchery.particle.NaturePowerParticleOptions
import net.msrandom.witchery.resources.AltarArtifact
import net.msrandom.witchery.util.getDistance
import net.msrandom.witchery.util.isOf
import net.neoforged.neoforge.common.SpecialPlantable
import net.neoforged.neoforge.common.Tags
import kotlin.math.sqrt

class BlockAltar(properties: Properties) : BaseEntityBlock(properties) {
    init {
        registerDefaultState(getStateDefinition().any().setValue(PART, Part.NOT_CONNECTED).setValue(AXIS, Direction.Axis.Z))
    }

    override fun codec(): MapCodec<BlockAltar> = simpleCodec(::BlockAltar)

    override fun newBlockEntity(pos: BlockPos, state: BlockState): TileEntityAltar? {
        if (state.getValue(PART) != Part.CORE) {
            return null
        }

        return WitcheryTileEntities.ALTAR.create(pos, state)
    }

    override fun getRenderShape(state: BlockState) = RenderShape.MODEL

    override fun <T : BlockEntity?> getTicker(
        level: Level,
        state: BlockState,
        blockEntityType: BlockEntityType<T?>,
    ): BlockEntityTicker<T?>? {
        if (level.isClientSide) {
            return null
        }

        return createTickerHelper(blockEntityType, WitcheryTileEntities.ALTAR) { _, _, _, blockEntity ->
            blockEntity.serverTick()
        }
    }

    override fun animateTick(altarState: BlockState, world: Level, pos: BlockPos, random: RandomSource) {
        if (altarState.getValue(PART) == Part.NOT_CONNECTED) {
            return
        }

        val dx = random.nextInt(32) - 15
        val dy = random.nextInt(8) - 3
        val dz = random.nextInt(32) - 15
        val plantPos = pos.offset(dx, dy, dz)

        val state = world.getBlockState(plantPos)

        if (state.blockHolder.getData(AltarPowerEntry.DATA_MAP) == null) {
            return
        }

        world.addParticle(
            NaturePowerParticleOptions(WitcheryParticles.naturePower, 0x33CC00, lifetime = (sqrt(pos.distSqr(plantPos)) * 4).toInt(), canMove = true),
            true,
            plantPos.x + 0.5,
            plantPos.y + 0.5,
            plantPos.z + 0.5,
            0.0,
            0.0,
            0.0,
        )
    }

    private fun getCore(world: BlockGetter, pos: BlockPos) =
        findParts(world, pos)?.let { it.parts.inverse()[Part.FRONT_MIDDLE] }

    override fun useItemOn(
        stack: ItemStack,
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hand: InteractionHand,
        hitResult: BlockHitResult
    ): ItemInteractionResult {
        val stack = player.getItemInHand(hand)

        if (stack.itemHolder.getData(AltarArtifact.ITEM_DATA_MAP) != null) {
            BlockPlacedItem.placeInWorld(player, stack, level, pos.above())
            return ItemInteractionResult.sidedSuccess(level.isClientSide)
        }

        val item = stack.item
        if (item is BlockItem && item.block.builtInRegistryHolder().getData(AltarArtifact.BLOCK_DATA_MAP) != null) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
        }

        val core = getCore(level, pos) ?: return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
        val entity = WitcheryTileEntities.ALTAR.getBlockEntity(level, core)

        if (entity != null) {
            if (level.isClientSide) {
                openAltarScreen(entity)
            }

            entity.handleInteraction()

            return ItemInteractionResult.sidedSuccess(level.isClientSide)
        }

        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
    }

    override fun neighborChanged(state: BlockState, world: Level, pos: BlockPos, neighborBlock: Block, fromPos: BlockPos, movedByPiston: Boolean) {
        if (!world.isClientSide) {
            val altar = getCore(world, pos)?.let {
                WitcheryTileEntities.ALTAR.getBlockEntity(world, it)
            }

            altar?.handleModification()
        }
    }

    override fun getStateForPlacement(blockPlaceContext: BlockPlaceContext): BlockState =
        defaultBlockState().setValue(AXIS, blockPlaceContext.horizontalDirection.clockWise.axis)

    // Finds the 6 parts from any corner
    private fun findParts(world: BlockGetter, from: BlockPos, forward: Direction): AltarPatternMatch? {
        val left = forward.counterClockWise
        var relativePosition: BlockPos
        var relativeForward: Direction
        var relativeRight: Direction

        if (world.getBlockState(from.relative(left)).isOf(this)) {
            relativePosition = from.relative(forward, 2)
            relativeForward = forward.opposite
            relativeRight = left
        } else {
            relativePosition = from
            relativeForward = forward
            relativeRight = left.opposite
        }

        // We don't want a different state for each rotation, so we make sure there's only 2, negative x and negative z(west and north)
        if (relativeForward.axisDirection == Direction.AxisDirection.POSITIVE) {
            relativePosition = relativePosition.relative(relativeForward, 2).relative(relativeRight)
            relativeForward = relativeForward.opposite
            relativeRight = relativeRight.opposite
        }

        val rightPos = relativePosition.relative(relativeRight)
        for (x in -1..2) {
            for (z in -1..3) {
                val wrong = x == -1 || x == 2 || z == -1 || z == 3
                if (world.getBlockState(relativePosition.relative(relativeRight, x).relative(relativeForward, z)).isOf(this) == wrong) {
                    return null
                }
            }
        }

        val map = HashBiMap.create<BlockPos, Part>(6).also {
            it[rightPos.relative(relativeForward, 2)] = Part.BACK_LEFT
            it[rightPos.relative(relativeForward)] = Part.BACK_MIDDLE
            it[rightPos] = Part.BACK_RIGHT
            it[relativePosition.relative(relativeForward, 2)] = Part.FRONT_LEFT
            it[relativePosition.relative(relativeForward)] = Part.FRONT_MIDDLE
            it[relativePosition] = Part.FRONT_RIGHT
        }

        return AltarPatternMatch(map, relativeRight.axis)
    }

    // TODO optimize this function and clean it above
    fun findParts(world: BlockGetter, pos: BlockPos): AltarPatternMatch? {
        var sideWithoutBlock: Direction? = null
        var sidesWithOne = 0

        for (forward in Direction.Plane.HORIZONTAL) {
            var i = 0
            repeat(2) {
                if (world.getBlockState(pos.relative(forward, it + 1)).isOf(this)) {
                    ++i
                } else {
                    return@repeat
                }
            }

            if (i != 2) {
                // Did not find 2 blocks in this direction, so either a: this is not the right direction, b: this is a center block, or c: this is not a full altar
                if (i == 1) {
                    // This side extends one block forward
                    ++sidesWithOne
                } else if (i == 0) {
                    // Side does not have any altar blocks forward
                    sideWithoutBlock = forward
                }
                continue
            }

            // Found 2 blocks in this direction, so it's a corner(if a valid altar)
            findParts(world, pos, forward)?.let { return it }
        }

        // If 3 sides with an altar block, and one without, then we are at a center position.
        if (sidesWithOne == 3) {
            sideWithoutBlock?.let { side ->
                // Pick a corner to search from
                val forward = side.clockWise
                findParts(world, pos.relative(forward.opposite), forward)?.let { return it }
            }
        }

        return null
    }

    @Suppress("DEPRECATION")
    override fun updateShape(state: BlockState, direction: Direction, neighborState: BlockState, levelAccessor: LevelAccessor, pos: BlockPos, neighborPos: BlockPos): BlockState {
        val connectedParts = findParts(levelAccessor, pos)

        if (connectedParts != null) {
            return state
                .setValue(AXIS, connectedParts.axis)
                .setValue(PART, connectedParts.parts.getValue(pos))
        }

        return state.setValue(PART, Part.NOT_CONNECTED)
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        super.createBlockStateDefinition(builder)
        builder.add(PART, AXIS)
    }

    companion object {
        val PART: EnumProperty<Part> = EnumProperty.create("part", Part::class.java)
        val AXIS: EnumProperty<Direction.Axis> = BlockStateProperties.HORIZONTAL_AXIS
    }

    data class AltarPatternMatch(val parts: BiMap<BlockPos, Part>, val axis: Direction.Axis)

    enum class Part : StringRepresentable {
        NOT_CONNECTED,
        BACK_LEFT, FRONT_LEFT,
        BACK_MIDDLE, FRONT_MIDDLE,
        BACK_RIGHT, FRONT_RIGHT;

        override fun getSerializedName() = name.lowercase()

        companion object {
            val CORE = FRONT_MIDDLE
        }
    }
}

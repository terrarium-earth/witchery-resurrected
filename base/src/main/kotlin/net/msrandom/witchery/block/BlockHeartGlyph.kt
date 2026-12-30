package net.msrandom.witchery.block

import com.mojang.serialization.MapCodec
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.DustParticleOptions
import net.minecraft.sounds.SoundSource
import net.minecraft.util.RandomSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.SupportType
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.block.entity.HeartGlyphBlockEntity
import net.msrandom.witchery.block.entity.PowerSources
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.init.WitcheryTileEntities
import net.msrandom.witchery.rite.Rite
import net.msrandom.witchery.rite.RiteMatchResult
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.rite.RitualCircle
import net.msrandom.witchery.rite.effect.RiteEffect
import net.msrandom.witchery.rite.sacrifice.RiteSacrifice
import net.msrandom.witchery.util.*
import java.util.*
import java.util.function.Consumer

class BlockHeartGlyph(properties: Properties) : BaseEntityBlock(properties) {
    init {
        registerDefaultState(getStateDefinition().any().setValue(BlockStateProperties.POWERED, false))
    }

    override fun codec(): MapCodec<BlockHeartGlyph> = simpleCodec(::BlockHeartGlyph)

    override fun getRenderShape(state: BlockState): RenderShape {
        return RenderShape.MODEL
    }

    override fun getShape(
        state: BlockState,
        source: BlockGetter,
        pos: BlockPos,
        collisionContext: CollisionContext
    ): VoxelShape = AABB

    override fun neighborChanged(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        neighborBlock: Block,
        fromPos: BlockPos,
        movedByPiston: Boolean
    ) {
        if (!canSurvive(state, level, pos)) {
            return
        }

        val activated: Boolean = level.hasNeighborSignal(pos)
        val powered = state.getValue(BlockStateProperties.POWERED)

        if (powered == activated) {
            return
        }

        if (activated) {
            activateBlock(level, pos, null, null)
        }

        level.setBlock(pos, state.setValue(BlockStateProperties.POWERED, activated), UPDATE_CLIENTS)
    }

    override fun canSurvive(state: BlockState, level: LevelReader, pos: BlockPos): Boolean {
        val below = pos.below()
        val lower = level.getBlockState(below)
        return !level.isAir(below, lower) &&
                lower.isFaceSturdy(level, below, Direction.UP, SupportType.CENTER) &&
                lower.isSolid
    }

    override fun skipRendering(state: BlockState, neighborState: BlockState, direction: Direction): Boolean {
        return direction != Direction.UP
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block?, BlockState?>) {
        super.createBlockStateDefinition(builder)
        builder.add(BlockStateProperties.POWERED)
    }

    override fun animateTick(state: BlockState, level: Level, pos: BlockPos, random: RandomSource) {
        val entity = level.getBlockEntity(pos)

        if (entity !is HeartGlyphBlockEntity || !entity.active) {
            return
        }

        val particleX = (pos.x + 0.4f + random.nextFloat() * 0.2f).toDouble()
        val particleY = (pos.y + 0.1f + random.nextFloat() * 0.3f).toDouble()
        val particleZ = (pos.z + 0.4f + random.nextFloat() * 0.2f).toDouble()
        level.addParticle(DustParticleOptions.REDSTONE, particleX, particleY, particleZ, 0.0, 0.0, 0.0)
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
        if (player.getItemInHand(hand).isEmpty) {
            activateBlock(level, pos, player, null)
            return ItemInteractionResult.sidedSuccess(level.isClientSide)
        }

        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
    }

    override fun newBlockEntity(pos: BlockPos, state: BlockState) = WitcheryTileEntities.HEART_GLYPH.create(pos, state)

    override fun <T : BlockEntity> getTicker(
        level: Level,
        state: BlockState,
        blockEntityType: BlockEntityType<T>
    ): BlockEntityTicker<T>? {
        if (level.isClientSide) {
            return null
        }

        return createTickerHelper(blockEntityType, WitcheryTileEntities.HEART_GLYPH) { level, pos, state, blockEntity ->
            blockEntity.serverTick()
        }
    }

    companion object {
        private val AABB = Shapes.box(0.0, 0.0, 0.0, 1.0, 0.015625, 1.0)

        fun activateBlock(
            level: Level,
            pos: BlockPos,
            player: Player?,
            activationAction: Consumer<ActiveRite>?,
            covenSize: Int = 0,
        ) {
            var action = activationAction
            val entity: HeartGlyphBlockEntity =
                WitcheryTileEntities.HEART_GLYPH.getBlockEntity(level, pos) ?: return

            if (entity.isRitualActive) {
                entity.deactivate(player)
                return
            }

            if (level.isClientSide) {
                return
            }

            if (PowerSources.isAreaNullified(
                    level,
                    pos
                ) /*|| WitcheryDimensions.SPIRIT_WORLD.isCurrentDimension(world)*/) {
                if (player != null) {
                    player.displayClientMessage(
                        ("rite." + WitcheryResurrected.MOD_ID + ".area_nullified").asTranslated.withStyle(
                            ChatFormatting.RED
                        ), true
                    )
                    level.playSound(
                        null,
                        player.blockPosition(),
                        WitcherySounds.GENERIC_FAILURE.value(),
                        SoundSource.BLOCKS,
                        0.5f,
                        level.randomPitch
                    )
                }
                return
            }

            var ritualFound = false

            val circlesFound = mutableListOf<RitualCircle>()
            val sortedRites = Rite.sortedRites(level.registryAccess())
            val biggestSize = sortedRites.biggestCircleSize
            var size = sortedRites.smallestCircleSize
            var failedCircleMatches = 0

            while (biggestSize == -1 || size <= biggestSize) {
                if (circlesFound.none { it.size == size }) {
                    val glyph = getCircleGlyph(level, pos, size) ?: if (biggestSize == -1) {
                        if (failedCircleMatches++ == 2) {
                            break
                        }

                        size += 2
                        continue
                    } else {
                        size += 2
                        continue
                    }

                    circlesFound.add(RitualCircle[glyph, size])
                }

                size += 2
            }

            val maxRadius = sortedRites.biggestCircleSize * 2 + 1

            val box = AABB(
                (pos.x - maxRadius).toDouble(),
                pos.y.toDouble(),
                (pos.z - maxRadius).toDouble(),
                (pos.x + maxRadius).toDouble(),
                (pos.y + 1).toDouble(),
                (pos.z + maxRadius).toDouble()
            )

            val sacrificeContext = RiteSacrifice.SacrificeType.prepareMatchContext(level, pos, box, circlesFound)

            val potentialMatches = TreeSet<Rite.PotentialMatchAttempt>()

            for (rite in sortedRites.rites) {
                val matchResult = rite.value().tryMatch(level, pos, circlesFound, sacrificeContext)

                if (matchResult is RiteMatchResult.Success) {
                    val steps = mutableListOf<RiteStep>()

                    steps.addAll(matchResult.sacrificeSteps)

                    for (effect in rite.value().effects) {
                        effect.asStep(level)?.let(steps::add)
                    }

                    entity.queueRitual(
                        level,
                        rite,
                        null,
                        box,
                        steps,
                        circlesFound,
                        player,
                        covenSize,
                        action,
                    )

                    // Activation actions only apply to the first ritual found
                    action = null
                    ritualFound = true
                } else if (matchResult is RiteMatchResult.MissingSacrifices) {
                    potentialMatches.add(Rite.PotentialMatchAttempt(rite, matchResult))
                }
            }

            if (!ritualFound) {
                if (!potentialMatches.isEmpty()) {
                    val match: Rite.PotentialMatchAttempt = potentialMatches.first()

                    entity.queueRitual(
                        level,
                        match.rite,
                        match.missingSacrifices.failure,
                        box,
                        match.missingSacrifices.sacrificeSteps.toMutableList(),
                        circlesFound,
                        player,
                        covenSize,
                        action,
                    )
                } else if (player != null) {
                    RiteEffect.sendError("unknown_rite", player)
                    player.playSoundAt(WitcherySounds.GENERIC_FAILURE, SoundSource.BLOCKS, 1f, 1f)
                }
            }
        }
    }
}

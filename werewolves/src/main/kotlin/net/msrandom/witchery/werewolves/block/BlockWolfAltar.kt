package net.msrandom.witchery.werewolves.block

import com.mojang.serialization.MapCodec
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ColorParticleOption
import net.minecraft.core.particles.DustParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.*
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.Half
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.getTraitLevel
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.transformation.PlayerTrait.Companion.levelUp
import net.msrandom.witchery.util.*
import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.msrandom.witchery.werewolves.block.entity.TransformationTileEntities
import net.msrandom.witchery.werewolves.client.TransformationSounds
import net.msrandom.witchery.werewolves.extensions.WerewolvesDataExtensions
import net.msrandom.witchery.werewolves.item.WerewolvesItems
import net.msrandom.witchery.werewolves.traits.GenericQuestState
import net.msrandom.witchery.werewolves.traits.HowlQuestState
import net.msrandom.witchery.werewolves.traits.WerewolvesPlayerTraits

class BlockWolfAltar(properties: Properties) : BaseEntityBlock(properties) {
    init {
        registerDefaultState(
            getStateDefinition()
                .any()
                .setValue(FACING, Direction.NORTH)
                .setValue(BlockStateProperties.HALF, Half.BOTTOM)
        )
    }

    override fun codec(): MapCodec<BlockWolfAltar> = simpleCodec(::BlockWolfAltar)

    override fun getStateForPlacement(context: BlockPlaceContext): BlockState? {
        return defaultBlockState().setValue(FACING, context.horizontalDirection.opposite)
    }

    override fun setPlacedBy(level: Level, pos: BlockPos, state: BlockState, placer: LivingEntity?, stack: ItemStack) {
        super.setPlacedBy(level, pos, state, placer, stack)
        level.setBlockAndUpdate(pos.above(), state.setValue(BlockStateProperties.HALF, Half.TOP))
    }

    override fun rotate(state: BlockState, rot: Rotation): BlockState = state.setValue(FACING, rot.rotate(state.getValue(FACING)))

    override fun mirror(state: BlockState, mirror: Mirror): BlockState = state.rotate(mirror.getRotation(state.getValue(FACING)))

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block?, BlockState?>) {
        super.createBlockStateDefinition(builder)
        builder.add(FACING)
        builder.add(BlockStateProperties.HALF)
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
        if (hand != InteractionHand.MAIN_HAND) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
        }

        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS
        }

        if (TransformationTileEntities.wolfAltar.getBlockEntity(level, pos) == null) {
            return ItemInteractionResult.FAIL
        }

        val direction = state.getValue(FACING)
        val clickedPosition = pos.relative(direction)
        val heldStack = player.getItemInHand(hand)

        fun levelUp(playEffects: Boolean = true) {
            if (playEffects) {
                level.playSound(
                    null,
                    clickedPosition.x + 0.5,
                    clickedPosition.y + 1.0,
                    clickedPosition.z + 0.5,
                    SoundEvents.PLAYER_LEVELUP,
                    player.soundSource,
                    0.5f,
                    level.randomPitch,
                )

                level.addNewParticles(
                    DustParticleOptions.REDSTONE,
                    clickedPosition.x + 0.5,
                    clickedPosition.y + 1.0,
                    clickedPosition.z + 0.5,
                    xOffset = 0.2,
                    yOffset = 0.2
                )
            }

            player.levelUp(WerewolvesPlayerTraits.lycanthropy)
        }

        fun giveItem(item: Item) {
            val itemEntity = ItemEntity(level, clickedPosition.x + 0.5, clickedPosition.y + 1.0, clickedPosition.z + 0.5, ItemStack(item))
            itemEntity.deltaMovement = Vec3.ZERO
            level.addFreshEntity(itemEntity)
            itemEntity.level().playSound(
                null,
                itemEntity.blockPosition(),
                SoundEvents.EXPERIENCE_ORB_PICKUP,
                player.soundSource,
                0.5f,
                level.randomPitch
            )
            level.addNewParticles(DustParticleOptions.REDSTONE, itemEntity.x, itemEntity.y, itemEntity.z, xOffset = 0.2, yOffset = 0.2)
        }

        val werewolfLevel = player.getTraitLevel(WerewolvesPlayerTraits.lycanthropy)

        val moonCharm = WerewolvesItems.moonCharm
        if (werewolfLevel >= 2 && !heldStack.isEmpty && heldStack.item === Items.GOLD_INGOT && heldStack.count >= 3) {
            player.sendChatMessage((WitcheryWerewolves.MOD_ID + ".werewolf.new_moon_charm").asTranslated.withStyle(ChatFormatting.GOLD))
            heldStack.split(3)
            giveItem(moonCharm)
            return ItemInteractionResult.CONSUME
        }

        when (werewolfLevel) {
            0 -> {
                level.addNewParticles(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0), player.x, player.y, player.z)
                player.addEffect(MobEffectInstance(MobEffects.DIG_SLOWDOWN, 1200, 0))
                player.sendChatMessage(("${WitcheryWerewolves.MOD_ID}.werewolf.unworthy").asTranslated.withStyle(ChatFormatting.GOLD))
            }

            1 -> {
                if (heldStack.isEmpty || heldStack.item !== Items.GOLD_INGOT) {
                    player.sendChatMessage(translationComponent(WitcheryWerewolves.MOD_ID + ".werewolf.level2begin", 3).withStyle(ChatFormatting.GOLD))
                    return ItemInteractionResult.CONSUME
                }

                if (heldStack.count >= 3) {
                    player.sendChatMessage("${WitcheryWerewolves.MOD_ID}.werewolf.level2complete".asTranslated.withStyle(ChatFormatting.GOLD))
                    heldStack.split(3)
                    giveItem(moonCharm)
                    levelUp(playEffects = false)
                    return ItemInteractionResult.CONSUME
                }

                player.sendChatMessage(translationComponent(WitcheryWerewolves.MOD_ID + ".werewolf.level2progress", 3, 3 - heldStack.count).withStyle(ChatFormatting.GOLD))
            }

            2 -> {
                val sheepKills = WerewolvesDataExtensions.SHEEP_KILLS[player]
                when {
                    sheepKills == -1 -> {
                        player.sendChatMessage(translationComponent(WitcheryWerewolves.MOD_ID + ".werewolf.level3begin", 30).withStyle(ChatFormatting.GOLD))
                        WerewolvesDataExtensions.SHEEP_KILLS[player] = 0
                    }

                    sheepKills >= 30 -> {
                        player.sendChatMessage((WitcheryWerewolves.MOD_ID + ".werewolf.level3complete").asTranslated.withStyle(ChatFormatting.GOLD))
                        levelUp()
                    }

                    else -> {
                        player.sendChatMessage(translationComponent(WitcheryWerewolves.MOD_ID + ".werewolf.level3progress", 30, 30 - sheepKills).withStyle(ChatFormatting.GOLD))
                    }
                }
            }

            3 -> {
                if (heldStack.isEmpty || heldStack.item !== WitcheryIngredientItems.DOG_TONGUE) {
                    player.sendChatMessage(translationComponent(WitcheryWerewolves.MOD_ID + ".werewolf.level4begin", 10).withStyle(ChatFormatting.GOLD))
                    return ItemInteractionResult.CONSUME
                }

                if (heldStack.count >= 10) {
                    player.sendChatMessage((WitcheryWerewolves.MOD_ID + ".werewolf.level4complete").asTranslated.withStyle(ChatFormatting.GOLD))
                    heldStack.split(10)
                    levelUp()
                    return ItemInteractionResult.CONSUME
                }

                player.sendChatMessage(translationComponent(WitcheryWerewolves.MOD_ID + ".werewolf.level4progress", 10, 10 - heldStack.count).withStyle(ChatFormatting.GOLD))
            }

            4 -> {
                when (WerewolvesDataExtensions.HUNTSMAN_QUEST_STATE[player]) {
                    GenericQuestState.NOT_STATED -> {
                        val huntsHorn = WerewolvesItems.huntsHorn
                        player.sendChatMessage((WitcheryWerewolves.MOD_ID + ".werewolf.level5begin").asTranslated.withStyle(ChatFormatting.GOLD))
                        giveItem(huntsHorn)
                        WerewolvesDataExtensions.HUNTSMAN_QUEST_STATE[player] = GenericQuestState.COMPLETE
                    }

                    GenericQuestState.STARTED -> {
                        player.sendChatMessage((WitcheryWerewolves.MOD_ID + ".werewolf.level5progress").asTranslated.withStyle(ChatFormatting.GOLD))
                    }

                    GenericQuestState.COMPLETE -> {
                        player.sendChatMessage((WitcheryWerewolves.MOD_ID + ".werewolf.level5complete").asTranslated.withStyle(ChatFormatting.GOLD))
                        levelUp()
                    }
                }
            }

            5 -> {
                val leapKills = WerewolvesDataExtensions.LEAP_KILLS[player]

                when {
                    leapKills == -1 -> {
                        player.sendChatMessage(translationComponent(WitcheryWerewolves.MOD_ID + ".werewolf.level6begin", 10).withStyle(ChatFormatting.GOLD))
                        WerewolvesDataExtensions.LEAP_KILLS[player] = 0
                    }

                    leapKills >= 10 -> {
                        player.sendChatMessage((WitcheryWerewolves.MOD_ID + ".werewolf.level6complete").asTranslated.withStyle(ChatFormatting.GOLD))
                        levelUp()
                    }

                    else -> {
                        player.sendChatMessage(translationComponent(WitcheryWerewolves.MOD_ID + ".werewolf.level6progress", 10, 10 - leapKills).withStyle(ChatFormatting.GOLD))
                    }
                }
            }

            6 -> {
                val howlQuest = WerewolvesDataExtensions.HOWL_QUEST_STATE[player]

                if (howlQuest is HowlQuestState.NotStarted) {
                    player.sendChatMessage(translationComponent(WitcheryWerewolves.MOD_ID + ".werewolf.level7begin", 16).withStyle(ChatFormatting.GOLD))
                    WerewolvesDataExtensions.HOWL_QUEST_STATE[player] = HowlQuestState.Started(hashSetOf())
                } else {
                    val placesHowled = (howlQuest as HowlQuestState.Started).chunks

                    if (placesHowled.size >= 16) {
                        player.sendChatMessage((WitcheryWerewolves.MOD_ID + ".werewolf.level7complete").asTranslated.withStyle(ChatFormatting.GOLD))
                        levelUp()
                    } else {
                        player.sendChatMessage(
                            translationComponent(WitcheryWerewolves.MOD_ID + ".werewolf.level7progress", 16, 16 - placesHowled.size).withStyle(ChatFormatting.GOLD)
                        )
                    }
                }
            }

            7 -> {
                val wolvesTamed = WerewolvesDataExtensions.WOLVES_TAMED[player]

                when {
                    wolvesTamed == -1 -> {
                        player.sendChatMessage(translationComponent(WitcheryWerewolves.MOD_ID + ".werewolf.level8begin", 6).withStyle(ChatFormatting.GOLD))
                        WerewolvesDataExtensions.WOLVES_TAMED[player] = 0
                    }

                    wolvesTamed >= 6 -> {
                        player.sendChatMessage((WitcheryWerewolves.MOD_ID + ".werewolf.level8complete").asTranslated.withStyle(ChatFormatting.GOLD))
                        levelUp()
                    }

                    else -> {
                        player.sendChatMessage(
                            translationComponent(WitcheryWerewolves.MOD_ID + ".werewolf.level8progress", 6, 6 - wolvesTamed).withStyle(ChatFormatting.GOLD)
                        )
                    }
                }
            }

            8 -> {
                val kills = WerewolvesDataExtensions.HOGLIN_KILLS[player]

                when {
                    kills == -1 -> {
                        player.sendChatMessage(translationComponent(WitcheryWerewolves.MOD_ID + ".werewolf.level9begin", 20).withStyle(ChatFormatting.GOLD))
                        WerewolvesDataExtensions.HOGLIN_KILLS[player] = 0
                    }

                    kills >= 20 -> {
                        player.sendChatMessage((WitcheryWerewolves.MOD_ID + ".werewolf.level9complete").asTranslated.withStyle(ChatFormatting.GOLD))
                        levelUp()
                    }

                    else -> {
                        player.sendChatMessage(
                            translationComponent(WitcheryWerewolves.MOD_ID + ".werewolf.level9progress", 20, 20 - kills).withStyle(ChatFormatting.GOLD)
                        )
                    }
                }
            }

            9 -> {
                val questState = WerewolvesDataExtensions.HUMAN_KILL_QUEST_STATE[player]

                when (questState) {
                    GenericQuestState.NOT_STATED -> {
                        player.sendChatMessage((WitcheryWerewolves.MOD_ID + ".werewolf.level10begin").asTranslated.withStyle(ChatFormatting.GOLD))
                        WerewolvesDataExtensions.HUMAN_KILL_QUEST_STATE[player] = GenericQuestState.STARTED
                    }

                    GenericQuestState.STARTED -> {
                        player.sendChatMessage(
                            (WitcheryWerewolves.MOD_ID + ".werewolf.level10progress").asTranslated.withStyle(
                                ChatFormatting.GOLD
                            )
                        )
                    }

                    GenericQuestState.COMPLETE -> {
                        player.sendChatMessage((WitcheryWerewolves.MOD_ID + ".werewolf.level10complete").asTranslated.withStyle(ChatFormatting.GOLD))
                        levelUp()
                    }
                }
            }

            10 -> {
                player.playSoundAt(TransformationSounds.ENTITY_WEREWOLF_LORD, SoundSource.BLOCKS, 1f, 1f)
                player.sendChatMessage((WitcheryWerewolves.MOD_ID + ".werewolf.final").asTranslated.withStyle(ChatFormatting.GOLD))
            }
        }

        return ItemInteractionResult.CONSUME
    }

    override fun updateShape(
        state: BlockState,
        direction: Direction,
        neighborState: BlockState,
        level: LevelAccessor,
        pos: BlockPos,
        neighborPos: BlockPos
    ): BlockState {
        return if (!state.canSurvive(level, pos)) {
            Blocks.AIR.defaultBlockState()
        } else if (direction == Direction.UP && state.getValue(BlockStateProperties.HALF) == Half.BOTTOM && !level.getBlockState(neighborPos).`is`(this)) {
            Blocks.AIR.defaultBlockState()
        } else {
            super.updateShape(state, direction, neighborState, level, pos, neighborPos)
        }
    }

    override fun canSurvive(state: BlockState, level: LevelReader, pos: BlockPos): Boolean {
        return state.getValue(BlockStateProperties.HALF) != Half.TOP || level.getBlockState(pos.below()).`is`(this)
    }

    override fun newBlockEntity(pos: BlockPos, state: BlockState) = TransformationTileEntities.wolfAltar.create(pos, state)

    companion object {
        private val FACING = HorizontalDirectionalBlock.FACING
    }
}

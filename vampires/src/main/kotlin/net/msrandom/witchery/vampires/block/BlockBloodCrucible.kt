package net.msrandom.witchery.vampires.block

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.DustParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.InteractionHand
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.IntegerProperty
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.init.getTraitLevel
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.vampires.extensions.VampireDataExtensions
import net.msrandom.witchery.vampires.traits.VampiresPlayerTraits.vampirism
import net.msrandom.witchery.vampires.traits.VampireUltimate
import java.util.*

class BlockBloodCrucible(properties: Properties) : Block(properties) {
    init {
        registerDefaultState(stateDefinition.any().setValue(BLOOD, 0))
    }

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape = AABB

    override fun useItemOn(
        stack: ItemStack,
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hand: InteractionHand,
        hitResult: BlockHitResult
    ): ItemInteractionResult {
        if (level.isClientSide) {
            return super.useItemOn(stack, state, level, pos, player, hand, hitResult)
        }

        val stack = player.getItemInHand(hand)
        if (player.getTraitLevel(vampirism) >= 10 && (state.getValue(BLOOD) == 3 || player.abilities.instabuild) && !stack.isEmpty) {
            var success = false
            when (stack.item) {
                WitcheryIngredientItems.ARTICHOKE -> {
                    VampireDataExtensions.ULTIMATE[player] = Optional.of(VampireUltimate(VampireUltimate.Type.CALL_STORM))
                    success = true
                }
                WitcheryIngredientItems.BAT_WOOL -> {
                    VampireDataExtensions.ULTIMATE[player] = Optional.of(VampireUltimate(VampireUltimate.Type.BAT_SWARM))
                    success = true
                }
                Items.BONE -> {
                    VampireDataExtensions.ULTIMATE[player] = Optional.of(VampireUltimate(VampireUltimate.Type.TELEPORT))
                    success = true
                }
            }
            if (success) {
                level.setBlock(pos, state.setValue(BLOOD, 0), UPDATE_ALL)
                stack.shrink(1)
                level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, player.soundSource, 0.5f, level.randomPitch)
                level.addNewParticles(DustParticleOptions.REDSTONE, pos.x + 0.5, pos.y.toDouble(), pos.z + 0.5, xOffset = 0.5, yOffset = 0.5)
            } else {
                level.playSound(null, pos, WitcherySounds.GENERIC_FAILURE.value(), player.soundSource, 0.5f, level.randomPitch)
                level.addNewParticles(ParticleTypes.SMOKE, pos.x + 0.5, pos.y.toDouble(), pos.z + 0.5, xOffset = 0.5, yOffset = 0.5)
            }
        } else {
            level.playSound(null, pos, WitcherySounds.GENERIC_FAILURE.value(), player.soundSource, 0.5f, level.randomPitch)
            level.addNewParticles(ParticleTypes.SMOKE, pos.x + 0.5, pos.y.toDouble(), pos.z + 0.5, xOffset = 0.5, yOffset = 0.5)
        }

        return ItemInteractionResult.CONSUME
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block?, BlockState?>) {
        super.createBlockStateDefinition(builder)
        builder.add(BLOOD)
    }

    companion object {
        private val AABB = Shapes.box(0.25, 0.0, 0.25, 0.75, 0.31, 0.75)

        @JvmField
        val BLOOD: IntegerProperty = IntegerProperty.create("blood", 0, 3)
    }
}

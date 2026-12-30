package net.msrandom.witchery.block.wood

import net.minecraft.advancements.critereon.ItemPredicate
import net.minecraft.core.BlockPos
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.DoorBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockSetType
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.level.storage.loot.LootParams
import net.minecraft.world.phys.BlockHitResult
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.util.forEach
import net.neoforged.bus.api.Event
import net.neoforged.bus.api.ICancellableEvent

class BlockRowanDoor(type: BlockSetType, properties: Properties) : DoorBlock(type, properties) {
    init {
        registerDefaultState(defaultBlockState().setValue(GENERATED, false))
    }

    override fun useWithoutItem(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hitResult: BlockHitResult
    ): InteractionResult {
        val bindingPos = if (state.getValue(HALF) == DoubleBlockHalf.LOWER) {
            pos
        } else {
            pos.below()
        }

        if (!hasKeyForDoor(level, bindingPos, player)) {
            return InteractionResult.PASS
        }

        val toggledState = state.cycle(OPEN)

        level.setBlock(pos, toggledState, UPDATE_CLIENTS or UPDATE_IMMEDIATE)

        val sound = if (isOpen(toggledState)) this.type().doorOpen() else this.type().doorClose()
        val gameEvent = if (this.isOpen(toggledState)) GameEvent.BLOCK_OPEN else GameEvent.BLOCK_CLOSE

        level.playSound(
            player,
            pos,
            sound,
            SoundSource.BLOCKS,
            1.0f,
            level.getRandom().nextFloat() * 0.1f + 0.9f,
        )

        level.gameEvent(player, gameEvent, pos)

        return InteractionResult.sidedSuccess(level.isClientSide)
    }

    override fun getDrops(state: BlockState, params: LootParams.Builder) = emptyList<ItemStack>()

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block?, BlockState?>) {
        super.createBlockStateDefinition(builder)
        builder.add(GENERATED)
    }

    companion object {
        @JvmField
        val GENERATED: BooleanProperty = BooleanProperty.create("generated")

        @JvmStatic
        val keyPredicate: ItemPredicate by lazy(LazyThreadSafetyMode.NONE) {
            ItemPredicate.Builder.item().of(WitcheryIngredientItems::DOOR_KEY, WitcheryIngredientItems::DOOR_KEYRING,).build()
        }

        @JvmStatic
        fun hasKeyForDoor(
            level: Level,
            pos: BlockPos,
            player: Player
        ) = hasLocationBinding(level, pos, player, keyPredicate)

        @JvmStatic
        fun hasLocationBinding(level: Level, targetPos: BlockPos, entity: LivingEntity, itemPredicate: ItemPredicate): Boolean {
            for (stack in entity.allSlots) {
                if (testKey(level, targetPos, stack, itemPredicate)) {
                    return true
                }
            }

            if (entity !is Player) {
                return false
            }

            entity.inventory.forEach {
                if (testKey(level, targetPos, it, itemPredicate)) {
                    return true
                }
            }

            return false
        }

        private fun testKey(level: Level, targetPos: BlockPos, stack: ItemStack, itemPredicate: ItemPredicate): Boolean {
            val locations = stack.get(WitcheryComponents.keyRingKeys)?.keyBindings
                ?: stack.get(WitcheryComponents.locationBinding)?.let(::listOf)
                ?: return false

            return locations.any {
                it.pos == targetPos && it.dimension == level.dimension()
            } && itemPredicate.test(stack)
        }
    }

    class CanOpenRowanDoorEvent(
        val defaultCanOpen: Boolean,
    ): Event(), ICancellableEvent {

    }
}

package net.msrandom.witchery.mutations.block

import net.msrandom.witchery.mutations.WitcheryMutations
import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.tags.TagKey
import net.minecraft.util.Mth
import net.minecraft.util.RandomSource
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.item.trading.MerchantOffers
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.BushBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.level.storage.loot.LootParams
import net.minecraft.world.level.storage.loot.parameters.LootContextParams
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.WitcheryDataExtensions
import net.msrandom.witchery.mutations.item.MutationComponents
import net.msrandom.witchery.mutations.mixin.DropFromLootTableInvoker
import net.msrandom.witchery.tags.CreatureTrait
import net.msrandom.witchery.tags.hasCreatureTrait
import kotlin.jvm.optionals.getOrNull

class BlockCritterSnare(properties: Properties) : BushBlock(properties) {
    companion object {
        private val COLLISION_SHAPE = Shapes.box(0.05, 0.0, 0.05, 0.95, 0.1875, 0.95)
        private val INTERACTION_SHAPE = Shapes.box(0.05, 0.0, 0.05, 0.95, 0.8125, 0.95)

        @JvmField
        val CLOSED: BooleanProperty = BooleanProperty.create("closed")

        @JvmField
        val CAN_BE_TRIVIALLY_ENSNARED_TAG: TagKey<EntityType<*>> = TagKey.create(Registries.ENTITY_TYPE, WitcheryMutations.identifier("can_be_trivially_ensnared"))

        @JvmField
        val CAN_BE_ENSNARED = CreatureTrait.key(WitcheryMutations.identifier("can_be_ensnared"))

        private fun isTrappable(entity: Entity) =
            entity.isAlive && entity.hasCreatureTrait(CAN_BE_ENSNARED)

        private fun trapPosition(pos: BlockPos) = Vec3(pos.x + 0.5, pos.y + 0.1875, pos.z + 0.5)

        private fun getTrappedEntity(level: Level, pos: BlockPos): Entity? {
            val entities = level.getEntities(null, AABB.encapsulatingFullBlocks(pos, pos), ::isTrappable)

            if (entities.isEmpty()) {
                return null
            }

            val trapPosition = trapPosition(pos)

            // Closest to center is the previously trapped entity, to avoid holding the wrong entity when one moves in
            return entities.minBy {
                it.distanceToSqr(trapPosition)
            }
        }

        @JvmStatic
        fun isTrapped(level: Level, pos: BlockPos, entity: Entity): Boolean {
            return getTrappedEntity(level, pos) == entity
        }
    }

    init {
        registerDefaultState(stateDefinition.any().setValue(CLOSED, false))
    }

    override fun getStateForPlacement(context: BlockPlaceContext): BlockState? {
        if (context.itemInHand.has(MutationComponents.trappedCreature)) {
            return defaultBlockState().setValue(CLOSED, true)
        }

        return super.getStateForPlacement(context)
    }

    override fun setPlacedBy(level: Level, pos: BlockPos, state: BlockState, placer: LivingEntity?, stack: ItemStack) {
        super.setPlacedBy(level, pos, state, placer, stack)

        val entityData = stack.get(MutationComponents.trappedCreature) ?: return
        val entity = EntityType.create(entityData, level).getOrNull() ?: return

        entity.moveTo(trapPosition(pos))
        level.addFreshEntity(entity)
    }

    override fun codec(): MapCodec<BlockCritterSnare> = simpleCodec(::BlockCritterSnare)

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape = INTERACTION_SHAPE
    override fun getCollisionShape(
        state: BlockState,
        level: BlockGetter,
        pos: BlockPos,
        context: CollisionContext
    ) = COLLISION_SHAPE

    override fun entityInside(state: BlockState, level: Level, pos: BlockPos, entity: Entity) {
        if (!isTrappable(entity)) {
            return
        }

        val closedState = state.setValue(CLOSED, true)

        if (!state.getValue(CLOSED)) {
            level.setBlock(pos, closedState, UPDATE_ALL)
        }

        if (!isTrapped(level, pos, entity)) {
            return
        }

        val trapPosition = trapPosition(pos)

        entity.setPos(trapPosition)
        entity.makeStuckInBlock(closedState, Vec3.ZERO)
        entity.deltaMovement = Vec3.ZERO
        entity.setOnGround(true)
    }

    override fun useWithoutItem(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hitResult: BlockHitResult
    ): InteractionResult {
        if (!state.getValue(CLOSED) || !player.isShiftKeyDown) {
            return super.useWithoutItem(state, level, pos, player, hitResult)
        }

        if (!level.isClientSide) {
            val entity = getTrappedEntity(level, pos)

            if (entity != null) {
                // Reset trades
                if (entity is Mob) {
                    WitcheryDataExtensions.mobMerchantOffers[entity] = MerchantOffers()
                }

                level.setBlock(pos, MutationBlocks.critterSnare.defaultBlockState(), 3)

                val x = if (player.x < pos.x) {
                    pos.x - 0.5
                } else {
                    pos.x + 1.5
                }

                val y = player.y + 1.5

                val z = if (player.z < pos.z) {
                    pos.z - 0.5
                } else {
                    pos.z + 1.5
                }

                entity.moveTo(x, y, z, 0.0f, 0.0f)

                // TODO Custom damage source
                (entity as DropFromLootTableInvoker).invokeDropFromLootTable(level.damageSources().cactus(), false)

                return InteractionResult.CONSUME
            } else {
                return super.useWithoutItem(state, level, pos, player, hitResult)
            }
        }

        return InteractionResult.SUCCESS
    }

    override fun canSurvive(state: BlockState, level: LevelReader, pos: BlockPos) =
        super.canSurvive(state, level, pos) && level.getBlockState(pos.below()).isSolid

    override fun mayPlaceOn(state: BlockState, level: BlockGetter, pos: BlockPos) =
        state.isFaceSturdy(level, pos, Direction.UP)

    override fun getDrops(state: BlockState, params: LootParams.Builder): List<ItemStack> {
        return super.getDrops(state, params).map {
            if (it.`is`(asItem())) {
                // Add component
                val pos = params.getOptionalParameter(LootContextParams.ORIGIN) ?: return@map it
                val level = params.level

                val trappedEntity = getTrappedEntity(level, BlockPos.containing(pos)) ?: return@map it

                val tag = CompoundTag()

                if (trappedEntity.save(tag)) {
                    it.set(MutationComponents.trappedCreature, tag)
                }

                it
            } else {
                it
            }
        }
    }

    override fun playerDestroy(
        level: Level,
        player: Player,
        pos: BlockPos,
        state: BlockState,
        blockEntity: BlockEntity?,
        tool: ItemStack
    ) {
        super.playerDestroy(level, player, pos, state, blockEntity, tool)

        val trappedEntity = getTrappedEntity(level, pos) ?: return
        trappedEntity.discard()
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block?, BlockState?>) {
        super.createBlockStateDefinition(builder)
        builder.add(CLOSED)
    }

    override fun animateTick(state: BlockState, level: Level, pos: BlockPos, random: RandomSource) {
        super.animateTick(state, level, pos, random)

        getTrappedEntity(level, pos)?.tickCount = 0
    }
}

package net.msrandom.witchery.werewolves.block

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.DustParticleOptions
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Rotation
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.msrandom.witchery.block.BlockAltar
import net.msrandom.witchery.init.WitcheryMobEffects
import net.msrandom.witchery.tags.contains
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.werewolves.block.entity.TransformationTileEntities
import net.msrandom.witchery.werewolves.client.TransformationSounds

class BlockBeartrap(properties: Properties, private val silvered: Boolean) : BaseEntityBlock(properties) {
    init {
        registerDefaultState(
            getStateDefinition().any()
                .setValue(CLOSED, false)
                .setValue(AXIS, Direction.Axis.X)
        )
    }

    override fun codec(): MapCodec<BlockBeartrap> = simpleCodec { BlockBeartrap(it, silvered) }

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext) = AABB
    override fun newBlockEntity(pos: BlockPos, state: BlockState) =
        TransformationTileEntities.beartrap.create(pos, state)

    override fun rotate(state: BlockState, rot: Rotation): BlockState {
        return if (rot.ordinal % 2 == 1) {
            state.setValue(
                AXIS,
                if (state.getValue(AXIS) == Direction.Axis.X) Direction.Axis.Z else Direction.Axis.Y
            )
        } else {
            state
        }
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block?, BlockState?>) {
        super.createBlockStateDefinition(builder)
        builder.add(AXIS, CLOSED)
    }

    override fun getStateForPlacement(context: BlockPlaceContext): BlockState =
        defaultBlockState().setValue(AXIS, context.horizontalDirection.axis)

    override fun setPlacedBy(level: Level, pos: BlockPos, state: BlockState, placer: LivingEntity?, stack: ItemStack) {
        if (level.isClientSide || placer == null) {
            return
        }

        val entity = TransformationTileEntities.beartrap.getBlockEntity(level, pos) ?: return

        entity.owner = placer.uuid
        entity.setChanged()
    }

    override fun entityInside(state: BlockState, level: Level, pos: BlockPos, entity: Entity) {
        if (level.isClientSide || entity !is LivingEntity) {
            return
        }

        val blockEntity = TransformationTileEntities.beartrap.getBlockEntity(level, pos)
        if (blockEntity == null || state.getValue(CLOSED) || level.gameTime <= blockEntity.setTime + 20L || !(!silvered || entity in WitcheryWerewolves.TRANSFORMED_LYCANTHROPE)) {
            return
        }

        if (silvered && !blockEntity.tryTrapWolf(entity)) {
            return
        }

        if (entity !is Player || !entity.abilities.instabuild) {
            entity.addEffect(MobEffectInstance(WitcheryMobEffects.PARALYZED, 600, 2, true, true))
        }

        entity.hurt(level.damageSources().source(DAMAGE_TYPE), 4.0f)
        level.playSound(
            null,
            pos,
            TransformationSounds.BLOCK_BEARTRAP_MANTRAP,
            SoundSource.BLOCKS,
            0.5f,
            level.randomPitch
        )
        level.addNewParticles(
            DustParticleOptions.REDSTONE,
            pos.x + 0.5,
            pos.y.toDouble(),
            pos.z + 0.5,
            xOffset = 0.25,
            yOffset = 0.5
        )
        level.setBlock(pos, state.setValue(CLOSED, true), UPDATE_ALL)
        blockEntity.setTime = level.gameTime
        blockEntity.setChanged()
    }

    override fun useWithoutItem(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hitResult: BlockHitResult,
    ): InteractionResult {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS
        }

        val entity = TransformationTileEntities.beartrap.getBlockEntity(level, pos) ?: return InteractionResult.CONSUME

        level.playSound(
            null,
            player.blockPosition(),
            TransformationSounds.BLOCK_BEARTRAP_CLICK,
            SoundSource.BLOCKS,
            0.5f,
            level.randomPitch
        )

        val closed = !state.getValue(CLOSED)
        level.setBlock(pos, state.setValue(CLOSED, closed), UPDATE_ALL)

        if (closed) {
            entity.setTime = level.gameTime
        }

        return InteractionResult.CONSUME
    }

    override fun <T : BlockEntity> getTicker(
        level: Level,
        state: BlockState,
        blockEntityType: BlockEntityType<T>,
    ): BlockEntityTicker<T?>? {
        if (!silvered || level.isClientSide || state.getValue(CLOSED)) {
            return null
        }

        return createTickerHelper(
            blockEntityType,
            TransformationTileEntities.beartrap,
        ) { level, pos, state, blockEntity ->
            blockEntity.update(level, pos)
        }
    }

    companion object {
        private val AABB = Shapes.box(0.2, 0.01, 0.2, 0.8, 0.1, 0.8)

        val CLOSED: BooleanProperty = BooleanProperty.create("closed")
        val AXIS = BlockAltar.AXIS

        @JvmField
        val DAMAGE_TYPE: ResourceKey<DamageType> =
            ResourceKey.create(Registries.DAMAGE_TYPE, WitcheryWerewolves.identifier("beartrap"))

        fun checkForHiddenTrap(player: Player, hit: HitResult): Boolean {
            if (hit.type != HitResult.Type.BLOCK) {
                return false
            }

            val pos = (hit as BlockHitResult).blockPos

            if (!player.level().getBlockState(pos).`is`(WerewolvesBlocks.beartrap)) {
                return false
            }

            val entity = TransformationTileEntities.beartrap.getBlockEntity(player.level(), pos)

            return entity != null && entity.invisibleTo(player)
        }
    }
}
